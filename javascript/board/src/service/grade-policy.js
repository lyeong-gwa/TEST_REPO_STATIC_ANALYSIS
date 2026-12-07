// 회원 등급별 혜택 정책 (적립률, 등급 이름, 가입 보너스, 첨부 한도)
const BONUS = Object.freeze({ signup: 500, attendance: 10, review: 50 });
const GRADE_NAMES = Object.freeze({ VIP: '최우수', GOLD: '우수', SILVER: '준우수', BASIC: '일반' });
const DAILY_UPLOADS = Object.freeze({ VIP: 50, GOLD: 20, BASIC: 10 });

function pointRate(grade) {
  if (grade === 'VIP') {
    return 0.05;
  } else if (grade === 'GOLD') {
    return 0.03;
    // [GoodCode][CTL-15] 서로 겹치지 않는 등급 조건 사용
  } else if (grade === 'SILVER') {
    return 0.02;
  }
  return 0.01;
}

function gradeLabel(grade) {
  switch (grade) {
    case 'VIP':
      return GRADE_NAMES.VIP;
    case 'GOLD':
      return GRADE_NAMES.GOLD;
    // [GoodCode][CTL-15] 서로 다른 case 값 사용
    case 'SILVER':
      return GRADE_NAMES.SILVER;
    default:
      return GRADE_NAMES.BASIC;
  }
}

function bonusTotal() {
  // [GoodCode][STY-11][VAR-05] 다른 변수명 사용
  var amounts = [BONUS.signup, BONUS.attendance, BONUS.review];
  var total = 0;
  for (var i = 0; i < amounts.length; i++) {
    total += amounts[i];
  }
  return total;
}

function uploadsLeft(grade, usedToday) {
  const limit = DAILY_UPLOADS[grade] || DAILY_UPLOADS.BASIC;
  const remaining = limit - usedToday;
  // [GoodCode][TYP-10] 같은 타입(숫자)끼리 비교
  if (remaining === 0) {
    return 0;
  }
  return Math.max(remaining, 0);
}

function renewalNotice(name) {
  var note = '';
  // [GoodCode][TYP-11] 빈 문자열로 초기화한 값을 연결
  return '등급 갱신 안내: ' + name + ' ' + note;
}

function buildMemberCard(member) {
  const card = {};
  card.id = member.id;
  card.name = member.nickname;
  card.grade = member.grade;
  card.rate = pointRate(member.grade);
  card.label = gradeLabel(member.grade);
  card.joinedAt = member.joinedAt;
  card.posts = member.postCount;
  card.comments = member.commentCount;
  card.active = member.active;
  card.likes = member.likeCount;
  // [GoodCode][STY-17] 모든 문장 끝에 세미콜론 명시
  card.bonus = bonusTotal();
  return card;
}

module.exports = { pointRate, gradeLabel, bonusTotal, uploadsLeft, renewalNotice, buildMemberCard };
