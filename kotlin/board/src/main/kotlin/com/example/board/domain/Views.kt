package com.example.board.domain

/** 목록 화면용 게시글 표시 정보. */
open class PostView(val id: Long, val title: String)

/** 목록 화면용 댓글 표시 정보. */
open class CommentView(val id: Long, val text: String)

/** 목록 화면용 회원 표시 정보. */
open class MemberView(val id: Long, val name: String)
