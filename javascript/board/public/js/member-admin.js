// 회원 관리 화면 스크립트 (AngularJS 1.x)
angular.module('memberApp', []);

// [BadCode][STY-18] 조건부 주석 사용 (IE 전용 기능)
/*@cc_on
var isOldIE = true;
@*/
function warnOldBrowser() {
  if (isOldIE) {
    alert('지원하지 않는 브라우저입니다.');
  }
}
window.addEventListener('load', warnOldBrowser);

// [BadCode][FRM-01] $http 매개변수에 대응하는 주입 항목이 없음
angular.module('memberApp').controller('MemberListCtrl', ['$scope', function ($scope, $http) {
  $http.get('/api/admin/members').then(function (res) {
    $scope.items = res.data;
  });
}]);

// [BadCode][FRM-02] $http 의존성이 두 번 선언됨
angular.module('memberApp').controller('MemberEditCtrl', ['$http', '$scope', '$http', function ($http, $scope, http2) {
  http2.defaults.cache = false;
  $scope.save = function (item) {
    $http.post('/api/admin/members', item);
  };
}]);

// [BadCode][FRM-04] 컨트롤러에 provider($httpProvider)를 주입
angular.module('memberApp').controller('MemberLimitCtrl', ['$scope', '$httpProvider', function ($scope, $httpProvider) {
  $scope.timeout = $httpProvider.defaults.timeout;
}]);

// [BadCode][FRM-05] 명시적 주입 없이 매개변수 이름에 의존 (코드 압축 시 동작하지 않음)
angular.module('memberApp').controller('MemberDetailCtrl', function ($scope, $http) {
  $scope.load = function (id) {
    $http.get('/api/admin/members/' + id).then(function (res) {
      $scope.detail = res.data;
    });
  };
});

(function () {
  angular.module('memberApp2', []);

  // [BadCode][FRM-06] $inject 와 배열 표기로 의존성을 중복 지정
  function MemberHistoryCtrl($scope, $http) {
    $http.get('/api/admin/members/history').then(function (res) {
      $scope.history = res.data;
    });
  }
  MemberHistoryCtrl.$inject = ['$scope', '$http'];

  angular.module('memberApp2').controller('MemberHistoryCtrl', ['$scope', '$http', MemberHistoryCtrl]);
})();

function closeNotice() {
  document.getElementById('notice').style.display = 'none';
}

function showNotice(message) {
  document.getElementById('notice').textContent = message;
  // [BadCode][API-18] 문자열을 코드로 실행하는 setTimeout
  setTimeout('closeNotice()', 3000);
}

document.getElementById('noticeClose').onclick = closeNotice;
document.getElementById('noticeOpen').onclick = function () {
  showNotice('회원 관리 알림');
};
