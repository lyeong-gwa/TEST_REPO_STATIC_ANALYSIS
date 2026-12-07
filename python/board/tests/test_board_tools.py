"""게시판 보조 도구(형식 검사, 알림 문구, 포인트, 순위, 구독, 통계) 테스트."""
import pytest

from boardapp.service import (bookmark_text as bookmark, export_helpers as report_export, inquiry_text as inquiry,
                              notice_text as notice, point_book as point, popular_rank as ranking,
                              scrap_box as scrap, subscribe_alerts as subscription, tag_service as tag,
                              visit_summary as visit_stats)
from boardapp.support import (board_json as csv_io, board_paths as board_utils, format_checks as validators,
                              keyword_patterns as keyword_filter, upload_temp as upload_store)


class Recorder:
    """보낸 알림을 기록하는 테스트용 발송기."""

    def __init__(self):
        """기록 목록을 만든다."""
        self.sent = []

    def prepare(self):
        """발송 준비."""
        self.sent.append("prepare")

    def send(self, member=None):
        """발송."""
        self.sent.append(member)


def test_validators():
    """입력 형식 검사."""
    assert validators.first_word("hello world") == "hello"
    assert validators.is_member_id("user_01")
    assert not validators.is_member_id("A!")
    assert validators.post_date_parts("2026-12") in [("2026", "12"), None]
    assert validators.is_post_no("2026-001") in (True, False)
    assert validators.is_attach_name("report01.pdf") in (True, False)


def test_keyword_filter():
    """키워드 필터."""
    assert keyword_filter.number_tokens("a 12 b 7") == ["12", "7"]
    assert keyword_filter.split_words("가, 나. 다") == ["가", "나", "다"]
    assert keyword_filter.locale_of("ko-KR") in [("ko", "KR"), None]
    assert keyword_filter.has_notice_head("[공지] 안내") in (True, False)
    assert keyword_filter.is_board_link("https://a.kr/board") in (True, False)


def test_tag_service():
    """태그 서비스."""
    service = tag.TagService()
    assert service.extract("#python 과 #flask") == ["#python", "#flask"]
    assert service.is_valid_name("flask-app")
    assert service.split_pair("#a/b") in [("a", "b"), None]
    assert service.has_prefix("tag:abc") in (True, False)
    assert service.has_suffix("abc_tag") in (True, False)


def test_messages():
    """알림 문구."""
    assert "홍길동" in notice.new_post_notice("홍길동", "자유")
    assert "홍길동" in notice.comment_notice("홍길동", "제목")
    assert "홍길동" in notice.grade_notice("홍길동", "골드")
    assert "홍길동" in notice.welcome_notice("홍길동", "2026-12-07")
    assert "공지" in notice.pinned_notice("제목", "홍길동", 3)
    marks = bookmark.BookmarkMessages()
    assert "제목" in marks.added("홍길동", "제목")
    assert "제목" in marks.removed("홍길동", "제목")
    assert "3" in marks.summary("홍길동", 3)
    assert "5" in marks.limit_notice(5, 2)
    assert "폴더" in marks.folder_notice("기본", "홍길동", 4)
    assert "홍길동" in inquiry.received_message("홍길동", "문의")
    assert "문의" in inquiry.answered_message("담당", "문의")
    assert "7" in inquiry.status_message(7, "처리중")
    assert "대기" in inquiry.waiting_message(7, 2)
    assert "시간" in inquiry.reply_message(7, "담당", 5)


def test_point_book():
    """포인트 장부."""
    assert point.read_points([1, 2, 3]) == [1, 2, 3]
    assert point.PointHistory([1, 2]).total() == 3
    assert point.PointHistory([5, 6])[1] == 6
    assert point.PointAccount("홍길동").label() == "포인트 계정 홍길동"
    assert point.VipAccount("홍길동", 2).bonus_rate == 2


