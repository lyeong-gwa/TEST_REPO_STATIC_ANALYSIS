// 첨부파일 복사, 보관, 미러링 (스트림으로 파일을 옮긴다)
const fs = require('node:fs');
const logger = require('./logger');

function copyAttachment(from, to) {
  const src = fs.createReadStream(from);
  const dest = fs.createWriteStream(to);
  dest.on('error', error => logger.error('첨부 쓰기 실패', { to, message: error.message }));
  // [BadCode][EXC-13] 대상 스트림만 error 를 처리하고 원본 스트림(src)의 error 처리가 없음
  src.pipe(dest);
  return dest;
}

function archiveAttachment(path, archivePath) {
  const input = fs.createReadStream(path);
  const output = fs.createWriteStream(archivePath);
  output.on('error', error => logger.error('보관 쓰기 실패', { archivePath, message: error.message }));
  // [BadCode][EXC-13] 대상 스트림만 error 를 처리하고 원본 스트림(input)의 error 처리가 없음
  input.pipe(output);
  return output;
}

function mirrorAttachment(source, target) {
  const reader = fs.createReadStream(source);
  const writer = fs.createWriteStream(target);
  writer.on('error', error => logger.error('미러 쓰기 실패', { target, message: error.message }));
  // [BadCode][EXC-13] 대상 스트림만 error 를 처리하고 원본 스트림(reader)의 error 처리가 없음
  reader.pipe(writer);
  return writer;
}

module.exports = { copyAttachment, archiveAttachment, mirrorAttachment };
