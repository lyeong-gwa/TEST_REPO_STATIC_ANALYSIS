// 첨부 파일 화면 스크립트 (AngularJS 1.x)
angular.module('attachApp', []);

// [GoodCode][STY-18] 조건부 주석 대신 일반 코드로 브라우저 판별
var isOldIE = navigator.userAgent.indexOf('MSIE') >= 0;
function warnOldBrowser() {
  if (isOldIE) {
    alert('지원하지 않는 브라우저입니다.');
  }
}
window.addEventListener('load', warnOldBrowser);

// [GoodCode][FRM-01] 주입 순서와 매개변수 순서를 일치시킴
angular.module('attachApp').controller('AttachListCtrl', ['$http', '$scope', function ($http, $scope) {
  $http.get('/api/attachments').then(function (res) {
    $scope.items = res.data;
  });
}]);

// [GoodCode][FRM-02] 중복된 의존성 선언을 제거함
angular.module('attachApp').controller('AttachEditCtrl', ['$scope', '$http', function ($scope, $http) {
  $scope.save = function (item) {
    $http.post('/api/attachments', item);
  };
}]);
