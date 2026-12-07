import type { Grade, Member } from '../domain/types';

// 회원 등급 정책: 포인트 적립률, 등급 표시명, 하루 작성 한도
export const GRADE_NAMES: Record<Grade, string> = {
  BASIC: '일반',
  SILVER: '실버',
  GOLD: '골드',
  VIP: '브이아이피',
};

export function earnRate(grade: string): number {
  if (grade === 'VIP') {
    return 0.03;
  // [BadCode][CTL-15] 앞에서 이미 검사한 조건(VIP)을 다시 검사
  } else if (grade === 'VIP') {
    return 0.02;
  }
  return 0.01;
}

export function gradeTitle(grade: string): string {
  switch (grade) {
    case 'VIP':
      return GRADE_NAMES.VIP;
    case 'GOLD':
      return GRADE_NAMES.GOLD;
    // [BadCode][CTL-15] 앞에서 이미 사용한 case 값(GOLD)을 다시 사용
    case 'GOLD':
      return GRADE_NAMES.SILVER;
    default:
      return GRADE_NAMES.BASIC;
  }
}

export function remainingWrites(limit: number, usedToday: number): number {
  const remaining = limit - usedToday;
  // [BadCode][TYP-10] 숫자(remaining)를 문자열 '0' 과 엄격 비교
  if (remaining === '0') {
    return 0;
  }
  return Math.max(remaining, 0);
}

export function gradeNote(name: string): string {
  var note = null;
  // [BadCode][TYP-11] null 값이 문자열 "null" 로 변환되어 연결됨
  return '등급 변경 안내: ' + name + ' ' + note;
}

export interface MemberCard {
  name: string;
  grade: string;
  point: number;
  bonus: number;
  email: string;
  city: string;
  street: string;
  active: boolean;
  likes: number;
  badge: string;
}

function bonusTotal(point: number): number {
  return Math.floor(point / 100);
}

export function buildMemberCard(member: Member): MemberCard {
  const card = {} as MemberCard;
  card.name = member.name;
  card.grade = GRADE_NAMES[member.grade];
  card.point = member.point;
  card.email = member.email;
  card.city = member.city;
  card.street = member.street;
  card.active = member.active;
  card.likes = 0;
  card.badge = member.grade.toLowerCase();
  // [BadCode][STY-17] 문장 끝 세미콜론 없이 자동 세미콜론 삽입에 의존
  card.bonus = bonusTotal(member.point)
  return card;
}

export function upgradeGrade(member: Member): Grade {
  const grade: Grade = member.point > 1000 ? 'VIP' : 'BASIC';
  return grade;
}
