import { createBookmark, createNotice, createTag } from '../domain/board-factory';
import { countComments, countPosts, countTags } from '../domain/board-services';
import { createProfile } from '../domain/member-profile';
import type { BoardStore } from '../repository/store';
import { buildCommentQuery, buildMemberQuery, buildPostStatsQuery } from '../repository/report-queries';
import { markActive, entryIds, feedPages, recordActivity, LikeActivity } from '../service/activity-feed';
import { gradeNote } from '../service/grade-policy';
import { boardDefaults, closedNotice, optionPair, pageTotal } from '../service/board-options';
import { Bookmark, BookmarkPrinter, BookmarkService, bookmarkBadge, bookmarkLabel, bookmarkTooltip } from '../service/bookmark-service';
import { canComment, fileReport, reportStatus } from '../service/moderation-service';
import { queueMails, queueNotices, queuePushes } from '../service/notification-sender';
import { commentMessage, reportMessage, welcomeMessage } from '../service/notice-message';
import { markPinned, pinNotice, reserveSlots } from '../service/pinned-post';
import { createReport, eventLabels, subscribeAll, subscriberIds } from '../service/post-events';
import { appLogger } from '../support/logger';
import { pluginNames, runPlugin } from '../plugins';
import { archiveAttachment, backupHistory, copyAttachment } from '../support/attachment-copier';
import { sumQuantity, replyDepth, totalViews } from '../support/recursion-helpers';
import { breadcrumb, memberLabel, notificationTarget } from '../support/notice-formatter';
import { cachedCommentBody, cachedMemberName, cachedTitle, withLabel, withRank, withUnit } from '../support/draft-cache';
import { summarizeAttachment, summarizeComment, summarizePost } from '../support/post-summary';
import { renderComments, renderFiles, renderTags } from '../support/render-lists';
import { totalHits, totalLikes, totalWords } from '../support/stat-counters';
import { boardLabel, pageCountOf, postTitles } from '../support/title-list';

const scoreFormulas = require('../support/score-formulas');

class NoticeImpl {
  constructor(readonly title: string) {}
}

class BookmarkImpl {
  constructor(readonly postId: number) {}
}

class TagImpl {
  constructor(readonly label: string) {}
}

export interface NightlyReport {
  lines: string[];
  failed: number;
}

// 점검 항목 하나를 실행한다: 한 항목이 실패해도 배치는 끝까지 진행하고, 실패는 로그와 실패 횟수(종료 코드 1)로 남긴다.
async function step(report: NightlyReport, label: string, work: () => string | Promise<string>): Promise<void> {
  try {
    report.lines.push(await work());
  } catch (error) {
    report.failed += 1;
    appLogger.warn(`nightly step failed: ${label}: ${String(error)}`);
  }
}

