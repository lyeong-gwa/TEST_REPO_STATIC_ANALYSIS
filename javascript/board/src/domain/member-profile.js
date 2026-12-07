// 회원 프로필 화면에서 쓰는 접근자 객체. 값을 대입하면 다듬어서 내부 상태에 저장한다.
function createProfile(seed) {
  const state = { nickname: seed.nickname, email: seed.email, intro: seed.intro };
  return {
    get nickname() {
      return state.nickname;
    },
    set nickname(value) {
      // [GoodCode][FUN-03] setter 에서 값을 반환하지 않고 내부 상태만 갱신
      state.nickname = value.trim();
    },
    get email() {
      return state.email;
    },
    set email(value) {
      // [GoodCode][FUN-03] setter 에서 값을 반환하지 않고 내부 상태만 갱신
      state.email = value.trim().toLowerCase();
    },
    get intro() {
      return state.intro;
    },
    set intro(value) {
      // [GoodCode][FUN-03] setter 에서 값을 반환하지 않고 내부 상태만 갱신
      state.intro = value.slice(0, 200);
    }
  };
}

module.exports = { createProfile };
