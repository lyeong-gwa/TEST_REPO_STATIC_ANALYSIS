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

// [GoodCode][FRM-04] provider 는 config 에서 주입하고 컨트롤러는 서비스만 주입
angular.module('attachApp').config(['$httpProvider', function ($httpProvider) {
  $httpProvider.defaults.timeout = 5000;
}]);

angular.module('attachApp').controller('AttachLimitCtrl', ['$scope', '$http', function ($scope, $http) {
  $scope.timeout = $http.defaults.timeout;
}]);

// [GoodCode][FRM-05] 명시적 주입 배열 사용
angular.module('attachApp').controller('AttachDetailCtrl', ['$scope', '$http', function ($scope, $http) {
  $scope.load = function (id) {
    $http.get('/api/attachments/' + id).then(function (res) {
      $scope.detail = res.data;
    });
  };
}]);

(function () {
  angular.module('attachApp2', []);

  // [GoodCode][FRM-06] $inject 한 곳에서만 의존성 지정
  function AttachHistoryCtrl($scope, $http) {
    $http.get('/api/attachments/history').then(function (res) {
      $scope.history = res.data;
    });
  }
  AttachHistoryCtrl.$inject = ['$scope', '$http'];

  angular.module('attachApp2').controller('AttachHistoryCtrl', AttachHistoryCtrl);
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
  showNotice('첨부 파일 알림');
};
