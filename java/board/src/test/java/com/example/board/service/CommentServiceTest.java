package com.example.board.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.board.domain.Comment;
import com.example.board.domain.Member;
import com.example.board.domain.NotificationType;
import com.example.board.domain.Post;
import com.example.board.domain.PostStatus;
import com.example.board.repository.CommentRepository;

@ExtendWith(MockitoExtension.class)
class CommentServiceTest {

    @Mock
    private CommentRepository commentRepository;
    @Mock
    private PostService postService;
    @Mock
    private MemberService memberService;
    @Mock
    private NotificationService notificationService;

    private CommentService commentService;
    private Member writer;
    private Post post;

    @BeforeEach
    void setUp() {
        commentService = new CommentService(commentRepository, postService, memberService, new ContentPolicy(),
                notificationService, Clock.systemDefaultZone());
        writer = new Member("user2", "이영희", "younghee@example.com");
        writer.setId(3L);
        post = new Post();
        post.setId(7L);
        post.setAuthorId(2L);
        post.setStatus(PostStatus.PUBLISHED);
    }

    private static Comment comment(Long id, Long parentId, Long authorId) {
        Comment c = new Comment();
        c.setId(id);
        c.setPostId(7L);
        c.setParentId(parentId);
        c.setAuthorId(authorId);
        c.setContent("내용");
        return c;
    }

    @Test
    void commentNotifiesPostAuthor() {
        when(memberService.getMember(3L)).thenReturn(writer);
        when(postService.loadVisible(7L)).thenReturn(post);
        when(commentRepository.insert(any(Comment.class))).thenAnswer(inv -> inv.getArgument(0));

        Comment saved = commentService.addComment(3L, 7L, null, "  좋은 글 감사합니다  ");

        assertThat(saved.getContent()).isEqualTo("좋은 글 감사합니다");
        verify(notificationService).publish(eq(2L), eq(3L), eq(NotificationType.COMMENT_ON_POST), anyString());
    }

    @Test
    void replyNotifiesParentAuthor() {
        when(memberService.getMember(3L)).thenReturn(writer);
        when(postService.loadVisible(7L)).thenReturn(post);
        when(commentRepository.findById(1L)).thenReturn(Optional.of(comment(1L, null, 5L)));
        when(commentRepository.insert(any(Comment.class))).thenAnswer(inv -> inv.getArgument(0));

        commentService.addComment(3L, 7L, 1L, "답글");

        verify(notificationService).publish(eq(5L), eq(3L), eq(NotificationType.REPLY_ON_COMMENT), anyString());
    }

    @Test
    void replyToReplyIsRejected() {
        when(memberService.getMember(3L)).thenReturn(writer);
        when(postService.loadVisible(7L)).thenReturn(post);
        when(commentRepository.findById(2L)).thenReturn(Optional.of(comment(2L, 1L, 5L)));

        assertThatThrownBy(() -> commentService.addComment(3L, 7L, 2L, "답글의 답글"))
                .isInstanceOf(InvalidInputException.class);
    }

    @Test
    void listsRepliesUnderTheirParent() {
        Comment deleted = comment(3L, null, 2L);
        deleted.setDeleted(true);
        when(commentRepository.findByPost(7L)).thenReturn(new ArrayList<>(List.of(
                comment(1L, null, 2L), comment(2L, null, 3L), deleted, comment(4L, 1L, 3L))));

        List<Comment> ordered = commentService.listComments(7L);

        assertThat(ordered).extracting(Comment::getId).containsExactly(1L, 4L, 2L, 3L);
        assertThat(ordered.get(3).getContent()).isEqualTo("삭제된 댓글입니다.");
    }
}
