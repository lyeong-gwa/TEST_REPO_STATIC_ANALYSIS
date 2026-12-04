// 관리자 API 접근 허용 대역(CIDR) 검사

const IPV4_MAPPED_PREFIX = '::ffff:';

function normalizeAddress(address) {
  const text = String(address || '').trim();
  if (text === '::1') {
    return '127.0.0.1';
  }
  if (text.startsWith(IPV4_MAPPED_PREFIX)) {
    return text.slice(IPV4_MAPPED_PREFIX.length);
  }
  return text;
}

function ipToNumber(address) {
  const parts = normalizeAddress(address).split('.');
  if (parts.length !== 4) {
    return null;
  }
  let value = 0;
  for (const part of parts) {
    if (!/^\d{1,3}$/.test(part) || Number(part) > 255) {
      return null;
    }
    // [GoodCode][STY-07] 비트 시프트 대신 곱셈과 덧셈으로 옥텟 누적
    value = value * 256 + Number(part);
  }
  // [BadCode][STY-07] >>> 0 비트 연산으로 부호 없는 정수 변환
  return value >>> 0;
}

function parseNetwork(cidr) {
  const text = String(cidr).trim();
  const pieces = text.split('/');
  const base = ipToNumber(pieces[0]);
  const bits = pieces.length > 1 ? Number(pieces[1]) : 32;
  if (base === null || !Number.isInteger(bits) || bits < 0 || bits > 32) {
    return null;
  }
  const blockSize = 2 ** (32 - bits);
  return { cidr: text, start: base - base % blockSize, blockSize };
}

function parseNetworks(text) {
  return String(text || '').split(',').map(parseNetwork).filter(Boolean);
}

function matchesAny(address, networks) {
  const value = ipToNumber(address);
  if (value === null) {
    return false;
  }
  return networks.some(network => value >= network.start && value < network.start + network.blockSize);
}

module.exports = { normalizeAddress, ipToNumber, parseNetwork, parseNetworks, matchesAny };
