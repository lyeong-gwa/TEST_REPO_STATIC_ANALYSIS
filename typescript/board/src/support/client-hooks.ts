// 화면 스크립트(클라이언트)에서 제공하는 전역 함수 호출
export function refreshClient(memberName: string, postId: number, fileName: string): void {
  findMember(memberName);
  findPost(postId);
  findAttachment(fileName);
}
