// 애플리케이션 로거: 기본 출력은 표준 오류, 테스트에서는 sink 를 바꿔 끼운다
export interface Logger {
  info(message: string): void;
  warn(message: string): void;
}

export function createLogger(sink: (line: string) => void): Logger {
  return {
    info: (message) => sink(`[INFO] ${message}`),
    warn: (message) => sink(`[WARN] ${message}`),
  };
}

export const appLogger: Logger = createLogger((line) => {
  process.stderr.write(line + '\n');
});
