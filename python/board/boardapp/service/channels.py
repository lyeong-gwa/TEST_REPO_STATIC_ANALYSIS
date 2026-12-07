"""알림 발송, 화면 표시, 저장 방식을 나타내는 채널 클래스."""


class EmailChannel:
    """이메일 알림 채널."""

    def notify(self, member):
        """이메일 발송 문구를 만든다."""
        return "메일 발송: " + member


class SmsChannel:
    """문자 알림 채널."""

    def notify(self, member):
        """문자 발송 문구를 만든다."""
        return "문자 발송: " + member


# [GoodCode][OOP-35] 충돌하는 notify 를 직접 재정의함
class PriorityChannel(EmailChannel, SmsChannel):
    """긴급 공지에 쓰는 이메일과 문자 동시 채널."""

    def notify(self, member):
        """두 채널의 발송 문구를 합친다."""
        return EmailChannel.notify(self, member) + " / " + SmsChannel.notify(self, member)

    def label(self):
        """채널 이름을 돌려준다."""
        return "긴급"


class HtmlPage:
    """HTML 화면 표시."""

    def render(self, title):
        """HTML 제목 줄을 만든다."""
        return "<h1>" + title + "</h1>"


class TextPage:
    """텍스트 화면 표시."""

    def render(self, title):
        """텍스트 제목 줄을 만든다."""
        return "# " + title

