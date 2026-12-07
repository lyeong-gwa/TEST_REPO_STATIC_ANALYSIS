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

// [GoodCode][FRM-04] provider 는 config 에서 주입하고 컨트롤러는 서비스만 주입
angular.module('postApp').config(['$httpProvider', function ($httpProvider) {
  $httpProvider.defaults.timeout = 5000;
}]);

angular.module('postApp').controller('PostLimitCtrl', ['$scope', '$http', function ($scope, $http) {
  $scope.timeout = $http.defaults.timeout;
}]);

// [GoodCode][FRM-05] 명시적 주입 배열 사용
angular.module('postApp').controller('PostDetailCtrl', ['$scope', '$http', function ($scope, $http) {
  $scope.load = function (id) {
    $http.get('/api/posts/' + id).then(function (res) {
      $scope.detail = res.data;
    });
  };
}]);

(function () {
  angular.module('postApp2', []);

  // [GoodCode][FRM-06] $inject 한 곳에서만 의존성 지정
  function PostHistoryCtrl($scope, $http) {
    $http.get('/api/posts/history').then(function (res) {
      $scope.history = res.data;
    });
  }
  PostHistoryCtrl.$inject = ['$scope', '$http'];

  angular.module('postApp2').controller('PostHistoryCtrl', PostHistoryCtrl);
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
  showNotice('게시글 목록 알림');
};
