// 회원 관리 화면 스크립트 (AngularJS 1.x)
angular.module('memberApp', []);

// [GoodCode][STY-18] 조건부 주석 대신 일반 코드로 브라우저 판별
var isOldIE = navigator.userAgent.indexOf('MSIE') >= 0;
function warnOldBrowser() {
  if (isOldIE) {
    alert('지원하지 않는 브라우저입니다.');
  }
}
window.addEventListener('load', warnOldBrowser);

// [GoodCode][FRM-01] 사용하는 의존성을 모두 선언함
angular.module('memberApp').controller('MemberListCtrl', ['$scope', '$http', function ($scope, $http) {
  $http.get('/api/admin/members').then(function (res) {
    $scope.items = res.data;
  });
}]);

// [GoodCode][FRM-02] 중복된 의존성 선언을 제거함
angular.module('memberApp').controller('MemberEditCtrl', ['$http', '$scope', function ($http, $scope) {
  $scope.save = function (item) {
    $http.post('/api/admin/members', item);
  };
}]);
