// 회원 프로필 화면에서 쓰는 접근자 객체. 값을 대입하면 다듬어서 내부 상태에 저장한다.
function createProfile(seed) {
  const state = { nickname: seed.nickname, email: seed.email, intro: seed.intro };
  return {
    get nickname() {
      return state.nickname;
    },
    set nickname(value) {
      state.nickname = value.trim();
      // [BadCode][FUN-03] setter 에서 값을 반환 (호출자에게 전달되지 않음)
      return state.nickname;
    },
    get email() {
      return state.email;
    },
    set email(value) {
      state.email = value.trim().toLowerCase();
      // [BadCode][FUN-03] setter 에서 값을 반환 (호출자에게 전달되지 않음)
      return state.email;
    },
    get intro() {
      return state.intro;
    },
    set intro(value) {
      state.intro = value.slice(0, 200);
      // [BadCode][FUN-03] setter 에서 값을 반환 (호출자에게 전달되지 않음)
      return state.intro;
    }
  };
}

module.exports = { createProfile };
