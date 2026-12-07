<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>로그인</title>
    <link rel="stylesheet" href="<c:url value='/css/home.css' />">
    <link rel="stylesheet" href="<c:url value='/css/header.css' />">
    <link rel="stylesheet" href="<c:url value='/css/footer.css' />">
    <script defer src="<c:url value='/js/session-timer.js' />"></script>
</head>
<body>
    <%-- ===== 공통 헤더 ===== --%>
    <%@ include file="/WEB-INF/views/shared/header.jspf" %>
    <main>
        <h1>로그인</h1>
        <%-- ===== 로그인 오류 ===== --%>
        <c:if test="${param.error ne null}">
            <p role="alert">아이디 또는 비밀번호를 확인하세요.</p>
        </c:if>
        <%-- ===== 로그인 입력 폼 ===== --%>
        <form class="login-form" method="post" action="<c:url value='/login' />">
            <c:if test="${not empty param.returnTo}">
                <input type="hidden" name="returnTo" value="<c:out value='${param.returnTo}' />">
            </c:if>
            <c:if test="${not empty _csrf}">
                <input type="hidden" name="<c:out value="${_csrf.parameterName}" />"
                       value="<c:out value="${_csrf.token}" />">
            </c:if>
			<div>
	            <label for="username">아이디</label>
	            <input id="username" name="username" type="text" autocomplete="username" required>
			</div>
			<div>
	            <label for="password">비밀번호</label>
	            <input id="password" name="password" type="password" autocomplete="current-password" required>
			 </div>
			
            <button class="login-button" type="submit"<c:if test="${empty _csrf}"> disabled</c:if>>로그인</button>
           
        </form>
        <a href="<c:url value='/' />">메인으로</a>
    </main>
    <%-- ===== 공통 푸터 ===== --%>
    <%@ include file="/WEB-INF/views/shared/footer.jspf" %>
</body>
</html>
