// 게시글 상세 화면 (브라우저에서 Vue 로 렌더링하는 스크립트, el 옵션으로 #post 에 마운트)
export function mountPostView(): Vue {
  const app = new Vue({
    el: '#post',
    data: { title: '공지사항', author: '관리자', hits: 0 },
    methods: {
      // [BadCode][FRM-14] 화살표 함수라 this 가 Vue 인스턴스가 아님
      showTitle: () => {
        return this.title;
      },
      // [BadCode][FRM-14] 화살표 함수라 this 가 Vue 인스턴스가 아님
      showAuthor: () => {
        return this.author;
      },
      // [BadCode][FRM-14] 화살표 함수라 this 가 Vue 인스턴스가 아님
      countHit: () => {
        this.hits += 1;
      },
    },
  });
  return app;
}
