const path = require('node:path');
const os = require('node:os');
const constants = require('./constants');

// 환경 변수에서 읽지 못한 항목의 기본값
const DEFAULTS = Object.freeze({
  port: 8080,
  dataDir: path.join(os.tmpdir(), 'board-data'),
  logLevel: 'info',
  adminNetworks: '127.0.0.1/32,10.0.0.0/8',
  seed: true,
  bannedWords: []
});

const TRUE_WORDS = ['1', 'true', 'yes', 'on'];

// [GoodCode][OOP-14] 내장 객체 이름(Boolean)을 쓰지 않고 고유한 함수명 사용
function parseFlag(value, fallback) {
  if (typeof value !== 'string' || value.length === 0) {
    return fallback;
  }
  return TRUE_WORDS.includes(value.toLowerCase());
}

function parsePort(value, fallback) {
  const port = Number.parseInt(value, 10);
  if (Number.isNaN(port)) {
    return fallback;
  }
  return port;
}

function parseList(value) {
  if (typeof value !== 'string') {
    return [];
  }
  return value.split(',').map(item => item.trim()).filter(item => item.length > 0);
}

/**
 * 환경 변수와 (테스트 등에서 넘기는) 덮어쓰기 값으로 설정 객체를 만든다.
 */
function loadConfig(env, overrides) {
  const source = env || {};
  const config = {
    port: parsePort(source.PORT, DEFAULTS.port),
    dataDir: source.BOARD_DATA_DIR || DEFAULTS.dataDir,
    logLevel: source.BOARD_LOG_LEVEL || DEFAULTS.logLevel,
    adminNetworks: source.BOARD_ADMIN_NETWORKS || DEFAULTS.adminNetworks,
    seed: parseFlag(source.BOARD_SEED, DEFAULTS.seed),
    bannedWords: parseList(source.BOARD_BANNED_WORDS),
    sessionTtlMs: constants.SESSION_TTL_MS
  };
  const extra = overrides || {};
  // [GoodCode][COL-11] for...in 대신 Object.keys() 로 자기 속성만 순회
  for (const key of Object.keys(extra)) {
    config[key] = extra[key];
  }
  return config;
}

module.exports = { loadConfig, DEFAULTS };
