package com.example.board.web;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.board.config.BoardDefaults;
import com.example.board.service.CommentService;
import com.example.board.web.dto.CommentRequest;
import com.example.board.web.dto.CommentResponse;

import jakarta.validation.Valid;

/**
 * 댓글 API.
 */
@RestController
@RequestMapping("/api/posts/{postId}/comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @GetMapping
    public List<CommentResponse> list(@PathVariable Long postId) {
        return commentService.listComments(postId).stream()
                .map(CommentResponse::from)
                .collect(Collectors.toList());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse add(@PathVariable Long postId,
                               @RequestHeader(BoardDefaults.MEMBER_ID_HEADER) Long memberId,
                               @Valid @RequestBody CommentRequest body) {
        return CommentResponse.from(commentService.addComment(memberId, postId, body.parentId(), body.content()));
    }

    @DeleteMapping("/{commentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    // [BadCode][BLK-13] 경로 변수 postId 를 받기만 하고 쓰지 않음
    public void delete(@PathVariable Long postId, @PathVariable Long commentId,
                       @RequestHeader(BoardDefaults.MEMBER_ID_HEADER) Long memberId) {
        commentService.deleteComment(memberId, commentId);
    }
}
