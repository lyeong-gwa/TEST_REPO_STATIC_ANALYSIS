package com.example.board.service

import com.example.board.domain.Member
import com.example.board.domain.MemberRole
import com.example.board.domain.Post
import com.example.board.repository.MemberRepository
import com.example.board.support.TextUtils

class MemberService(private val repo: MemberRepository) {
    private var nextId = 1L

    fun register(name: String, email: String): Member {
        require(!TextUtils.isEmptyText(name)) { "name required" }
        // [GoodCode][STR-06] 길이로 검사하는 isEmpty() 사용
        require(!email.isEmpty()) { "email required" }
        return repo.save(Member(nextId++, name, email))
    }

    fun find(id: Long): Member? = repo.findById(id)

    fun promote(id: Long): Member? {
        val member = repo.findById(id) ?: return null
        return repo.save(member.copy(role = MemberRole.MANAGER))
    }

    /** 회원 표시 키. */
    fun displayKey(name: String): String {
        // [GoodCode][STR-01] 새 객체를 만들지 않고 원본 문자열 사용
        val copy = name
        return "member:" + copy
    }

    /** 목록 화면의 페이지 번호 파라미터. */
    fun parsePage(raw: String): Int {
        // [GoodCode][EXC-04] NumberFormatException 을 잡아 기본값으로 대체
        return try {
            Integer.parseInt(raw.trim())
        } catch (e: NumberFormatException) {
            1
        }
    }

    fun ownerLabel(post: Post): String {
        val owner = repo.findById(post.authorId) ?: return "unknown"
        return TextUtils.displayName(owner.name)
    }

    /** 운영 도구에서 쓰는 소유자 판정. */
    fun isOwner(post: Post, member: Member): Boolean {
        // [GoodCode][TYP-04] 같은 타입(회원 id)끼리 비교
        return post.authorId == member.id
    }

    fun getUserName(id: Long): String = repo.findById(id)?.name ?: "unknown"

    // [GoodCode][OOP-08] 이름을 구분되게 변경
    fun nameByEmail(email: String): String = repo.findByEmail(email)?.name ?: "unknown"

    /** 관리자 화면의 테스트 데이터 초기화. */
    fun purge() {
        // [GoodCode][TST-03] 운영용 메서드 호출
        repo.removeAll()
    }

    fun isLongName(name: String): Boolean {
        // [GoodCode][TYP-02] 불필요한 타입 검사 제거
        return name.length > 10
    }
}
