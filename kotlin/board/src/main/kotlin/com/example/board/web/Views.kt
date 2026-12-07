package com.example.board.web

import com.example.board.domain.Comment
import com.example.board.domain.Member
import com.example.board.domain.Post

// [GoodCode][OOP-07] 상위 클래스와 구분되는 이름으로 변경
class PostDetailView(id: Long, title: String, val views: Int) : com.example.board.domain.PostView(id, title)

// [GoodCode][OOP-07] 상위 클래스와 구분되는 이름으로 변경
class CommentDetailView(id: Long, text: String, val author: Long) : com.example.board.domain.CommentView(id, text)

// [GoodCode][OOP-07] 상위 클래스와 구분되는 이름으로 변경
class MemberDetailView(id: Long, name: String, val email: String) : com.example.board.domain.MemberView(id, name)

object Views {
    fun of(post: Post): PostDetailView = PostDetailView(post.id, post.title, post.views)

    fun of(comment: Comment): CommentDetailView = CommentDetailView(comment.id, comment.text, comment.authorId)

    fun of(member: Member): MemberDetailView = MemberDetailView(member.id, member.name, member.email)
}
