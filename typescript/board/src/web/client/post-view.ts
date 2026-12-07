// 게시글 상세 화면 (브라우저에서 Vue 로 렌더링하는 스크립트, el 옵션으로 #post 에 마운트)
export function mountPostView(): Vue {
  const app = new Vue({
    el: '#post',
    data: { title: '공지사항', author: '관리자', hits: 0 },
    methods: {
      // [GoodCode][FRM-14] 일반 함수로 정의하여 this 가 인스턴스에 바인딩
      showTitle: function (this: VueData) {
        return this.title;
      },
      // [GoodCode][FRM-14] 일반 함수로 정의하여 this 가 인스턴스에 바인딩
      showAuthor: function (this: VueData) {
        return this.author;
      },
      // [GoodCode][FRM-14] 일반 함수로 정의하여 this 가 인스턴스에 바인딩
      countHit: function (this: VueData) {
        this.hits += 1;
      },
    },
  });
  return app;
}
