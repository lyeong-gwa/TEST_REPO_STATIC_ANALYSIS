// 첨부파일 복사, 보관, 미러링 (스트림으로 파일을 옮긴다)
const fs = require('node:fs');
const logger = require('./logger');

function copyAttachment(from, to) {
  const src = fs.createReadStream(from);
  const dest = fs.createWriteStream(to);
  dest.on('error', error => logger.error('첨부 쓰기 실패', { to, message: error.message }));
  // [GoodCode][EXC-13] 원본 스트림에도 error 핸들러 등록
  src.on('error', error => logger.error('첨부 읽기 실패', { from, message: error.message }));
  src.pipe(dest);
  return dest;
}

function archiveAttachment(path, archivePath) {
  const input = fs.createReadStream(path);
  const output = fs.createWriteStream(archivePath);
  output.on('error', error => logger.error('보관 쓰기 실패', { archivePath, message: error.message }));