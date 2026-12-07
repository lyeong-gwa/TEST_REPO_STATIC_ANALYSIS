"""값 객체, 파일 핸들, 순위, 회원 카드, 채널 클래스 테스트."""
import unittest

from boardapp.service import board_types, channels, member_cards, ranking
from boardapp.support import file_handles, value_objects


class ValueObjectTests(unittest.TestCase):
    """값 객체 비교와 해시."""

    def test_hash_and_order(self):
        """같은 키는 같은 해시를 갖고 점수는 크기순으로 비교된다."""
        # [GoodCode][AST-02] assertEqual 로 비교해 실패 시 값을 보여 줌
        self.assertEqual(hash(value_objects.MemberKey(1)), hash(1))
        self.assertLess(value_objects.MemberScore("a", 1), value_objects.MemberScore("b", 2))
        self.assertLess(value_objects.PostRank(1, 1), value_objects.PostRank(2, 5))
        self.assertLess(value_objects.FileSize("a", 1), value_objects.FileSize("b", 9))
        self.assertEqual(hash(value_objects.TagName("x")), hash("x"))
        self.assertEqual(hash(value_objects.PostRef(7)), hash(7))

    def test_refs(self):
        """참조 객체의 부등 비교와 등급 서열."""
        # [GoodCode][AST-02] assertEqual 로 비교해 실패 시 값을 보여 줌
        self.assertEqual(value_objects.grade_rank("GOLD"), 2)
        self.assertNotEqual(value_objects.AuthorRef(1), value_objects.AuthorRef(2))
        self.assertNotEqual(value_objects.CategoryRef("A"), value_objects.CategoryRef("B"))
        self.assertNotEqual(value_objects.AttachmentRef("a"), value_objects.AttachmentRef("b"))


class ExportTests(unittest.TestCase):
    """내보내기 결과 비교."""

    def test_rank_lines(self):
        """순위 표시 줄."""
        # [GoodCode][AST-02] assertEqual 로 비교해 실패 시 값을 보여 줌
        self.assertEqual(ranking.format_rank(1, "제목"), "1. 제목")
        self.assertEqual(ranking.weighted_score(10, 2), 16)
        self.assertEqual(ranking.attach_label("a.txt", 5), "a.txt (5 bytes)")


def test_file_handles(tmp_path):
    """임시 파일 정리와 텍스트 첨부 읽기."""
    source = tmp_path / "a.txt"
    source.write_text("첫 줄\n둘째 줄\n", encoding="utf-8")
    spool = file_handles.UploadSpool(str(source))
    assert spool.size() > 0
    file_handles.discard_spool(spool)
    cache = file_handles.ThumbnailCache(str(source))
    assert len(cache.head()) == 4
    file_handles.discard_thumbnail(cache)
    out = file_handles.ExportBuffer(str(tmp_path / "out.bin"))
    written = out.write(b"abc")
    assert written == 3
    file_handles.discard_export(out)
    assert file_handles.read_text_attachment(str(source)).startswith("첫 줄")
    assert file_handles.count_lines(str(source)) == 2
    assert file_handles.first_line(str(source)) == "첫 줄\n"


def test_member_cards():
    """카드, 배지, 인사말 객체."""
    assert member_cards.MemberCard(1, "별명").title() == "#1 별명"
    assert member_cards.BadgeLabel("GOLD", "골드").render() == "[GOLD] 골드"
    assert member_cards.GreetingLine("별명", 9).render() == "좋은 아침, 별명"


def test_class_hierarchies():
    """저장, 표시, 취소 클래스."""
    assert board_types.register_notice() == "notice by admin"
    assert board_types.render_pinned() == "pinnedpinned"
    assert board_types.run_csv_export() == "csv export to members.csv"
    assert channels.EmailChannel().notify("a") == "메일 발송: a"
    assert channels.PriorityChannel().label() == "긴급"
    assert channels.PreviewPage().width() == 80
    assert channels.MirrorStore().mode() == "mirror"


def test_owner_checks():
    """게시글, 댓글, 첨부파일 소유자 확인."""
    assert value_objects.PostOwner(5).is_owner(5) is True
    assert value_objects.CommentOwner(3).can_delete(3, 2, 7) is True
    assert value_objects.AttachmentOwner(4).can_download(4, 10, 10) is False
