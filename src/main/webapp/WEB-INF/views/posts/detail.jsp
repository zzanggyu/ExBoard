<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${post.title}" default="게시글" /></title>
    <link rel="stylesheet" href="<c:url value='/css/board.css' />">
    <link rel="stylesheet" href="<c:url value='/css/header.css' />">
    <link rel="stylesheet" href="<c:url value='/css/footer.css' />">
    <script defer src="<c:url value='/js/session-timer.js' />"></script>
    <script defer src="<c:url value='/js/replies.js' />"></script>
</head>
<body>
    <%-- ===== 공통 헤더 ===== --%>
    <%@ include file="/WEB-INF/views/shared/header.jspf" %>
    <main class="post-detail">
        <%-- ===== 목록 이동 ===== --%>
        <c:url var="listUrl" value="/posts">
            <c:param name="page" value="${listPage}" />
        </c:url>
        <a href="${listUrl}">목록으로</a>

        <article>
            <%-- ===== 게시글 정보 ===== --%>
            <header class="post-detail-header">
                <h1><c:out value="${post.title}" default="제목 없음" /></h1>
                <p>
                    작성자: <c:out value="${post.userName}" />
                    | 등록일: <c:out value="${fn:substring(post.regDate, 0, 16)}" />
                </p>
            </header>
            <%-- ===== 본문 ===== --%>
            <div class="post-detail-body"><c:out value="${post.contentsText}" /></div>
        </article>

        <%-- ===== 작성자 수정·삭제 ===== --%>
        <c:if test="${canManagePost}">
            <c:url var="editUrl" value="/posts/${post.idx}/edit">
                <c:param name="page" value="${listPage}" />
            </c:url>
            <c:url var="deleteUrl" value="/posts/${post.idx}/delete" />
            <form class="post-editor-actions" method="post" action="${deleteUrl}"
                  onsubmit="return confirm('이 게시글을 삭제할까요?');">
                <input type="hidden" name="<c:out value="${_csrf.parameterName}" />"
                       value="<c:out value="${_csrf.token}" />">
                <input type="hidden" name="page" value="${listPage}">
                <a class="login-button" href="${editUrl}">수정</a>
                <button class="login-button" type="submit">삭제</button>
            </form>
        </c:if>
        <%-- ===== 댓글 영역 ===== --%>
        <c:if test="${post.depth eq 0}">
            <%@ include file="/WEB-INF/views/posts/replies.jspf" %>
        </c:if>
    </main>
    <%-- ===== 공통 푸터 ===== --%>
    <%@ include file="/WEB-INF/views/shared/footer.jspf" %>
</body>
</html>
