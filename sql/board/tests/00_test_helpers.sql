-- 테스트 보조 함수: 기대 건수와 다르면 예외를 던져 psql(ON_ERROR_STOP) 을 멈춘다.

CREATE OR REPLACE FUNCTION assert_row_count(p_label TEXT, p_actual BIGINT, p_expected BIGINT)
RETURNS VOID
LANGUAGE plpgsql
AS $$
BEGIN
    IF p_actual IS DISTINCT FROM p_expected THEN
        RAISE EXCEPTION 'FAIL: % (expected %, actual %)', p_label, p_expected, p_actual;
    END IF;
    RAISE NOTICE 'PASS: %', p_label;
END;
$$;
