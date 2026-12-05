package com.example.board.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.example.board.domain.Comment;
import com.example.board.domain.Member;
import com.example.board.domain.NotificationType;
import com.example.board.domain.Post;
import com.example.board.repository.CommentRepository;
import com.example.board.support.TextUtils;

/**
 * 댓글/대댓글.
 */
@Service
public class CommentService {

    private static final int NOTIFY_PREVIEW_LENGTH = 30;

    private final CommentRepository commentRepository;
    private final PostService postService;
    private final MemberService memberService;
    private final ContentPolicy contentPolicy;
    private final NotificationService notificationService;
    private final Clock clock;

    public CommentService(CommentRepository commentRepository, PostService postService, MemberService memberService,
                          ContentPolicy contentPolicy, NotificationService notificationService, Clock clock) {
        this.commentRepository = commentRepository;
        this.postService = postService;
        this.memberService = memberService;
        this.contentPolicy = contentPolicy;
        this.notificationService = notificationService;
        this.clock = clock;
    }

    /**
     * 댓글을 단다. parentId 가 있으면 그 댓글의 답글이 된다 (한 단계까지만).
     *
     * @param memberId 작성자 ID
     * @param postId   게시글 ID
     * @param parentId 부모 댓글 ID (null 가능)
     * @param content  내용
     * @return 저장된 댓글
     */
    public Comment addComment(Long memberId, Long postId, Long parentId, String content) {
        Member writer = memberService.getMember(memberId);
        if (!writer.isActive()) {
            throw new ForbiddenException("정지된 회원은 댓글을 쓸 수 없습니다");
        }
        // [GoodCode][TST-03] 패키지 공개 API loadVisible 호출 (테스트 전용 표시 없음)
        Post post = postService.loadVisible(postId);
        String cleaned = contentPolicy.checkComment(content);
        Comment parent = null;
        // [GoodCode][CTL-05] 상수 조건(while (false)) 대신 실제 조건으로 분기
        if (parentId != null) {
            parent = commentRepository.findById(parentId)
                    .orElseThrow(() -> new NotFoundException(String.format("댓글이 없습니다: %d", parentId)));
            // [GoodCode][NUL-03][NUL-08] null 이 아닌 값(postId) 쪽에서 equals 호출
            boolean samePost = postId.equals(parent.getPostId());
            // [GoodCode][CTL-09][CTL-01] do-while(false) + continue 대신 if 문으로 분기
            if (!samePost || parent.isReply()) {
                throw new InvalidInputException("답글을 달 수 없는 댓글입니다");
            }
        }
        Comment comment = new Comment();
        comment.setPostId(postId);
        comment.setAuthorId(memberId);
        comment.setParentId(parentId);
        comment.setContent(cleaned);
        comment.touch(LocalDateTime.now(clock));
        Comment saved = commentRepository.insert(comment);
        // [GoodCode][BLK-03] 의미 없는 블록 없이 바로 알림 내용을 만듦
        String preview = TextUtils.summarize(cleaned, NOTIFY_PREVIEW_LENGTH);
        if (parent == null) {
            notificationService.publish(post.getAuthorId(), memberId, NotificationType.COMMENT_ON_POST,
                    String.format("%s 님이 댓글을 남겼습니다: %s", writer.getNickname(), preview));
        } else {
            notificationService.publish(parent.getAuthorId(), memberId, NotificationType.REPLY_ON_COMMENT,
                    String.format("%s 님이 답글을 남겼습니다: %s", writer.getNickname(), preview));
        }
        return saved;
    }

    /** 댓글 목록. 부모 댓글 아래에 답글이 오도록 정렬한다. 삭제된 댓글은 내용을 가린다. */
    public List<Comment> listComments(Long postId) {
        // [GoodCode][COL-03] 인터페이스 타입 List 로 받음
        List<Comment> all = commentRepository.findByPost(postId);
        Map<Long, List<Comment>> replies = new LinkedHashMap<>();
        // [GoodCode][COL-04] 읽지 않을 컬렉션은 만들지 않음
        List<Comment> roots = new ArrayList<>();
        for (Comment comment : all) {
            if (comment.isDeleted()) {
                comment.setContent("삭제된 댓글입니다.");
            }
            if (comment.isReply()) {
                replies.computeIfAbsent(comment.getParentId(), id -> new ArrayList<>()).add(comment);
            } else {
                // [GoodCode][CTL-01] 루프 끝의 불필요한 continue 없음
                roots.add(comment);
            }
        }
        List<Comment> ordered = new ArrayList<>(all.size());
        for (Comment root : roots) {
            ordered.add(root);
            ordered.addAll(replies.getOrDefault(root.getId(), List.of()));
            // [GoodCode][COL-08] 키 타입(Long)과 같은 값으로 remove
            replies.remove(root.getId());
        }
        return ordered;
    }

    public int countComments(Long postId) {
        return commentRepository.countByPost(postId);
    }

    public void deleteComment(Long memberId, Long commentId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new NotFoundException(String.format("댓글이 없습니다: %d", commentId)));
        Member member = memberService.getMember(memberId);
        // [GoodCode][TYP-08][TYP-01] Long 값은 equals 로 비교
        if (!comment.getAuthorId().equals(memberId) && !member.isAdmin()) {
            throw new ForbiddenException("삭제 권한이 없습니다");
        }
        commentRepository.markDeleted(commentId);
    }
}
