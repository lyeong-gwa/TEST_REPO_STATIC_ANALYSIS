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

  // [GoodCode][FRM-04] 서비스($http)를 주입하고 같은 설정값을 읽음
  angular.module('postApp').controller('PostLimitCtrl', ['$scope', '$http', function ($scope: NgScope, $http: NgHttp) {
    $scope.timeout = $http.defaults.timeout;
  }]);

  // [GoodCode][FRM-05] 배열 표기로 의존성을 명시
  angular.module('postApp').controller('PostDetailCtrl', ['$scope', '$http', function ($scope: NgScope, $http: NgHttp) {
    $scope.load = function (id: number) {
      $http.get('/api/posts/' + id).then(function (res) {
        $scope.detail = res.data;
      });
    };
  }]);

  angular.module('postApp2', []);

  function PostHistoryCtrl($scope: NgScope, $http: NgHttp): void {
    $http.get('/api/posts/history').then(function (res) {
      $scope.history = res.data;
    });
  }
  PostHistoryCtrl.$inject = ['$scope', '$http'];

  // [GoodCode][FRM-06] $inject 한 곳에서만 의존성을 지정
  angular.module('postApp2').controller('PostHistoryCtrl', PostHistoryCtrl);
}
