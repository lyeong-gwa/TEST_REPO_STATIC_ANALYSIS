// 개발/데모용 초기 데이터 (Java 버전 data.sql 과 같은 내용)
const { Category } = require('../domain/entities');
const { Member, MemberRole } = require('../domain/member');
const { Post } = require('../domain/post');
const { PostStatus } = require('../domain/post-status');
const { hashPassword } = require('../support/password-hasher');

const CATEGORIES = [
  { code: 'notice', name: '공지사항', sortOrder: 1, writable: false },
  { code: 'free', name: '자유게시판', sortOrder: 2, writable: true },
  { code: 'qna', name: '질문과 답변', sortOrder: 3, writable: true }
];

const MEMBERS = [
  { loginId: 'admin', nickname: '관리자', email: 'admin@example.com', password: 'admin1234!', role: MemberRole.ADMIN },
  { loginId: 'manager', nickname: '운영자', email: 'manager@example.com', password: 'manager1234', role: MemberRole.MANAGER },
  { loginId: 'user01', nickname: '홍길동', email: 'user01@example.com', password: 'password01', role: MemberRole.USER }
];

const SAMPLE_POSTS = [
  { category: 'notice', author: 'admin', title: '게시판 이용 안내', content: '서로 존중하는 게시판을 만들어 주세요.', notice: true, tags: ['안내'] },
  { category: 'free', author: 'user01', title: '첫 글입니다', content: '안녕하세요. 잘 부탁드립니다.', tags: ['인사'] },
  { category: 'qna', author: 'user01', title: 'Node.js 버전 질문', content: 'Express 4 는 Node 22 에서도 잘 동작하나요?', tags: ['node', 'express'] }
];

function seedData(repos) {
  const categories = new Map();
  for (const item of CATEGORIES) {
    const category = repos.categoryRepository.insert(new Category(item));
    categories.set(category.code, category);
  }
  const members = new Map();
  for (const item of MEMBERS) {
    const member = repos.memberRepository.insert(new Member({
      loginId: item.loginId,
      nickname: item.nickname,
      email: item.email,
      passwordHash: hashPassword(item.password),
      role: item.role
    }));
    members.set(member.loginId, member);
  }
  // [GoodCode][CTL-13] for 종료 조건에 != 대신 < 사용
  for (let i = 0; i < SAMPLE_POSTS.length; i++) {
    const item = SAMPLE_POSTS[i];
    repos.postRepository.insert(new Post({
      categoryId: categories.get(item.category).id,
      authorId: members.get(item.author).id,
      title: item.title,
      content: item.content,
      status: PostStatus.PUBLISHED,
      notice: Boolean(item.notice),
      tags: item.tags
    }));
  }
  return { categories: categories.size, members: members.size, posts: SAMPLE_POSTS.length };
}

module.exports = { seedData };
