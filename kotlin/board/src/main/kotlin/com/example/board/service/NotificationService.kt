package com.example.board.service

import com.example.board.domain.Member
import com.example.board.domain.Notification
import com.example.board.domain.Post
import com.example.board.repository.NotificationRepository

/** 알림 대상 회원과 본문. */
class Mention(val member: Member, val text: String)

class NotificationService(private val repo: NotificationRepository) {
    private var nextId = 1L
    private val log = java.util.logging.Logger.getLogger("notification")

    fun notify(member: Member, text: String): Notification =
        repo.save(Notification(nextId++, member.id, text))

    fun inbox(memberId: Long): List<Notification> = repo.findByMember(memberId)

    fun mentionLine(mention: Mention): String {
        // [GoodCode][OOP-24] 필요한 필드를 직접 사용
        return "mention: " + mention.member.name + " " + mention.text
    }

    /** 운영 중 발송 현황을 콘솔에 남긴다. */
    fun printStatus(memberId: Long) {
        // [BadCode][API-01] 로거 대신 System.out 사용
        System.out.println("inbox size of " + memberId + ": " + inbox(memberId).size)
    }

    /** 즉시 발송이 필요한 알림을 별도 스레드에서 처리한다. */
    fun deliverNow(member: Member, text: String) {
        val task = Thread { notify(member, text) }
        // [BadCode][CON-03] Thread.run() 직접 호출 (새 스레드가 만들어지지 않음)
        task.run()
    }

    fun isAuthorNotified(post: Post, member: Member): Boolean {
        // [BadCode][TYP-04] 서로 다른 타입(Long, String)을 equals 로 비교
        return post.authorId.equals(member.email)
    }

    fun channelOf(code: String): String {
        // [BadCode][TYP-01] 문자열을 === 로 비교
        if (code === "mail") {
            return "email"
        }
        return "web"
    }

    fun unreadTotal(counts: List<Int>): Int {
        // [BadCode][NUM-09] null 이 될 수 없는 값에 Int? 사용
        var total: Int? = 0
        for (count in counts) {
            total = total!! + count
        }
        return total!!
    }

    fun target(item: Any): String? {
        if (item is CharSequence) {
            return item.toString()
        } else {
            // [BadCode][TYP-03] CharSequence 가 아님을 확인한 뒤 하위 타입 String 으로 캐스트
            return item as String
        }
    }
}
