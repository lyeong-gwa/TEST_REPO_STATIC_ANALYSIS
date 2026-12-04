const test = require('node:test');
const assert = require('node:assert/strict');
const { ipToNumber, parseNetwork, parseNetworks, matchesAny } = require('../src/support/ip-matcher');

test('ipToNumber converts dotted quads and rejects garbage', () => {
  assert.equal(ipToNumber('0.0.0.1'), 1);
  assert.equal(ipToNumber('10.0.0.1'), 167772161);
  assert.equal(ipToNumber('192.168.0.1'), 3232235521);
  assert.equal(ipToNumber('256.1.1.1'), null);
  assert.equal(ipToNumber('localhost'), null);
});

test('parseNetwork aligns the start of the block', () => {
  const network = parseNetwork('192.168.10.77/24');
  assert.equal(network.start, ipToNumber('192.168.10.0'));
  assert.equal(network.blockSize, 256);
  assert.equal(parseNetwork('10.0.0.0/33'), null);
});

test('matchesAny accepts addresses inside any configured network', () => {
  const networks = parseNetworks('127.0.0.1/32, 192.168.0.0/16, bogus');
  assert.equal(networks.length, 2);
  assert.equal(matchesAny('192.168.200.3', networks), true);
  assert.equal(matchesAny('::ffff:127.0.0.1', networks), true);
  assert.equal(matchesAny('::1', networks), true);
  assert.equal(matchesAny('10.1.2.3', networks), false);
  assert.equal(matchesAny('not-an-ip', networks), false);
});
