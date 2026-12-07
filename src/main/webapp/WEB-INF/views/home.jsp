<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>메인페이지</title>
    <link rel="stylesheet" href="<c:url value='/css/home.css' />">
    <link rel="stylesheet" href="<c:url value='/css/header.css' />">
    <link rel="stylesheet" href="<c:url value='/css/footer.css' />">
    <script defer src="<c:url value='/js/session-timer.js' />"></script>
</head>
<body>
    <%-- ===== 공통 헤더 ===== --%>
    <%@ include file="/WEB-INF/views/shared/header.jspf" %>
    <%-- ===== 메인 화면 ===== --%>
    <main>
        <h1>메인페이지</h1>
        <a href="<c:url value='/posts' />">게시판</a>
    </main>
    <%-- ===== 공통 푸터 ===== --%>
    <%@ include file="/WEB-INF/views/shared/footer.jspf" %>
</body>
</html>
