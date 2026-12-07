// 회원 프로필 접근자
export interface Profile {
  nickname: string;
  email: string;
  intro: string;
}

export function createProfile(nickname: string, email: string): Profile {
  const state = { nickname, email, intro: '' };
  return {
    get nickname(): string {
      return state.nickname;
    },
    set nickname(value: string) {
      state.nickname = value.trim();
      // [BadCode][FUN-03] setter 에서 값을 반환 (호출자에게 전달되지 않음)
      return state.nickname;
    },
    get email(): string {
      return state.email;
    },
    set email(value: string) {
      state.email = value.trim().toLowerCase();
      // [BadCode][FUN-03] setter 에서 값을 반환 (호출자에게 전달되지 않음)
      return state.email;
    },
    get intro(): string {
      return state.intro;
    },
    set intro(value: string) {
      state.intro = value.slice(0, 200);
      // [BadCode][FUN-03] setter 에서 값을 반환 (호출자에게 전달되지 않음)
      return state.intro;
    },
  };
}
