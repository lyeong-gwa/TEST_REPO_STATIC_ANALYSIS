const crypto = require('node:crypto');

const KEY_LENGTH = 32;
const SALT_BYTES = 16;

function hashPassword(plain) {
  const salt = crypto.randomBytes(SALT_BYTES).toString('hex');
  const hash = crypto.scryptSync(String(plain), salt, KEY_LENGTH).toString('hex');
  return `${salt}:${hash}`;
}

function verifyPassword(plain, stored) {
  const pieces = String(stored || '').split(':');
  if (pieces.length !== 2) {
    return false;
  }
  const expected = Buffer.from(pieces[1], 'hex');
  const actual = crypto.scryptSync(String(plain), pieces[0], KEY_LENGTH);
  return expected.length === actual.length && crypto.timingSafeEqual(expected, actual);
}

module.exports = { hashPassword, verifyPassword };
