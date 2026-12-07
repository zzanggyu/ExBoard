<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="editing" value="${not empty editIdx}" />
<c:set var="editorTitle" value="${editing ? '게시글 수정' : '새 글 작성'}" />
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${editorTitle}" /></title>
    <link rel="stylesheet" href="<c:url value='/css/board.css' />">
    <link rel="stylesheet" href="<c:url value='/css/header.css' />">
    <link rel="stylesheet" href="<c:url value='/css/footer.css' />">
    <script defer src="<c:url value='/js/session-timer.js' />"></script>
</head>
<body>
    <%-- ===== 공통 헤더 ===== --%>
    <%@ include file="/WEB-INF/views/shared/header.jspf" %>
    <main class="post-editor">
        <h1><c:out value="${editorTitle}" /></h1>
        <c:set var="postUrl" value="/posts/${editIdx}" />
        <c:set var="submitPath" value="${editing ? postUrl.concat('/edit') : '/posts'}" />
        <%-- ===== 등록·수정 및 취소 경로 ===== --%>
        <c:url var="formUrl" value="${submitPath}" />
        <c:url var="cancelUrl" value="${editing ? postUrl : '/posts'}">
            <c:param name="page" value="${listPage}" />
        </c:url>
        <%-- ===== 입력 오류 ===== --%>
        <c:if test="${not empty error}">
            <p role="alert"><c:out value="${error}" /></p>
        </c:if>
        <%-- ===== 제목과 본문 입력 ===== --%>
        <form class="post-editor-form" method="post" action="${formUrl}">
            <input type="hidden" name="<c:out value="${_csrf.parameterName}" />"
                   value="<c:out value="${_csrf.token}" />">
            <input type="hidden" name="page" value="${listPage}">
            <label for="title">제목</label>
            <input id="title" name="title" type="text" value="<c:out value="${title}" />" required>

            <label for="contents">본문</label>
            <textarea id="contents" name="contents" rows="10" required><c:out value="${contents}" /></textarea>

            <%-- ===== 등록·저장 및 취소 ===== --%>
            <div class="post-editor-actions">
                <a class="login-button" href="${cancelUrl}">취소</a>
                <button class="login-button" type="submit"><c:out value="${editing ? '저장' : '등록'}" /></button>
            </div>
        </form>
    </main>
    <%-- ===== 공통 푸터 ===== --%>
    <%@ include file="/WEB-INF/views/shared/footer.jspf" %>
</body>
</html>
