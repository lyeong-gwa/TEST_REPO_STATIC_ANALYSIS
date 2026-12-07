// 첨부파일 패널 화면 스크립트 (AngularJS 1.x, 브라우저에서 angular.min.js 와 함께 로드)
export function registerAttachmentPanelApp(): void {
  angular.module('fileApp', []);

  // [GoodCode][FRM-01] 주입 순서와 매개변수 순서를 일치시킴
  angular.module('fileApp').controller('FileListCtrl', ['$scope', '$http', function ($scope: NgScope, $http: NgHttp) {
    $http.get('/api/files').then(function (res) {
      $scope.items = res.data;
    });
  }]);

  // [GoodCode][FRM-02] 중복된 의존성 선언을 제거
  angular.module('fileApp').controller('FileEditCtrl', ['$scope', '$http', function ($scope: NgScope, $http: NgHttp) {
    $scope.saved = false;
    $scope.save = function (item: unknown) {
      $http.post('/api/files', item);
    };
  }]);

  // [GoodCode][FRM-04] 서비스($http)를 주입하고 같은 설정값을 읽음
  angular.module('fileApp').controller('FileLimitCtrl', ['$scope', '$http', function ($scope: NgScope, $http: NgHttp) {
    $scope.timeout = $http.defaults.timeout;
  }]);

  // [GoodCode][FRM-05] 배열 표기로 의존성을 명시
  angular.module('fileApp').controller('FileDetailCtrl', ['$scope', '$http', function ($scope: NgScope, $http: NgHttp) {
    $scope.load = function (id: number) {
      $http.get('/api/files/' + id).then(function (res) {
        $scope.detail = res.data;
      });
    };
  }]);

  angular.module('fileApp2', []);

  function FileHistoryCtrl($scope: NgScope, $http: NgHttp): void {
    $http.get('/api/files/history').then(function (res) {
      $scope.history = res.data;
    });
  }
  FileHistoryCtrl.$inject = ['$scope', '$http'];

  // [GoodCode][FRM-06] $inject 한 곳에서만 의존성을 지정
  angular.module('fileApp2').controller('FileHistoryCtrl', FileHistoryCtrl);
}
