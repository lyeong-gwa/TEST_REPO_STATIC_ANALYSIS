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
