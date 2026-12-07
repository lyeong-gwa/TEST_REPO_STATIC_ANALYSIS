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

// [GoodCode][FRM-04] provider 는 config 에서 주입하고 컨트롤러는 서비스만 주입
angular.module('memberApp').config(['$httpProvider', function ($httpProvider) {
  $httpProvider.defaults.timeout = 5000;
}]);

angular.module('memberApp').controller('MemberLimitCtrl', ['$scope', '$http', function ($scope, $http) {
  $scope.timeout = $http.defaults.timeout;
}]);

// [GoodCode][FRM-05] 명시적 주입 배열 사용
angular.module('memberApp').controller('MemberDetailCtrl', ['$scope', '$http', function ($scope, $http) {
  $scope.load = function (id) {
    $http.get('/api/admin/members/' + id).then(function (res) {
      $scope.detail = res.data;
    });
  };
}]);

(function () {
  angular.module('memberApp2', []);

  // [GoodCode][FRM-06] $inject 한 곳에서만 의존성 지정
  function MemberHistoryCtrl($scope, $http) {
    $http.get('/api/admin/members/history').then(function (res) {
      $scope.history = res.data;
    });
  }
  MemberHistoryCtrl.$inject = ['$scope', '$http'];

  angular.module('memberApp2').controller('MemberHistoryCtrl', MemberHistoryCtrl);
})();

function closeNotice() {
  document.getElementById('notice').style.display = 'none';
}

function showNotice(message) {
  document.getElementById('notice').textContent = message;
  // [GoodCode][API-18] 함수를 직접 전달
  setTimeout(closeNotice, 3000);
}

document.getElementById('noticeClose').onclick = closeNotice;
document.getElementById('noticeOpen').onclick = function () {
  showNotice('회원 관리 알림');
};
