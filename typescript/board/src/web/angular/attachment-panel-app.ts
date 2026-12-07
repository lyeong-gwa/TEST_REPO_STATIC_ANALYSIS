// 첨부파일 패널 화면 스크립트 (AngularJS 1.x, 브라우저에서 angular.min.js 와 함께 로드)
export function registerAttachmentPanelApp(): void {
  angular.module('fileApp', []);

  // [BadCode][FRM-01] 주입 배열 순서($scope, $http)와 함수 매개변수 순서($http, $scope)가 다름
  angular.module('fileApp').controller('FileListCtrl', ['$scope', '$http', function ($http: NgHttp, $scope: NgScope) {
    $http.get('/api/files').then(function (res) {
      $scope.items = res.data;
    });
  }]);

  // [BadCode][FRM-02] $scope 의존성이 두 번 선언됨
  angular.module('fileApp').controller('FileEditCtrl', ['$scope', '$http', '$scope', function ($scope: NgScope, $http: NgHttp, scope2: NgScope) {
    $scope.saved = false;
    $scope.save = function (item: unknown) {
      $http.post('/api/files', item);
    };
  }]);

  // [BadCode][FRM-04] 컨트롤러에 provider($httpProvider)를 주입
  angular.module('fileApp').controller('FileLimitCtrl', ['$scope', '$httpProvider', function ($scope: NgScope, $httpProvider: NgHttp) {
    $scope.timeout = $httpProvider.defaults.timeout;
  }]);

  // [BadCode][FRM-05] 명시적 주입 없이 매개변수 이름에 의존 (코드 압축 시 동작하지 않음)
  angular.module('fileApp').controller('FileDetailCtrl', function ($scope: NgScope, $http: NgHttp) {
    $scope.load = function (id: number) {
      $http.get('/api/files/' + id).then(function (res) {
        $scope.detail = res.data;
      });
    };
  });

  angular.module('fileApp2', []);

  // [BadCode][FRM-06] $inject 와 배열 표기로 의존성을 중복 지정
  function FileHistoryCtrl($scope: NgScope, $http: NgHttp): void {
    $http.get('/api/files/history').then(function (res) {
      $scope.history = res.data;
    });
  }
  FileHistoryCtrl.$inject = ['$scope', '$http'];

  angular.module('fileApp2').controller('FileHistoryCtrl', ['$scope', '$http', FileHistoryCtrl]);
}
