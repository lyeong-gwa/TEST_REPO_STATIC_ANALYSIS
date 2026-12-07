// 회원 등급별 혜택 정책 (적립률, 등급 이름, 가입 보너스, 첨부 한도)
const BONUS = Object.freeze({ signup: 500, attendance: 10, review: 50 });
const GRADE_NAMES = Object.freeze({ VIP: '최우수', GOLD: '우수', SILVER: '준우수', BASIC: '일반' });
const DAILY_UPLOADS = Object.freeze({ VIP: 50, GOLD: 20, BASIC: 10 });

function pointRate(grade) {
  if (grade === 'VIP') {
    return 0.05;
  } else if (grade === 'GOLD') {
    return 0.03;
    // [BadCode][CTL-15] 앞에서 이미 검사한 등급(GOLD)을 다시 검사
  } else if (grade === 'GOLD') {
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
    // [BadCode][CTL-15] 앞에서 이미 사용한 case 값(GOLD)을 다시 사용
    case 'GOLD':
      return GRADE_NAMES.SILVER;
    default:
      return GRADE_NAMES.BASIC;
  }
}

function bonusTotal() {
  // [BadCode][STY-11][VAR-05] 지역 변수명으로 arguments 사용 (함수 인자 객체를 가림)
  var arguments = [BONUS.signup, BONUS.attendance, BONUS.review];
  var total = 0;
  for (var i = 0; i < arguments.length; i++) {
    total += arguments[i];
  }
  return total;
}

function uploadsLeft(grade, usedToday) {
  const limit = DAILY_UPLOADS[grade] || DAILY_UPLOADS.BASIC;
  const remaining = limit - usedToday;
  // [BadCode][TYP-10] 숫자(remaining)를 문자열 '0' 과 엄격 비교
  if (remaining === '0') {
    return 0;
  }
  return Math.max(remaining, 0);
}

function renewalNotice(name) {
  var note = null;
  // [BadCode][TYP-11] null 값이 문자열 "null" 로 변환되어 붙음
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
  // [BadCode][STY-17] 문장 끝 세미콜론 없이 자동 세미콜론 삽입에 의존
  card.bonus = bonusTotal()
  return card;
}

module.exports = { pointRate, gradeLabel, bonusTotal, uploadsLeft, renewalNotice, buildMemberCard };
