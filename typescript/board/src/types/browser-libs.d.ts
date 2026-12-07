// 브라우저에서 <script> 로 불러오는 AngularJS 1.x / Vue 2 전역 선언
interface NgScope {
  [name: string]: unknown;
}

interface NgHttp {
  defaults: { timeout?: number };
  get(url: string): { then(handler: (res: { data: unknown }) => void): void };
  post(url: string, body: unknown): void;
}

interface NgModule {
  controller(name: string, constructor: unknown): NgModule;
}

interface NgStatic {
  module(name: string, requires?: string[]): NgModule;
}

declare const angular: NgStatic;

interface VueData {
  title: string;
  author: string;
  hits: number;
}

interface VueOptions {
  el: string;
  data: VueData;
  methods: { [name: string]: (this: VueData) => unknown };
}

declare class Vue {
  constructor(options: VueOptions);
}

// 서버가 화면에 내려주는 현재 페이지 정보
declare const boardPage: { memberName: string; postId: number; fileName: string };
