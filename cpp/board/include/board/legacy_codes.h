/* 구 게시판 시스템과 공유하는 코드표 (C 로 작성된 모듈) */
#ifndef BOARD_LEGACY_CODES_H
#define BOARD_LEGACY_CODES_H

#ifdef __cplusplus
extern "C" {
#endif

/* 회원/게시글/첨부 번호로 구 시스템의 한 줄 요약 코드를 만든다 (등급*100 + 가중치*10 + 첨부 한도). */
int board_legacy_summary(int memberId, int postId, int attachId);

#ifdef __cplusplus
}
#endif

#endif
