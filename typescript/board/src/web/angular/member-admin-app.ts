// 회원 관리 화면 스크립트 (AngularJS 1.x, 브라우저에서 angular.min.js 와 함께 로드)
export function registerMemberAdminApp(): void {
  angular.module('memberApp', []);

  // [BadCode][FRM-01] $http 매개변수에 대응하는 주입 항목이 없음
  angular.module('memberApp').controller('MemberListCtrl', ['$scope', function ($scope: NgScope, $http: NgHttp) {
    $http.get('/api/members').then(function (res) {
      $scope.items = res.data;
    });
  }]);

  // [BadCode][FRM-02] $scope 의존성이 두 번 선언됨
  angular.module('memberApp').controller('MemberEditCtrl', ['$scope', '$http', '$scope', function ($scope: NgScope, $http: NgHttp, scope2: NgScope) {
    $scope.saved = false;
    $scope.save = function (item: unknown) {
      $http.post('/api/members', item);
    };
  }]);

  // [BadCode][FRM-04] 컨트롤러에 provider($httpProvider)를 주입
  angular.module('memberApp').controller('MemberLimitCtrl', ['$scope', '$httpProvider', function ($scope: NgScope, $httpProvider: NgHttp) {
    $scope.timeout = $httpProvider.defaults.timeout;
  }]);

  // [BadCode][FRM-05] 명시적 주입 없이 매개변수 이름에 의존 (코드 압축 시 동작하지 않음)
  angular.module('memberApp').controller('MemberDetailCtrl', function ($scope: NgScope, $http: NgHttp) {
    $scope.load = function (id: number) {
      $http.get('/api/members/' + id).then(function (res) {
        $scope.detail = res.data;
      });
    };
  });

  angular.module('memberApp2', []);

  // [BadCode][FRM-06] $inject 와 배열 표기로 의존성을 중복 지정
  function MemberHistoryCtrl($scope: NgScope, $http: NgHttp): void {
    $http.get('/api/members/history').then(function (res) {
      $scope.history = res.data;
    });
  }
  MemberHistoryCtrl.$inject = ['$scope', '$http'];

  angular.module('memberApp2').controller('MemberHistoryCtrl', ['$scope', '$http', MemberHistoryCtrl]);
}