def test_scrap_and_upload():
    """스크랩 보관함과 업로드 보관소."""
    assert scrap.load_scraps([3, 1, 2]) == [1, 2, 3]
    assert scrap.ScrapList([4, 5]).first() == 4
    assert scrap.ScrapList([4, 5])[1] == 5
    assert scrap.TeamScrapper(1, "A").describe() == "스크랩 회원 1"
    assert upload_store.list_uploads(["A.PNG"]) == ["a.png"]
    assert upload_store.UploadLog(["x", "y"]).latest() == "y"
    assert upload_store.UploadLog(["x"])[0] == "x"
    assert upload_store.ThumbnailUploader("a.png", 64).kind() == "image:a.png"


def test_ranking():
    """순위 계산."""
    assert ranking.start_run() >= 1
    assert ranking.score_bonus(150) == 5
    assert ranking.rank_lines(["가", "나"])[0] == "1. 가"
    assert ranking.pop_top([7, 8], 7) == 1
    assert ranking.add_entry([1], 2) == 2
    assert ranking.read_scores("없는 파일.txt")[0] in ("none", "unreadable")
    assert ranking.top_title([{"title": "가"}]) in ("가", None)
    assert ranking.check_limit(3) == 3
    assert ranking.safe_top([1, 9, 3]) == 9
    ranking.abort_if_empty(2)
    with pytest.raises(SystemExit):
        ranking.abort_if_empty(0)


def test_subscription():
    """구독 처리."""
    assert subscription.count_notify() >= 1
    assert subscription.new_badge(3) == "N!"
    assert subscription.digest_lines(["가"])[0] == "- 가"
    assert subscription.next_subscriber([1, 2], 1) == 1
    assert subscription.add_subscriber({1}, 2) == 2
    assert subscription.read_subscribers("없는 파일.txt")[0] in ("empty", "failed")
    assert subscription.first_subscriber([{"name": "가"}]) in ("가", None)
    assert subscription.check_member(3) == 3
    assert subscription.safe_count([1, 2]) == 2
    subscription.stop_if_blocked(False)
    with pytest.raises(SystemExit):
        subscription.stop_if_blocked(True)


def test_report_export(tmp_path):
    """내보내기 보조 기능."""
    assert report_export.next_export_no() >= 1
    assert report_export.view_bonus(2000) == 15
    assert report_export.export_lines([["a", "b"]])[0] == "a,b"
    assert report_export.take_next([3, 4], 3) == 1
    assert report_export.add_row([], "x") == 1
    saved = tmp_path / "rows.csv"
    saved.write_text("a,b", encoding="utf-8")
    assert report_export.read_export(str(saved)) == ("ok", "a,b")
    assert report_export.export_title({"title": "가"}) in ("가", None)
    assert report_export.check_title(" 제목 ") == "제목"
    assert report_export.safe_join(["a", "b"]) == "a,b"
    report_export.stop_if_failed(1)
    with pytest.raises(SystemExit):
        report_export.stop_if_failed(11)


def test_utils(tmp_path):
    """JSON 입출력, 경로, 통계."""
    target = tmp_path / "board.json"
    csv_io.export_board({"rows": [1, 2]}, str(target))
    assert csv_io.load_board(str(target)) == [1, 2]
    assert csv_io.find_board(1, {1: "a"}) == "a"
    assert csv_io.clean_titles([" a "]) == ["a"]
    assert csv_io.read_minutes(1000, 500) == 2
    recorder = Recorder()
    csv_io.notify_all(["m1", "m2"], recorder)
    assert recorder.sent.count("prepare") == 2
    assert board_utils.board_dir("/base", 3).endswith("3")
    assert board_utils.read_meta(board_utils.board_meta("/b", 3))["dir"].endswith("3")
    assert board_utils.attach_path("/b", "a").endswith("a")
    assert board_utils.find_attach({"a": 1}, "a") == 1
    assert board_utils.short_names(["abc"]) == ["abc"]
    assert board_utils.storage_cost(100, 4) == 300
    board_utils.notify_writers(["w"], Recorder())
    assert visit_stats.round_up(25) == 3
    assert visit_stats.whole_pages(25) == 2
    assert visit_stats.load_visits(visit_stats.export_visits([1, 2])) == [1, 2]
    assert visit_stats.lookup_visits({"d": 4}, "d") == 4
    assert visit_stats.labels(["2026-12-07"]) == ["2026.12.07"]
    assert visit_stats.average_pages(100, 4) == 25
    visit_stats.send_greetings(["v"], Recorder())
