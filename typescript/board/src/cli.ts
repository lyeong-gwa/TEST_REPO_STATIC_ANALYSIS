import { createSeedStore } from './repository/store';
import { runNightly } from './ops/nightly';
import { appLogger } from './support/logger';

// 운영 CLI: 야간 배치를 실행하고 결과를 출력한다 (npm start)
export async function main(): Promise<number> {
  const store = createSeedStore();
  // [GoodCode][API-01] 애플리케이션 로거 사용
  appLogger.info(`board cli start ${store.posts.length}`);
  const report = await runNightly(store);
  for (const line of report.lines) {
    appLogger.info(line);
  }
  if (report.failed > 0) {
    process.exitCode = 1;
  }
  return report.lines.length;
}

if (require.main === module) {
  main().catch((error: unknown) => {
    appLogger.warn(`board cli failed: ${String(error)}`);
    process.exitCode = 1;
  });
}
