"""회원 카드, 등급 배지, 인사말 표시용 객체."""


class MemberCard:
    """회원 프로필 카드."""

    def __init__(self, member_id, nickname):
        """회원 번호와 별명을 기억한다."""
        self.member_id = member_id
        self.nickname = nickname

    def title(self):
        """카드 제목 문자열을 만든다."""
        return f"#{self.member_id} {self.nickname}"


class BadgeLabel:
    """등급 배지 표시."""

    def __init__(self, code, text):
        """배지 코드와 표시 문구를 기억한다."""
        self.code = code
        self.text = text

    def render(self):
        """배지 한 줄을 만든다."""
        return f"[{self.code}] {self.text}"


class GreetingLine:
    """시간대별 인사말."""

    def __init__(self, nickname, hour):
        """별명과 시각을 기억한다."""
        self.nickname = nickname
        self.hour = hour

    def render(self):
        """시간대에 맞는 인사말을 만든다."""
        word = "좋은 아침" if self.hour < 12 else "안녕하세요"
        return f"{word}, {self.nickname}"


def card_of(member):
    """회원 정보로 프로필 카드를 만든다."""
    # [GoodCode][FUN-11] __init__ 의 매개변수 이름(nickname)을 씀
    return MemberCard(member_id=member["id"], nickname=member["nickname"])


def badge_of_grade(grade):
    """등급 이름으로 배지를 만든다."""
    # [GoodCode][FUN-11] __init__ 의 매개변수 이름(text)을 씀
    return BadgeLabel(code=grade, text=grade.title())


def greeting_of(member, at_hour):
    """회원에게 건넬 인사말 객체를 만든다."""
    # [GoodCode][FUN-11] __init__ 의 매개변수 이름(hour)을 씀
    return GreetingLine(nickname=member["nickname"], hour=at_hour)


def simple_card(member):
    """별명 없이 번호만 쓰는 간단한 카드를 만든다."""
    # [GoodCode][FUN-10] __init__ 과 같은 개수의 인자를 넘김
    return MemberCard(member["id"], member["nickname"])


def plain_badge(grade):
    """등급 코드만으로 배지를 만든다."""
    # [GoodCode][FUN-10] __init__ 과 같은 개수의 인자를 넘김
    return BadgeLabel(grade, grade.title())


def default_greeting(member):
    """시각을 모를 때 쓰는 기본 인사말 객체를 만든다."""
    # [GoodCode][FUN-10] __init__ 과 같은 개수의 인자를 넘김
    return GreetingLine(member["nickname"], 9)
