#!/usr/bin/env bash
# 게시판 DB 스크립트를 순서대로 실행하고 행 수 테스트를 돌린다.
# 사용법: ./run_all.sh [데이터베이스명]   (접속 정보는 PGHOST/PGPORT/PGUSER 환경 변수)
# maintenance/ 아래의 일회성 스크립트는 이력 보관용이라 실행하지 않는다.
set -euo pipefail
cd "$(dirname "$0")"
db="${1:-${PGDATABASE:-board}}"
psql_run() {
    psql -X -q -v ON_ERROR_STOP=1 -d "$db" -o /dev/null -f "$1"
}

for f in sql/*.sql; do
    echo "== $f"
    psql_run "$f"
done

passed=0
for f in tests/*.sql; do
    echo "== $f"
    if ! out=$(psql_run "$f" 2>&1); then
        echo "$out"
        echo "TESTS FAILED in $f"
        exit 1
    fi
    n=$(grep -c 'PASS: ' <<<"$out" || true)
    passed=$((passed + n))
    grep 'PASS: ' <<<"$out" | sed 's/.*PASS: /  ok  /' || true
done
echo "$passed passed"
