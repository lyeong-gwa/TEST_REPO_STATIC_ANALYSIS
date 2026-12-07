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