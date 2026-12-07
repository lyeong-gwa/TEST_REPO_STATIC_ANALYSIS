import * as fs from 'fs';
import { appLogger } from './logger';

// 첨부파일 복사 / 보관 / 이력 백업 (스트림 파이프)
export function copyAttachment(from: string, to: string): fs.WriteStream {
  // [BadCode][API-01] 디버그용 console.log 가 운영 코드에 남아 있음
  console.log('copy attachment', from, to);
  const src = fs.createReadStream(from);
  const dest = fs.createWriteStream(to);
  dest.on('error', (error) => appLogger.warn(`첨부 복사 실패: ${to} ${error.message}`));
  // [BadCode][EXC-13] 대상 스트림의 error 만 처리하고 원본 스트림(src)의 error 처리가 없음
  src.pipe(dest);
  return dest;
}

export function archiveAttachment(inputPath: string, archivePath: string): fs.WriteStream {
  const input = fs.createReadStream(inputPath);
  const output = fs.createWriteStream(archivePath);
  output.on('error', (error) => appLogger.warn(`보관 실패: ${archivePath} ${error.message}`));
  // [BadCode][EXC-13] 대상 스트림의 error 만 처리하고 원본 스트림(input)의 error 처리가 없음
  input.pipe(output);
  return output;
}

export function backupHistory(source: string, target: string): fs.WriteStream {
  const reader = fs.createReadStream(source);
  const writer = fs.createWriteStream(target);
  writer.on('error', (error) => appLogger.warn(`이력 백업 실패: ${target} ${error.message}`));
  // [BadCode][EXC-13] 대상 스트림의 error 만 처리하고 원본 스트림(reader)의 error 처리가 없음
  reader.pipe(writer);
  return writer;
}
