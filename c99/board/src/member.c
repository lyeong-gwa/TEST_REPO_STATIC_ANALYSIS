/* member.c - 회원 가입/로그인. 비밀번호는 아이디를 소금으로 쓴 FNV-1a 64비트 해시로 보관한다. */
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <time.h>

#include "../include/board/member.h"
#include "../include/board/text.h"

#define FNV_OFFSET 14695981039346656037ULL
#define FNV_PRIME 1099511628211ULL

static unsigned long long fnv1a(unsigned long long hash, const char *text)
{
    const unsigned char *p;
    for (p = (const unsigned char *)text; *p != '\0'; p++) {
        hash ^= (unsigned long long)*p;
        hash *= FNV_PRIME;
    }
    return hash;
}

void member_hash_password(const char *login_id, const char *password, char *out, size_t cap)
{
    unsigned long long hash = fnv1a(FNV_OFFSET, login_id);
    hash = fnv1a(hash, ":");
    hash = fnv1a(hash, password);
    snprintf(out, cap, "%016llx", hash);
}

const char *member_role_name(member_role role)
{
    const char *name = "USER";
    if (role == ROLE_ADMIN) {
        name = "ADMIN";
    } else if (role == ROLE_MANAGER) {
        name = "MANAGER";
    }
    return name;
}

static int valid_login(const char *login_id)
{
    size_t len = strlen(login_id);
    size_t i;
    if (len < BOARD_LOGIN_MIN || len > BOARD_LOGIN_MAX) {
        return 0;
    }
    for (i = 0; i < len; i++) {
        char c = login_id[i];
        int ok = (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '_';
        if (!ok) {
            return 0;
        }
    }
    return 1;
}

static int valid_email(const char *email)
{
    const char *at = strchr(email, '@');
    size_t len = strlen(email);
    return len <= BOARD_EMAIL_MAX && at != NULL && at != email && strchr(at + 1, '.') != NULL;
}

static int valid_password(const char *password)
{
    int digits = 0;
    int letters = 0;
    const char *p;
    for (p = password; *p != '\0'; p++) {
        if (*p >= '0' && *p <= '9') {
            digits++;
        } else if ((*p >= 'a' && *p <= 'z') || (*p >= 'A' && *p <= 'Z')) {
            letters++;
        }
    }
    return strlen(password) >= BOARD_PASSWORD_MIN && digits > 0 && letters > 0;
}

static board_status validate_join(const char *login_id, const char *nickname, const char *email, const char *password)
{
    board_status status = BOARD_OK;
    if (login_id == NULL || nickname == NULL || email == NULL || password == NULL) {
        status = BOARD_ERR_INVALID;
    } else if (!valid_login(login_id) || !valid_email(email) || !valid_password(password)) {
        status = BOARD_ERR_INVALID;
    } else if (nickname[0] == '\0' || strlen(nickname) > BOARD_NICKNAME_MAX) {
        status = BOARD_ERR_INVALID;
    }
    return status;
}

static board_status member_insert(struct board_store *store, const char *login, const char *nickname,
                                  const char *email, const char *password, long *out_id)
{
    size_t new_cap = board_grow_cap(store->member_cap, store->member_count + 1);
    struct member *grown = realloc(store->members, new_cap * sizeof(*store->members));
    struct member *member = NULL;
    if (grown == NULL) {
        return BOARD_ERR_NO_MEMORY;
    }
    store->members = grown;
    store->member_cap = new_cap;
    member = &store->members[store->member_count++];
    memset(member, 0, sizeof(*member));
    member->id = board_next_id(store);
    text_copy(member->login_id, sizeof(member->login_id), login);
    text_copy(member->nickname, sizeof(member->nickname), nickname);
    text_copy(member->email, sizeof(member->email), email);
    member_hash_password(member->login_id, password, member->password_hash, sizeof(member->password_hash));
    member->role = ROLE_USER;
    member->active = 1;
    member->created_at = time(NULL);
    if (out_id != NULL) {
        *out_id = member->id;
    }
    return BOARD_OK;
}

board_status member_join(struct board_store *store, const char *login_id, const char *nickname,
                         const char *email, const char *password, long *out_id)
{
    char *login = NULL;
    board_status status = validate_join(login_id, nickname, email, password);
    if (status != BOARD_OK) {
        return status;
    }
    login = strdup(login_id);
    if (login == NULL) {
        return BOARD_ERR_NO_MEMORY;
    }
    text_lower(login, strlen(login) + 1, login);
    if (member_find_login(store, login) != NULL) {
        status = BOARD_ERR_DUPLICATE;
    } else {
        status = member_insert(store, login, nickname, email, password, out_id);
    }
    // [GoodCode][MEM-05] 복제한 문자열은 사용이 끝나면 free
    free(login);
    return status;
}

struct member *member_find(const struct board_store *store, long id)
{
    size_t i;
    for (i = 0; i < store->member_count; i++) {
        if (store->members[i].id == id) {
            return store->members + i;
        }
    }
    return NULL;
}

/* 아이디는 대소문자를 가리지 않는다 (저장은 소문자) */
struct member *member_find_login(const struct board_store *store, const char *login_id)
{
    char key[BOARD_LOGIN_MAX + 1] = "";
    size_t i;
    if (login_id == NULL || strlen(login_id) > BOARD_LOGIN_MAX) {
        return NULL;
    }
    text_lower(key, sizeof(key), login_id);
    for (i = 0; i < store->member_count; i++) {
        if (strcmp(store->members[i].login_id, key) == 0) {
            return store->members + i;
        }
    }
    return NULL;
}

board_status member_login(const struct board_store *store, const char *login_id, const char *password, long *out_id)
{
    char hash[BOARD_HASH_HEX_LEN + 1] = "";
    const struct member *member = member_find_login(store, login_id);
    if (member == NULL || password == NULL) {
        return BOARD_ERR_INVALID;
    }
    if (!member->active) {
        return BOARD_ERR_FORBIDDEN;
    }
    member_hash_password(member->login_id, password, hash, sizeof(hash));
    if (strcmp(hash, member->password_hash) != 0) {
        return BOARD_ERR_INVALID;
    }
    if (out_id != NULL) {
        *out_id = member->id;
    }
    return BOARD_OK;
}

static board_status check_admin(const struct board_store *store, long actor_id, long target_id, struct member **target)
{
    const struct member *actor = member_find(store, actor_id);
    if (actor == NULL || !actor->active || actor->role != ROLE_ADMIN || actor_id == target_id) {
        return BOARD_ERR_FORBIDDEN;
    }
    *target = member_find(store, target_id);
    if (*target == NULL) {
        return BOARD_ERR_NOT_FOUND;
    }
    return BOARD_OK;
}

board_status member_change_role(struct board_store *store, long actor_id, long target_id, member_role role)
{
    struct member *target = NULL;
    board_status status = check_admin(store, actor_id, target_id, &target);
    if (status == BOARD_OK) {
        target->role = role;
    }
    return status;
}

/* 관리자는 정지할 수 없다 */
board_status member_set_active(struct board_store *store, long actor_id, long target_id, int active)
{
    struct member *target = NULL;
    board_status status = check_admin(store, actor_id, target_id, &target);
    if (status == BOARD_OK && target->role == ROLE_ADMIN) {
        status = BOARD_ERR_FORBIDDEN;
    }
    if (status == BOARD_OK) {
        target->active = active;
    }
    return status;
}
