// 관리자 리포트용 CSV 생성 (RFC 4180 따옴표 규칙)

// [GoodCode][OOP-14] 내장 String 을 덮어쓰지 않도록 함수명을 toCellText 로 변경
function toCellText(value) {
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
  return columns.map(column => quote(toCellText(row[column.key]))).join(',');
}

function toCsv(columns, rows) {
  const header = columns.map(column => quote(column.header)).join(',');
  const body = rows.map(row => formatRow(columns, row));
  return `${[header].concat(body).join('\n')}\n`;
}

module.exports = { toCsv };
