// 회원 관리 화면 스크립트 (AngularJS 1.x, 브라우저에서 angular.min.js 와 함께 로드)
export function registerMemberAdminApp(): void {
  angular.module('memberApp', []);

  // [GoodCode][FRM-01] 사용하는 의존성을 모두 주입 배열에 선언함
  angular.module('memberApp').controller('MemberListCtrl', ['$scope', '$http', function ($scope: NgScope, $http: NgHttp) {
    $http.get('/api/members').then(function (res) {
      $scope.items = res.data;
    });
  }]);

  // [GoodCode][FRM-02] 중복된 의존성 선언을 제거
  angular.module('memberApp').controller('MemberEditCtrl', ['$scope', '$http', function ($scope: NgScope, $http: NgHttp) {
    $scope.saved = false;
    $scope.save = function (item: unknown) {
      $http.post('/api/members', item);
    };
  }]);

  // [GoodCode][FRM-04] 서비스($http)를 주입하고 같은 설정값을 읽음
  angular.module('memberApp').controller('MemberLimitCtrl', ['$scope', '$http', function ($scope: NgScope, $http: NgHttp) {
    $scope.timeout = $http.defaults.timeout;
  }]);

  // [GoodCode][FRM-05] 배열 표기로 의존성을 명시
  angular.module('memberApp').controller('MemberDetailCtrl', ['$scope', '$http', function ($scope: NgScope, $http: NgHttp) {
    $scope.load = function (id: number) {
      $http.get('/api/members/' + id).then(function (res) {
        $scope.detail = res.data;
      });
    };
  }]);

  angular.module('memberApp2', []);

  function MemberHistoryCtrl($scope: NgScope, $http: NgHttp): void {
    $http.get('/api/members/history').then(function (res) {
      $scope.history = res.data;
    });
  }
  MemberHistoryCtrl.$inject = ['$scope', '$http'];

  // [GoodCode][FRM-06] $inject 한 곳에서만 의존성을 지정
  angular.module('memberApp2').controller('MemberHistoryCtrl', MemberHistoryCtrl);
}
