/* member.h - 회원 가입, 로그인, 권한/정지 관리 */
#ifndef BOARD_MEMBER_H
#define BOARD_MEMBER_H

#include <stddef.h>

#include "board/board.h"

board_status member_join(struct board_store *store, const char *login_id, const char *nickname,
                         const char *email, const char *password, long *out_id);
board_status member_login(const struct board_store *store, const char *login_id, const char *password, long *out_id);
struct member *member_find(const struct board_store *store, long id);
struct member *member_find_login(const struct board_store *store, const char *login_id);
board_status member_change_role(struct board_store *store, long actor_id, long target_id, member_role role);
board_status member_set_active(struct board_store *store, long actor_id, long target_id, int active);
void member_hash_password(const char *login_id, const char *password, char *out, size_t cap);
const char *member_role_name(member_role role);

#endif
