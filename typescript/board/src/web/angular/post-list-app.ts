// 게시글 목록 화면 스크립트 (AngularJS 1.x, 브라우저에서 angular.min.js 와 함께 로드)
export function registerPostListApp(): void {
  angular.module('postApp', []);

  // [GoodCode][FRM-01] 주입 순서와 매개변수 순서를 일치시킴
  angular.module('postApp').controller('PostListCtrl', ['$scope', '$http', function ($scope: NgScope, $http: NgHttp) {
    $http.get('/api/posts').then(function (res) {
      $scope.items = res.data;
    });
  }]);

  // [GoodCode][FRM-02] 중복된 의존성 선언을 제거
  angular.module('postApp').controller('PostEditCtrl', ['$scope', '$http', function ($scope: NgScope, $http: NgHttp) {
    $scope.saved = false;
    $scope.save = function (item: unknown) {
      $http.post('/api/posts', item);
    };
  }]);
