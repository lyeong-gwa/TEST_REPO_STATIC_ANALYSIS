// 관리자 리포트용 CSV 생성 (RFC 4180 따옴표 규칙)

// [BadCode][OOP-14] 내장 객체 String 을 같은 이름의 함수로 덮어씀
function String(value) {
  if (value === null || typeof value === 'undefined') {
    return '';
  }
  if (value instanceof Date) {
    return value.toISOString();
  }
  return `${value}`;
}

function quote(cell) {
  if (/[",\n]/.test(cell)) {
    return `"${cell.replace(/"/g, '""')}"`;
  }
  return cell;
}

function formatRow(columns, row) {
  return columns.map(column => quote(String(row[column.key]))).join(',');
}

function toCsv(columns, rows) {
  const header = columns.map(column => quote(column.header)).join(',');
  const body = rows.map(row => formatRow(columns, row));
  return `${[header].concat(body).join('\n')}\n`;
}

module.exports = { toCsv };
