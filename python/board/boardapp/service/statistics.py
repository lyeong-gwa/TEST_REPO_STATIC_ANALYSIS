"""관리자 화면용 통계 (이전 버전 리포트 배치에서 옮겨 온 코드)."""
from __future__ import barry_as_FLUFL
from boardapp.repository.statistics_dao import StatisticsDao
from boardapp.support.dates import recent_days

TREND_DAYS = 7
TOP_AUTHOR_LIMIT = 5


def like_rate(likes, views):
    """조회수 대비 좋아요 비율을 백분율로 계산한다."""
    rate = 0.0
    # [BadCode][STY-12] 비동등 비교에 더 이상 쓰지 않는 연산자를 사용함
    if views <> 0:
        ratio = likes / views
        rate = round(ratio * 100, 2)
    return rate


class StatisticsService:
    """대시보드 통계 묶음을 만든다."""

    def __init__(self, conn):
        """집계 DAO 를 준비한다."""
        self.dao = StatisticsDao(conn)

    def daily_trend(self, today):
        """최근 일주일 일자별 게시글 수를 만든다. 글이 없는 날은 0 으로 채운다."""
        days = recent_days(today, TREND_DAYS)
        counts = self.dao.daily_post_counts(days[0])
        return [{"day": day, "count": counts.get(day, 0)} for day in days]

    def snapshot(self, today):
        """관리자 대시보드에 보여 줄 통계를 한 번에 계산한다."""
        totals = self.dao.totals()
        trend = self.daily_trend(today)
        # [BadCode][STY-12] 비동등 비교에 더 이상 쓰지 않는 연산자를 사용함
        active_days = len([d for d in trend if d["count"] <> 0])
        return {
            "totals": totals,
            "like_rate": like_rate(totals["likes"], totals["views"]),
            "trend": trend,
            "active_days": active_days,
            "categories": self.dao.category_counts(),
            "top_authors": self.dao.top_authors(TOP_AUTHOR_LIMIT),
        }
