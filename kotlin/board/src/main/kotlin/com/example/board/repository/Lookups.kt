package com.example.board.repository

/** 이름으로 찾는 색인 - 회원 이름. */
open class NameLookup(protected val entries: Map<String, String>) {
    // [BadCode][OOP-09] 하위 클래스의 find(String) 과 혼동되는 find(Any) 오버로딩
    open fun find(key: Any): String? = entries[key.toString()]
}

class MemberNameLookup(entries: Map<String, String>) : NameLookup(entries) {
    fun find(key: String): String? = entries[key.trim()]
}

/** 제목으로 찾는 색인 - 게시글 제목. */
open class TitleLookup(protected val entries: Map<String, Long>) {
    // [BadCode][OOP-09] 하위 클래스의 find(String) 과 혼동되는 find(Any) 오버로딩
    open fun find(key: Any): Long? = entries[key.toString()]
}

class PostTitleLookup(entries: Map<String, Long>) : TitleLookup(entries) {
    fun find(key: String): Long? = entries[key.lowercase()]
}

/** 태그로 찾는 색인. */
open class TagLookup(protected val entries: Map<String, Int>) {
    // [BadCode][OOP-09] 하위 클래스의 find(String) 과 혼동되는 find(Any) 오버로딩
    open fun find(key: Any): Int? = entries[key.toString()]
}

class CategoryTagLookup(entries: Map<String, Int>) : TagLookup(entries) {
    fun find(key: String): Int? = entries[key.uppercase()]
}