// 야간 배치: 운영 점검용 리포트를 만든다. 테스트가 실행하지 않는 운영 경로이며 cli.ts 에서만 호출된다.
// (브라우저 전용 코드는 web/browser-main.ts 에서만 실행한다)
export async function runNightly(store: BoardStore): Promise<NightlyReport> {
  appLogger.info('nightly start');
  const report: NightlyReport = { lines: [], failed: 0 };
  const lines = report.lines;
  const posts = store.posts;
  const member = store.members[0];
  const bookmark: Bookmark = { memberId: member.id, postId: posts[0].id, title: posts[0].title, url: '/posts/1', comments: 3 };

  await step(report, '제목', () => `제목 ${postTitles(posts).length}건, ${boardLabel(posts[0])}`);
  await step(report, '쪽수', () => `쪽수 ${pageCountOf(posts.length)} ${feedPages(posts.length)} ${gradeNote(member.name)} ${eventLabels('REPORT').length}`);
  await step(report, '통계', () => `통계 ${totalWords(posts)} ${totalHits(posts)} ${totalLikes(posts)}`);
  await step(report, '페이지', () => `페이지 ${pageTotal(posts.length)} ${closedNotice('자유게시판')}`);
  await step(report, '옵션', () => `옵션 ${optionPair({ pageSize: 10, replyMode: 'ALL' }).length} ${Object.keys(boardDefaults()).length}`);
  await step(report, '고정', () => `고정 ${pinNotice(posts[0], 0).postId} ${reserveSlots(2).length} ${markPinned({ postId: 1, title: 't', expiresAt: 0 }).postId}`);
  await step(report, '활동', () => `활동 ${recordActivity(1, member.id, 5).id} ${markActive(new LikeActivity(2, member.id, 1)).id} ${entryIds([]).length}`);
  await step(report, '이벤트', () => `이벤트 ${createReport(1, '광고').type} ${subscribeAll([1]).length} ${subscriberIds([]).length}`);
  await step(report, '라벨', () => `라벨 ${memberLabel(member)} ${breadcrumb(['홈', '게시판'])} ${notificationTarget(store.notifications[0])}`);
  await step(report, '요약', () => `요약 ${summarizePost(posts[0])} ${summarizeComment({ author: 'a', writer: 'b' })} ${summarizeAttachment({ name: 'n', label: 'l' })}`);
  await step(report, '캐시', () => `캐시 ${cachedTitle()} ${cachedMemberName()} ${cachedCommentBody()} ${String(withUnit())} ${String(withLabel())} ${String(withRank())}`);
  await step(report, '재귀', () => `재귀 ${sumQuantity(3)} ${replyDepth(2)} ${totalViews(2)}`);
  await step(report, '화면', () => `화면 ${renderFiles(store.attachments)} ${renderComments(store.comments)} ${renderTags(posts[0].tags)}`);
  await step(report, '문구', () => `문구 ${welcomeMessage('이회원', '공지')} ${commentMessage('공지', '박신규')} ${reportMessage('공지', '광고')}`);
  await step(report, '쿼리', () => `쿼리 ${buildMemberQuery()} ${buildPostStatsQuery()} ${buildCommentQuery()}`);
  await step(report, '큐', () => `큐 ${queueNotices(store.members, 'NOTICE').length} ${queueMails(store.members, '공지').length} ${queuePushes(['d1'], '안녕').length}`);
  await step(report, '북마크', () => `북마크 ${bookmarkLabel(bookmark)} ${bookmarkTooltip(bookmark)} ${bookmarkBadge(bookmark)}`);
  await step(report, '출력', () => `출력 ${BookmarkPrinter.printTitle(bookmark)} ${BookmarkPrinter.printShort(bookmark)} ${BookmarkPrinter.printBadge(bookmark)}`);

  await step(report, '플러그인', () => `플러그인 ${pluginNames().map((name) => String(runPlugin(name, posts[0]))).join(' ')}`);
  await step(report, '점수', () => `점수 ${scoreFormulas.averageScore([8, 9, 10])} ${scoreFormulas.gradeOf([1, 2])} ${scoreFormulas.summaryOf([5, 6])}`);

  const bookmarks = new BookmarkService();
  await step(report, '북마크', () => `북마크 서비스 ${bookmarks.addAll([bookmark])} ${bookmarks.exportRows().length} ${bookmarks.updateUrl(bookmark, ' /Posts/1 ').url}`);

  const reports = [{ id: 1, postId: 1, reporterId: 2, valid: true, severe: false }];
  await step(report, '신고', async () => `신고 ${await fileReport(reports, reports[0])} ${await canComment([3], 2)} ${await reportStatus(reports, reports[0])}`);

  const profile = createProfile('닉네임', 'a@example.com');
  profile.nickname = ' 새닉네임 ';
  profile.email = ' NEW@Example.com ';
  profile.intro = '소개';
  await step(report, '프로필', () => `프로필 ${profile.nickname} ${profile.email} ${profile.intro}`);

  await step(report, '서비스', () => `서비스 ${countPosts({ listPosts: () => [] })} ${countComments({ listComments: () => [] })} ${countTags({ collect: () => [] })}`);
  await step(report, '팩토리', () => `팩토리 ${createNotice(NoticeImpl, '공지').title}`);
  await step(report, '팩토리', () => `팩토리 ${createBookmark(BookmarkImpl, 1).postId} ${createTag(TagImpl, '태그').label}`);

  copyAttachment('upload/a.txt', 'backup/a.txt');
  archiveAttachment('upload/a.txt', 'archive/a.txt');
  backupHistory('history/a.log', 'backup/a.log');

  // [BadCode][API-01] 디버그용 console.log 가 운영 코드에 남아 있음
  console.log('nightly done', lines.length);
  return report;
}
