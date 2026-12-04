"""게시판 도메인 모델."""
from dataclasses import dataclass, field
from enum import Enum


class MemberRole(str, Enum):
    """회원 권한 구분."""

    USER = "USER"
    ADMIN = "ADMIN"


class PostStatus(str, Enum):
    """게시글 상태 코드."""

    PUBLISHED = "P"
    HIDDEN = "H"
    DELETED = "D"


@dataclass
class Member:
    """회원 정보. 비밀번호는 해시로만 보관한다."""

    id: int
    login_id: str
    nickname: str
    email: str
    password_hash: str
    role: str = MemberRole.USER.value
    active: bool = True
    created_at: str = ""

    def is_admin(self):
        """관리자 권한이 있는지 돌려준다."""
        return self.role == MemberRole.ADMIN.value

    def to_public(self):
        """외부에 노출해도 되는 필드만 사전으로 만든다."""
        return {"id": self.id, "login_id": self.login_id, "nickname": self.nickname, "role": self.role}


@dataclass
class Category:
    """게시판 분류."""

    id: int
    code: str
    name: str
    sort_order: int
    writable: bool = True

    def to_dict(self):
        """응답용 사전을 만든다."""
        return {"id": self.id, "code": self.code, "name": self.name, "writable": self.writable}


@dataclass
class PostDraft:
    """새 게시글 등록에 필요한 값 묶음."""

    category_id: int
    author_id: int
    title: str
    content: str
    notice: bool = False
    tags: str = ""


@dataclass
class Post:
    """게시글."""

    id: int
    category_id: int
    author_id: int
    title: str
    content: str
    status: str = PostStatus.PUBLISHED.value
    view_count: int = 0
    like_count: int = 0
    notice: bool = False
    tags: str = ""
    created_at: str = ""
    updated_at: str = ""

    def tag_list(self):
        """쉼표로 저장된 태그를 목록으로 돌려준다."""
        return [t for t in self.tags.split(",") if t] if self.tags else []

    def is_visible(self):
        """일반 사용자에게 보이는 상태인지 돌려준다."""
        return self.status == PostStatus.PUBLISHED.value

    def to_dict(self):
        """응답용 사전을 만든다."""
        return {
            "id": self.id,
            "category_id": self.category_id,
            "author_id": self.author_id,
            "title": self.title,
            "content": self.content,
            "status": self.status,
            "view_count": self.view_count,
            "like_count": self.like_count,
            "notice": self.notice,
            "tags": self.tag_list(),
            "created_at": self.created_at,
            "updated_at": self.updated_at,
        }


@dataclass
class Comment:
    """댓글. parent_id 가 있으면 답글이다."""

    id: int
    post_id: int
    author_id: int
    parent_id: int
    content: str
    deleted: bool = False
    created_at: str = ""
    replies: list = field(default_factory=list)

    def to_dict(self):
        """삭제된 댓글은 내용을 가리고 응답용 사전을 만든다."""
        return {
            "id": self.id,
            "post_id": self.post_id,
            "author_id": self.author_id,
            "parent_id": self.parent_id,
            "content": "삭제된 댓글입니다." if self.deleted else self.content,
            "deleted": self.deleted,
            "created_at": self.created_at,
            "replies": [r.to_dict() for r in self.replies],
        }


@dataclass
class Attachment:
    """게시글 첨부파일 메타데이터."""

    id: int
    post_id: int
    original_name: str
    stored_name: str
    size_bytes: int
    content_type: str
    created_at: str = ""

    def to_dict(self):
        """응답용 사전을 만든다. 저장 이름은 노출하지 않는다."""
        return {
            "id": self.id,
            "post_id": self.post_id,
            "original_name": self.original_name,
            "size_bytes": self.size_bytes,
            "content_type": self.content_type,
        }


@dataclass
class AuditEvent:
    """감사 로그 한 건."""

    actor_id: int
    action: str
    target: str
    client_ip: str = ""
    occurred_at: str = ""
    id: int = 0

    def to_dict(self):
        """응답용 사전을 만든다."""
        return {
            "id": self.id,
            "actor_id": self.actor_id,
            "action": self.action,
            "target": self.target,
            "client_ip": self.client_ip,
            "occurred_at": self.occurred_at,
        }


@dataclass
class Notification:
    """회원에게 보낼 알림."""

    recipient_id: int
    kind: str
    message: str
    created_at: str = ""
