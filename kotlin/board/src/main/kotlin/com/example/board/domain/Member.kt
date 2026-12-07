package com.example.board.domain

enum class MemberRole { USER, MANAGER, ADMIN }

data class Member(
    val id: Long,
    val name: String,
    val email: String,
    val role: MemberRole = MemberRole.USER,
)
