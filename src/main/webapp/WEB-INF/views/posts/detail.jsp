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
</head>
<body>
    <main class="post-detail">
        <c:url var="listUrl" value="/posts">
            <c:param name="page" value="${listPage}" />
        </c:url>
        <a href="${listUrl}">목록으로</a>

        <article>
            <header class="post-detail-header">
                <h1><c:out value="${post.title}" default="제목 없음" /></h1>
                <p>
                    작성자 <c:out value="${post.userName}" />
                    · 등록일 <c:out value="${fn:substring(post.regDate, 0, 16)}" />
                </p>
            </header>
            <div class="post-detail-body"><c:out value="${post.contentsPreview}" /></div>
        </article>
    </main>
</body>
</html>
