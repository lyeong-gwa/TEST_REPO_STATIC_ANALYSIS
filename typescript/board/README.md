# board (TypeScript)

게시판 서비스의 TypeScript 구현 (회원, 게시글, 댓글, 첨부, 알림, 감사, 통계, 운영 배치).

- 빌드: `npm install && npm run build` (tsc, strict)
- 테스트: `npm test` (node:test, 빌드 산출물 `dist/tests`)
- 운영 배치: `npm start` (`src/cli.ts` -> `src/ops/nightly.ts`)
