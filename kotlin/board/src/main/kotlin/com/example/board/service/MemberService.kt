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
        // [BadCode][STR-06] 빈 문자열 검사에 equals("") 사용
        require(!email.equals("")) { "email required" }
        return repo.save(Member(nextId++, name, email))
    }

    fun find(id: Long): Member? = repo.findById(id)

    fun promote(id: Long): Member? {
        val member = repo.findById(id) ?: return null
        return repo.save(member.copy(role = MemberRole.MANAGER))
    }

    /** 회원 표시 키. */
    fun displayKey(name: String): String {
        // [BadCode][STR-01] 문자열을 복사하는 불필요한 String 생성자
        val copy = java.lang.String(name)
        return "member:" + copy
    }

    /** 목록 화면의 페이지 번호 파라미터. */
    fun parsePage(raw: String): Int {
        // [BadCode][EXC-04] NumberFormatException 을 잡지 않는 parseInt
        return Integer.parseInt(raw.trim())
    }

    fun ownerLabel(post: Post): String {
        val owner = repo.findById(post.authorId) ?: return "unknown"
        return TextUtils.displayName(owner.name)
    }

    /** 운영 도구에서 쓰는 소유자 판정. */
    fun isOwner(post: Post, member: Member): Boolean {
        // [BadCode][TYP-04] 서로 다른 타입(Long, String)을 equals 로 비교
        return post.authorId.equals(member.name)
    }

    // [BadCode][OOP-08] 대소문자만 다른 메서드 이름 (getUserName / getUsername)
    fun getUserName(id: Long): String = repo.findById(id)?.name ?: "unknown"

    fun getUsername(email: String): String = repo.findByEmail(email)?.name ?: "unknown"

    /** 관리자 화면의 테스트 데이터 초기화. */
    fun purge() {
        // [BadCode][TST-03] @VisibleForTesting 메서드를 운영 코드에서 호출
        repo.reset()
    }

    fun isLongName(name: String): Boolean {
        // [BadCode][TYP-02] String 변수에 CharSequence 타입 검사 (항상 참)
        return name is CharSequence && name.length > 10
    }
}
