// 게시글 목록 화면 스크립트 (AngularJS 1.x, 브라우저에서 angular.min.js 와 함께 로드)
export function registerPostListApp(): void {
  angular.module('postApp', []);

  // [BadCode][FRM-01] 주입 배열 순서($scope, $http)와 함수 매개변수 순서($http, $scope)가 다름
  angular.module('postApp').controller('PostListCtrl', ['$scope', '$http', function ($http: NgHttp, $scope: NgScope) {
    $http.get('/api/posts').then(function (res) {
      $scope.items = res.data;
    });
  }]);

  // [BadCode][FRM-02] $scope 의존성이 두 번 선언됨
  angular.module('postApp').controller('PostEditCtrl', ['$scope', '$http', '$scope', function ($scope: NgScope, $http: NgHttp, scope2: NgScope) {
    $scope.saved = false;
    $scope.save = function (item: unknown) {
      $http.post('/api/posts', item);
    };
  }]);

  // [BadCode][FRM-04] 컨트롤러에 provider($httpProvider)를 주입
  angular.module('postApp').controller('PostLimitCtrl', ['$scope', '$httpProvider', function ($scope: NgScope, $httpProvider: NgHttp) {
    $scope.timeout = $httpProvider.defaults.timeout;
  }]);

  // [BadCode][FRM-05] 명시적 주입 없이 매개변수 이름에 의존 (코드 압축 시 동작하지 않음)
  angular.module('postApp').controller('PostDetailCtrl', function ($scope: NgScope, $http: NgHttp) {
    $scope.load = function (id: number) {
      $http.get('/api/posts/' + id).then(function (res) {
        $scope.detail = res.data;
      });
    };
  });

  angular.module('postApp2', []);

  // [BadCode][FRM-06] $inject 와 배열 표기로 의존성을 중복 지정
  function PostHistoryCtrl($scope: NgScope, $http: NgHttp): void {
    $http.get('/api/posts/history').then(function (res) {
      $scope.history = res.data;
    });
  }
  PostHistoryCtrl.$inject = ['$scope', '$http'];

  angular.module('postApp2').controller('PostHistoryCtrl', ['$scope', '$http', PostHistoryCtrl]);
}
