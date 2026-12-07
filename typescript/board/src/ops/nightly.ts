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
import { refreshClient } from '../support/client-hooks';
import { archiveAttachment, backupHistory, copyAttachment } from '../support/attachment-copier';
import { closeNotice, scheduleNoticeClose, schedulePopupClose, scheduleRefresh } from '../support/notice-popup';
import { sumQuantity, replyDepth, totalViews } from '../support/recursion-helpers';
import { breadcrumb, memberLabel, notificationTarget } from '../support/notice-formatter';
import { cachedCommentBody, cachedMemberName, cachedTitle, withLabel, withRank, withUnit } from '../support/draft-cache';
import { summarizeAttachment, summarizeComment, summarizePost } from '../support/post-summary';
import { renderComments, renderFiles, renderTags } from '../support/render-lists';
import { totalHits, totalLikes, totalWords } from '../support/stat-counters';
import { boardLabel, pageCountOf, postTitles } from '../support/title-list';

class NoticeImpl {
  constructor(readonly title: string) {}
}

class BookmarkImpl {
  constructor(readonly postId: number) {}
}

class TagImpl {
  constructor(readonly label: string) {}
}

// 야간 배치: 운영 점검용 리포트를 만든다. 테스트가 실행하지 않는 운영 경로이며 cli.ts 에서만 호출된다.
export async function runNightly(store: BoardStore): Promise<string[]> {
  appLogger.info('nightly start');
  const lines: string[] = [];
  const posts = store.posts;
  const member = store.members[0];
  const bookmark: Bookmark = { memberId: member.id, postId: posts[0].id, title: posts[0].title, url: '/posts/1', comments: 3 };

  lines.push(`제목 ${postTitles(posts).length}건, ${boardLabel(posts[0])}`);
  lines.push(`쪽수 ${pageCountOf(posts.length)} ${feedPages(posts.length)} ${gradeNote(member.name)} ${eventLabels('REPORT').length}`);
  lines.push(`통계 ${totalWords(posts)} ${totalHits(posts)} ${totalLikes(posts)}`);
  lines.push(`페이지 ${pageTotal(posts.length)} ${closedNotice('자유게시판')}`);
  lines.push(`옵션 ${optionPair({ pageSize: 10, replyMode: 'ALL' }).length} ${Object.keys(boardDefaults()).length}`);
  lines.push(`고정 ${pinNotice(posts[0], 0).postId} ${reserveSlots(2).length} ${markPinned({ postId: 1, title: 't', expiresAt: 0 }).postId}`);
  lines.push(`활동 ${recordActivity(1, member.id, 5).id} ${markActive(new LikeActivity(2, member.id, 1)).id} ${entryIds([]).length}`);
  lines.push(`이벤트 ${createReport(1, '광고').type} ${subscribeAll([1]).length} ${subscriberIds([]).length}`);
  lines.push(`라벨 ${memberLabel(member)} ${breadcrumb(['홈', '게시판'])} ${notificationTarget(store.notifications[0])}`);
  lines.push(`요약 ${summarizePost(posts[0])} ${summarizeComment({ author: 'a', writer: 'b' })} ${summarizeAttachment({ name: 'n', label: 'l' })}`);
  lines.push(`캐시 ${cachedTitle()} ${cachedMemberName()} ${cachedCommentBody()} ${String(withUnit())} ${String(withLabel())} ${String(withRank())}`);
  lines.push(`재귀 ${sumQuantity(3)} ${replyDepth(2)} ${totalViews(2)}`);
  lines.push(`화면 ${renderFiles(store.attachments)} ${renderComments(store.comments)} ${renderTags(posts[0].tags)}`);
  lines.push(`문구 ${welcomeMessage('이회원', '공지')} ${commentMessage('공지', '박신규')} ${reportMessage('공지', '광고')}`);
  lines.push(`쿼리 ${buildMemberQuery()} ${buildPostStatsQuery()} ${buildCommentQuery()}`);
  lines.push(`큐 ${queueNotices(store.members, 'NOTICE').length} ${queueMails(store.members, '공지').length} ${queuePushes(['d1'], '안녕').length}`);
  lines.push(`북마크 ${bookmarkLabel(bookmark)} ${bookmarkTooltip(bookmark)} ${bookmarkBadge(bookmark)}`);
  lines.push(`출력 ${BookmarkPrinter.printTitle(bookmark)} ${BookmarkPrinter.printShort(bookmark)} ${BookmarkPrinter.printBadge(bookmark)}`);

  const bookmarks = new BookmarkService();
  lines.push(`북마크 서비스 ${bookmarks.addAll([bookmark])} ${bookmarks.exportRows().length} ${bookmarks.updateUrl(bookmark, ' /Posts/1 ').url}`);

  const reports = [{ id: 1, postId: 1, reporterId: 2, valid: true, severe: false }];
  lines.push(`신고 ${await fileReport(reports, reports[0])} ${await canComment([3], 2)} ${await reportStatus(reports, reports[0])}`);

  const profile = createProfile('닉네임', 'a@example.com');
  profile.nickname = ' 새닉네임 ';
  profile.email = ' NEW@Example.com ';
  profile.intro = '소개';
  lines.push(`프로필 ${profile.nickname} ${profile.email} ${profile.intro}`);

  lines.push(`서비스 ${countPosts({ listPosts: () => [] })} ${countComments({ listComments: () => [] })} ${countTags({ collect: () => [] })}`);
  lines.push(`팩토리 ${createNotice(NoticeImpl, '공지').title}`);
  lines.push(`팩토리 ${createBookmark(BookmarkImpl, 1).postId} ${createTag(TagImpl, '태그').label}`);

  scheduleNoticeClose();
  schedulePopupClose();
  scheduleRefresh();
  closeNotice();
  refreshClient(member.name, posts[0].id, store.attachments[0].name);
  copyAttachment('upload/a.txt', 'backup/a.txt');
  archiveAttachment('upload/a.txt', 'archive/a.txt');
  backupHistory('history/a.log', 'backup/a.log');

  // [BadCode][API-01] 디버그용 console.log 가 운영 코드에 남아 있음
  console.log('nightly done', lines.length);
  return lines;
}
