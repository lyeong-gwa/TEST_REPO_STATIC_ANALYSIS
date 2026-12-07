// 게시글 목록 화면 스크립트 (AngularJS 1.x)
angular.module('postApp', []);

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

// [BadCode][FRM-01] 주입 배열 순서($scope, $http)와 함수 매개변수 순서($http, $scope)가 다름
angular.module('postApp').controller('PostListCtrl', ['$scope', '$http', function ($http, $scope) {
  $http.get('/api/posts').then(function (res) {
    $scope.items = res.data;
  });
}]);

// [BadCode][FRM-02] $scope 의존성이 두 번 선언됨
angular.module('postApp').controller('PostEditCtrl', ['$scope', '$http', '$scope', function ($scope, $http, scope2) {
  scope2.saved = false;
  $scope.save = function (item) {
    $http.post('/api/posts', item);
  };
}]);

// [BadCode][FRM-04] 컨트롤러에 provider($httpProvider)를 주입
angular.module('postApp').controller('PostLimitCtrl', ['$scope', '$httpProvider', function ($scope, $httpProvider) {
  $scope.timeout = $httpProvider.defaults.timeout;
}]);

// [BadCode][FRM-05] 명시적 주입 없이 매개변수 이름에 의존 (코드 압축 시 동작하지 않음)
angular.module('postApp').controller('PostDetailCtrl', function ($scope, $http) {
  $scope.load = function (id) {
    $http.get('/api/posts/' + id).then(function (res) {
      $scope.detail = res.data;
    });
  };
});

(function () {
  angular.module('postApp2', []);

  // [BadCode][FRM-06] $inject 와 배열 표기로 의존성을 중복 지정
  function PostHistoryCtrl($scope, $http) {
    $http.get('/api/posts/history').then(function (res) {
      $scope.history = res.data;
    });
  }
  PostHistoryCtrl.$inject = ['$scope', '$http'];

  angular.module('postApp2').controller('PostHistoryCtrl', ['$scope', '$http', PostHistoryCtrl]);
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
  showNotice('게시글 목록 알림');
};
