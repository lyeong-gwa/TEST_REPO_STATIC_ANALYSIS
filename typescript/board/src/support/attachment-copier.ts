import * as fs from 'fs';
import { appLogger } from './logger';

// 첨부파일 복사 / 보관 / 이력 백업 (스트림 파이프)
export function copyAttachment(from: string, to: string): fs.WriteStream {
  // [GoodCode][API-01] 애플리케이션 로거 사용
  appLogger.info(`copy attachment ${from} ${to}`);
  const src = fs.createReadStream(from);
  const dest = fs.createWriteStream(to);
  dest.on('error', (error) => appLogger.warn(`첨부 복사 실패: ${to} ${error.message}`));
  // [GoodCode][EXC-13] 원본 스트림 error 도 처리
  src.on('error', (error) => appLogger.warn(`첨부 읽기 실패: ${from} ${error.message}`));
  src.pipe(dest);
  return dest;
}

export function archiveAttachment(inputPath: string, archivePath: string): fs.WriteStream {
  const input = fs.createReadStream(inputPath);
  const output = fs.createWriteStream(archivePath);
  output.on('error', (error) => appLogger.warn(`보관 실패: ${archivePath} ${error.message}`));
  // [GoodCode][EXC-13] 원본 스트림 error 도 처리
  input.on('error', (error) => appLogger.warn(`보관 원본 읽기 실패: ${inputPath} ${error.message}`));
  input.pipe(output);
  return output;
}

export function backupHistory(source: string, target: string): fs.WriteStream {
  const reader = fs.createReadStream(source);
  const writer = fs.createWriteStream(target);
  writer.on('error', (error) => appLogger.warn(`이력 백업 실패: ${target} ${error.message}`));
  // [GoodCode][EXC-13] 원본 스트림 error 도 처리
  reader.on('error', (error) => appLogger.warn(`이력 원본 읽기 실패: ${source} ${error.message}`));
  reader.pipe(writer);
  return writer;
}
