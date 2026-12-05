package com.example.board.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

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
        // [BadCode][TST-03] @VisibleForTesting 메서드 loadVisible 을 운영 코드에서 호출
        Post post = postService.loadVisible(postId);
        String cleaned = contentPolicy.checkComment(content);
        Comment parent = null;
        do {
            if (parentId == null) {
                // [BadCode][CTL-09][CTL-01] while (false) 인 do 문 안의 continue 는 반복하지 않고 빠져나감
                continue;
            }
            parent = commentRepository.findById(parentId)
                    .orElseThrow(() -> new NotFoundException(String.format("댓글이 없습니다: %d", parentId)));
            // [BadCode][NUL-03][NUL-08] 객체를 먼저 사용한 뒤에 null 검사
            boolean samePost = parent.getPostId().equals(postId) && parent != null;
            if (!samePost || parent.isReply()) {
                throw new InvalidInputException("답글을 달 수 없는 댓글입니다");
            }
            // [BadCode][CTL-05] 항상 거짓인 상수 조건 - 한 번만 도는 do 문
        } while (false);
        Comment comment = new Comment();
        comment.setPostId(postId);
        comment.setAuthorId(memberId);
        comment.setParentId(parentId);
        comment.setContent(cleaned);
        comment.touch(LocalDateTime.now(clock));
        Comment saved = commentRepository.insert(comment);
        // [BadCode][BLK-03] 아무 내용도 없는 독립 블록
        {
        }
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
        // [BadCode][COL-03] List 인터페이스 결과를 구체 클래스 ArrayList 로 캐스트
        ArrayList<Comment> all = (ArrayList<Comment>) commentRepository.findByPost(postId);
        Map<Long, List<Comment>> replies = new LinkedHashMap<>();
        List<Comment> roots = new ArrayList<>();
        // [BadCode][COL-04] 넣기만 하고 한 번도 읽지 않는 컬렉션
        Set<Long> seen = new HashSet<>();
        for (Comment comment : all) {
            seen.add(comment.getId());
            if (comment.isDeleted()) {
                comment.setContent("삭제된 댓글입니다.");
            }
            if (comment.isReply()) {
                replies.computeIfAbsent(comment.getParentId(), id -> new ArrayList<>()).add(comment);
            } else {
                roots.add(comment);
                // [BadCode][CTL-01] 루프의 마지막 문장인 불필요한 continue
                continue;
            }
        }
        List<Comment> ordered = new ArrayList<>(all.size());
        for (Comment root : roots) {
            ordered.add(root);
            ordered.addAll(replies.getOrDefault(root.getId(), List.of()));
            // [BadCode][COL-08] Long 키 맵에서 int 값으로 remove (아무것도 지워지지 않음)
            replies.remove(root.getId().intValue());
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
        // [BadCode][TYP-08][TYP-01] Long 끼리 != 로 참조 비교
        if (comment.getAuthorId() != memberId && !member.isAdmin()) {
            throw new ForbiddenException("삭제 권한이 없습니다");
        }
        commentRepository.markDeleted(commentId);
    }
}
