package com.example.board.support;

/**
 * 목록 조회용 페이지 요청. 쿼리 문자열에서 받은 값을 검증해 만든다.
 *
 * @param page 1부터 시작하는 페이지 번호
 * @param size 페이지 크기
 */
public record PageQuery(int page, int size) {

    public PageQuery {
        if (page < 1) {
            throw new IllegalArgumentException("page 는 1 이상이어야 합니다");
        }
        if (size < 1) {
            throw new IllegalArgumentException("size 는 1 이상이어야 합니다");
        }
    }

    /**
     * 문자열 파라미터를 해석한다. 숫자가 아니면 기본값을 쓰고 size 는 최대값으로 자른다.
     *
     * @param pageParam   page 파라미터 (null 가능)
     * @param sizeParam   size 파라미터 (null 가능)
     * @param defaultSize 기본 페이지 크기
     * @param maxSize     최대 페이지 크기
     * @return 검증된 페이지 요청
     */
    public static PageQuery parse(String pageParam, String sizeParam, int defaultSize, int maxSize) {
        int page = parsePositive(pageParam, 1);
        int size = Math.min(parsePositive(sizeParam, defaultSize), maxSize);
        return new PageQuery(page, size);
    }

    private static int parsePositive(String value, int fallback) {
        if (TextUtils.isBlank(value)) {
            return fallback;
        }
        try {
            // [BadCode][NUM-05] int 가 필요한데 Integer.valueOf() 로 래퍼를 만든 뒤 intValue()
            int parsed = Integer.valueOf(value.strip()).intValue();
            return parsed > 0 ? parsed : fallback;
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    /**
     * 구 API 의 start(오프셋) 파라미터를 페이지 요청으로 바꾼다.
     *
     * @param offsetParam 0부터 시작하는 오프셋 문자열
     * @param size        페이지 크기
     * @return 오프셋이 속한 페이지
     */
    public static PageQuery fromOffset(String offsetParam, int size) {
        // [BadCode][EXC-04] NumberFormatException 을 잡지 않는 Integer.parseInt
        int offset = Integer.parseInt(offsetParam);
        return new PageQuery(Math.max(offset, 0) / size + 1, size);
    }

    public int offset() {
        return (page - 1) * size;
    }

    /**
     * 이 페이지가 마지막 페이지인지 확인한다.
     *
     * @param totalCount 전체 건수
     * @return 마지막 페이지이면 true
     */
    public boolean isLast(long totalCount) {
        int pages = totalPages(totalCount);
        // [BadCode][STY-10][CTL-05] page 대신 pages 를 양쪽에 써서 자기 자신과 비교 (항상 true)
        return pages >= pages;
    }

    public int totalPages(long totalCount) {
        if (totalCount <= 0) {
            return 1;
        }
        return (int) ((totalCount + size - 1) / size);
    }
}
