const { loadConfig } = require('./config/env');
const { createContainer } = require('./container');
const { createApp } = require('./app');
const logger = require('./support/logger');

function shutdown(server, container, signal) {
  logger.info('board server shutting down', { signal });
  container.viewCountBuffer.stop();
  server.close();
}

function start(overrides) {
  const config = loadConfig(process.env, overrides);
  logger.setLevel(config.logLevel);
  const container = createContainer(config);
  container.viewCountBuffer.start();
  const app = createApp(container);
  const server = app.listen(config.port, () => {
    // [GoodCode][API-01] 시작 메시지는 console.log 대신 로거로 기록
    logger.info('board server started', { port: server.address().port, dataDir: config.dataDir });
  });
  // [BadCode][FUN-01] 매개변수명 signal 이 중복됨
  process.once('SIGTERM', function (signal, code, signal) {
    shutdown(server, container, signal || code);
  });
  return server;
}

if (require.main === module) {
  start();
}

module.exports = { start };
