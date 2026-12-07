// 게시글 상세 화면 (브라우저에서 Vue 로 렌더링하는 스크립트, 서버에서는 불러오지 않는다)
const app = new Vue({
  el: '#post',
  data: { title: '공지사항', author: '관리자', hits: 0 },
  methods: {
    // [GoodCode][FRM-14] 일반 함수로 정의하여 this 가 인스턴스에 바인딩
    showTitle: function () {
      return this.title;
    },
    // [GoodCode][FRM-14] 일반 함수로 정의하여 this 가 인스턴스에 바인딩
    showAuthor: function () {
      return this.author;
    },
    // [GoodCode][FRM-14] 일반 함수로 정의하여 this 가 인스턴스에 바인딩
    countHit: function () {
      this.hits += 1;
    }
  }
});

app.$mount('#post');
