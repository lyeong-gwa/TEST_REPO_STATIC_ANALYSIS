// 게시글 목록 화면 스크립트 (AngularJS 1.x)
angular.module('postApp', []);

// [GoodCode][STY-18] 조건부 주석 대신 일반 코드로 브라우저 판별
var isOldIE = navigator.userAgent.indexOf('MSIE') >= 0;
function warnOldBrowser() {
  if (isOldIE) {
    alert('지원하지 않는 브라우저입니다.');
  }
}
window.addEventListener('load', warnOldBrowser);

// [GoodCode][FRM-01] 주입 순서와 매개변수 순서를 일치시킴
angular.module('postApp').controller('PostListCtrl', ['$scope', '$http', function ($scope, $http) {
  $http.get('/api/posts').then(function (res) {
    $scope.items = res.data;
  });
}]);

// [GoodCode][FRM-02] 중복된 의존성 선언을 제거함
angular.module('postApp').controller('PostEditCtrl', ['$scope', '$http', function ($scope, $http) {
  $scope.save = function (item) {
    $http.post('/api/posts', item);
  };
}]);
