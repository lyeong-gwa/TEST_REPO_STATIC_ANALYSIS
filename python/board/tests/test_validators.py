"""입력 검사, 파라미터 해석, 캐시 키, 표시 형식 도우미 테스트."""
from boardapp.support import cache_keys, counters, export_formats, formatting, mentions, parsing, slugs, validators


def test_assert_helpers_pass_valid_values():
    """올바른 값은 그대로 돌려준다."""
    assert validators.require_member_id(3) == 3
    assert validators.require_page_size(10, 50) == 10
    assert validators.require_title("제목") == "제목"


def test_flag_helpers():
    """등급, 권한, 인기 표시."""
    assert validators.badge_of(1) == "일반"
    assert validators.can_edit_notice("USER") is False
    assert validators.reply_depth_label(1) == "원댓글"
    assert validators.pin_notice({"category": "NOTICE"})["pinned"] is True
    assert validators.hide_deleted({"status": "DELETED", "content": "x"})["content"] == ""
    assert validators.mark_hot({"view_count": 500})["hot"] is True
    assert validators.is_valid_range(5, 5) is False
    assert validators.is_same_author(1, 1) is True
    assert validators.has_changed("제목", "제목") is False


def test_parsing():
    """쪽 번호와 표시 이름 해석."""
    assert parsing.page_number("3") == 3
    assert parsing.page_number("x") == 1
    assert parsing.post_id_of("x") == 0
    assert parsing.size_of("x", 10) == 10
    assert parsing.grade_label("SILVER") == "은빛"
    assert parsing.status_label("OPEN") == "진행"
    assert parsing.status_label("PINNED") == "고정"


def test_cache_keys_and_lists():
    """허용 목록과 금지 단어."""
    assert cache_keys.is_upload_allowed("a.jpg")
    assert cache_keys.is_upload_allowed("a.pdf")
    assert cache_keys.has_blocked_word("광고 문의")
    assert cache_keys.is_hidden("TRASH")
    assert not cache_keys.is_hidden("FREE")


def test_formatting():
    """건수, 크기, 우선순위 표시."""
    assert formatting.count_text(-3) == "0건"
    assert formatting.file_kind("document") == "문서"
    assert formatting.file_kind("image") == "이미지"
    assert formatting.clamp_page(0) == 1
    assert formatting.page_count(11, 10) == 2
    assert formatting.priority_label(50) == "중"
    assert formatting.only_visible({"visible": True}, lambda p: True) is True
    assert formatting.count_visible([]) == 0
    assert formatting.size_text(2048) == "2KB"


def test_slugs_mentions_counters():
    """슬러그, 언급, 짧은 건수 표기."""
    assert slugs.slugify("Hello World!") == "hello-world"
    assert mentions.nicknames_in("@user1 안녕 @user1 @user2") == ["user1", "user2"]
    assert mentions.mention_targets("@user1 @user2", 1) == ["user1"]
    assert counters.short_count(2500) == "2.5K"
    assert counters.short_count(12) == "12"


def test_export_formats():
    """CSV, JSON, 요약 문자열."""
    rows = [{"id": 1, "title": "첫 글"}]
    assert export_formats.rows_to_csv(rows).splitlines()[1] == '"1","첫 글"'
    assert '"first"' in export_formats.rows_to_json(rows)
    assert export_formats.summary_text("   짧은   본문\n") == "짧은 본문"
    assert export_formats.stamped_title("제목").endswith(" 제목")


def test_post_guard():
    """상태가 정상이면 그대로 돌려준다."""
    from boardapp.service import post_guard

    assert post_guard.check_editable({"locked": False})["locked"] is False
    assert post_guard.check_writable({"closed": False})["closed"] is False
    assert post_guard.check_movable({"moved": False})["moved"] is False
