// JSON 한 줄 로그. 운영 환경에서 수집기가 stdout/stderr 를 읽는다.
const LEVELS = Object.freeze({ debug: 10, info: 20, warn: 30, error: 40, silent: 100 });

let currentLevel = LEVELS.info;

function setLevel(name) {
  if (Object.hasOwn(LEVELS, name)) {
    currentLevel = LEVELS[name];
  }
}

function write(level, message, context) {
  if (LEVELS[level] < currentLevel) {
    return;
  }
  const line = { time: new Date().toISOString(), level, message };
  if (context) {
    line.context = context;
  }
  const stream = LEVELS[level] >= LEVELS.warn ? process.stderr : process.stdout;
  stream.write(`${JSON.stringify(line)}\n`);
}

function debug(message, context) {
  write('debug', message, context);
}

function info(message, context) {
  write('info', message, context);
}

function warn(message, context) {
  write('warn', message, context);
}

function error(message, context) {
  write('error', message, context);
}

module.exports = { setLevel, debug, info, warn, error };
