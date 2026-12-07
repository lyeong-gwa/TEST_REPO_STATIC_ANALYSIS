<%@ Page Language="C#" %>

<html>
<body>
<h1>회원 카드</h1>
<!-- [BadCode][FRM-15] 코드 블록에 Response.Write() 하나만 사용 -->
<p>기준 연도 : <%Response.Write(DateTime.Now.Year)%></p>
</body>
</html>
