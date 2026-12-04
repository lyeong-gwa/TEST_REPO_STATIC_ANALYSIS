package com.example.board.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.board.domain.Category;
import com.example.board.domain.Member;
import com.example.board.domain.MemberRole;
import com.example.board.domain.NotificationType;
import com.example.board.domain.Post;
import com.example.board.domain.PostStatus;
import com.example.board.repository.PostRepository;

@ExtendWith(MockitoExtension.class)
class PostServiceTest {

    private static final Clock FIXED = Clock.fixed(Instant.parse("2026-12-04T03:00:00Z"), ZoneId.of("Asia/Seoul"));

    @Mock
    private PostRepository postRepository;
    @Mock
    private MemberService memberService;
    @Mock
    private CategoryService categoryService;
    @Mock
    private ViewCountBuffer viewCountBuffer;
    @Mock
    private NotificationService notificationService;
    @Mock
    private AuditService auditService;

    private PostService postService;
    private Member writer;
    private Category freeBoard;

    @BeforeEach
    void setUp() {
        postService = new PostService(postRepository, memberService, categoryService, new ContentPolicy(),
                viewCountBuffer, notificationService, auditService, FIXED);
        writer = new Member("user1", "김철수", "chulsoo@example.com");
        writer.setId(2L);
        freeBoard = new Category(2L, "FREE", "자유게시판", 2);
    }

    private Post publishedPost(Long id, Long authorId) {
        Post post = new Post();
        post.setId(id);
        post.setAuthorId(authorId);
        post.setTitle("제목");
        post.setContent("본문");
        post.setStatus(PostStatus.PUBLISHED);
        return post;
    }

    // [BadCode][TST-01] @Nested 가 빠진 JUnit 5 내부 테스트 클래스 (테스트가 실행되지 않음)
    class Create {

        @Test
        void savesCleanedPost() {
            when(memberService.getMember(2L)).thenReturn(writer);
            when(categoryService.getCategory(2L)).thenReturn(freeBoard);
            when(categoryService.canWrite(freeBoard, writer)).thenReturn(true);
            when(postRepository.insert(any(Post.class))).thenAnswer(inv -> {
                Post p = inv.getArgument(0);
                p.setId(10L);
                return p;
            });

            Post saved = postService.create(2L, 2L, "  안녕하세요 ", "<b>본문</b>", "java, spring");

            assertThat(saved.getId()).isEqualTo(10L);
            assertThat(saved.getTitle()).isEqualTo("안녕하세요");
            assertThat(saved.getContent()).isEqualTo("본문");
            assertThat(saved.getTags()).containsExactly("java", "spring");
            assertThat(saved.isNotice()).isFalse();
        }

        @Test
        void rejectsWithoutPermission() {
            when(memberService.getMember(2L)).thenReturn(writer);
            when(categoryService.getCategory(2L)).thenReturn(freeBoard);
            when(categoryService.canWrite(freeBoard, writer)).thenReturn(false);

            assertThatThrownBy(() -> postService.create(2L, 2L, "제목", "본문", null))
                    .isInstanceOf(ForbiddenException.class);
            verify(postRepository, never()).insert(any(Post.class));
        }

        @Test
        void rejectsBannedWord() {
            when(memberService.getMember(2L)).thenReturn(writer);
            when(categoryService.getCategory(2L)).thenReturn(freeBoard);
            when(categoryService.canWrite(freeBoard, writer)).thenReturn(true);

            assertThatThrownBy(() -> postService.create(2L, 2L, "카지노 홍보", "본문", null))
                    .isInstanceOf(InvalidInputException.class);
        }
    }

    @Nested
    class Hide {

        @Test
        void notifiesAuthor() {
            Member manager = new Member("mgr", "매니저", "mgr@example.com");
            manager.setId(9L);
            manager.setRole(MemberRole.MANAGER);
            when(memberService.getMember(9L)).thenReturn(manager);
            when(postRepository.findById(5L)).thenReturn(Optional.of(publishedPost(5L, 2L)));

            postService.hide(9L, 5L, "광고");

            verify(notificationService).publish(eq(2L), eq(9L), eq(NotificationType.POST_HIDDEN), anyString());
            verify(postRepository).update(any(Post.class));
        }

        @Test
        void hiddenPostIsNotVisible() {
            Post hidden = publishedPost(6L, 2L);
            hidden.setStatus(PostStatus.HIDDEN);
            when(postRepository.findById(6L)).thenReturn(Optional.of(hidden));

            assertThatThrownBy(() -> postService.getPost(6L, "viewer")).isInstanceOf(NotFoundException.class);
        }
    }

    @Test
    void likeOwnPostIsRejected() {
        when(postRepository.findById(5L)).thenReturn(Optional.of(publishedPost(5L, 2L)));

        assertThatThrownBy(() -> postService.like(2L, 5L)).isInstanceOf(InvalidInputException.class);
    }

    @Test
    void likeIsCountedOnce() {
        when(postRepository.findById(5L)).thenReturn(Optional.of(publishedPost(5L, 2L)));
        when(postRepository.addLike(5L, 3L)).thenReturn(true);
        when(postRepository.countLikes(5L)).thenReturn(4);

        assertThat(postService.like(3L, 5L)).isEqualTo(4);
        verify(postRepository).updateLikeCount(5L, 4);
    }

    @Test
    void getPostUsesCacheAndRecordsView() {
        when(postRepository.findById(5L)).thenReturn(Optional.of(publishedPost(5L, 2L)));

        postService.getPost(5L, "a");
        postService.getPost(5L, "b");

        verify(postRepository).findById(5L);
        verify(viewCountBuffer).record(5L, "a");
        verify(viewCountBuffer).record(5L, "b");
    }
}
