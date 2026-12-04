// 메모리 기반 테이블. Java 버전의 H2 + JdbcTemplate 자리를 대신한다.

class MemoryTable {
  constructor(name) {
    this.name = name;
    this.rows = new Map();
    this.sequence = 0;
  }

  insert(entity) {
    this.sequence += 1;
    entity.id = this.sequence;
    this.rows.set(entity.id, entity);
    return entity;
  }

  save(entity) {
    this.rows.set(entity.id, entity);
    return entity;
  }

  findById(id) {
    return this.rows.get(Number(id)) || null;
  }

  findAll(predicate) {
    const all = Array.from(this.rows.values());
    if (typeof predicate !== 'function') {
      return all;
    }
    return all.filter(predicate);
  }

  remove(id) {
    return this.rows.delete(Number(id));
  }

  clear() {
    this.rows.clear();
    this.sequence = 0;
  }
}

/**
 * 테이블 하나를 감싸는 저장소 기본 클래스.
 */
class TableRepository {
  constructor(name) {
    this.table = new MemoryTable(name);
  }

  insert(entity) {
    return this.table.insert(entity);
  }

  save(entity) {
    return this.table.save(entity);
  }

  findById(id) {
    return this.table.findById(id);
  }

  findAll(predicate) {
    return this.table.findAll(predicate);
  }

  remove(id) {
    return this.table.remove(id);
  }

  count(predicate) {
    return this.table.findAll(predicate).length;
  }
}

module.exports = { MemoryTable, TableRepository };
