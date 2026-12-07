<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>게시판</title>
    <link rel="stylesheet" href="<c:url value='/css/board.css' />">
    <link rel="stylesheet" href="<c:url value='/css/header.css' />">
    <link rel="stylesheet" href="<c:url value='/css/footer.css' />">
    <script defer src="<c:url value='/js/session-timer.js' />"></script>
</head>
<body>
    <%-- ===== 공통 헤더 ===== --%>
    <%@ include file="/WEB-INF/views/shared/header.jspf" %>
    <%-- ===== 게시판 제목과 새 글 작성 ===== --%>
    <div class="board-toolbar">
        <h1>게시판</h1>
        <c:url var="writeUrl" value="/posts/new">
            <c:param name="page" value="${currentPage}" />
        </c:url>
        <a class="login-button" href="${writeUrl}">새 글 작성</a>
    </div>
    <%-- ===== 검색 폼 ===== --%>
    <c:url var="searchUrl" value="/posts" />
    <form class="board-search" method="get" action="${searchUrl}">
        <label for="searchType">검색 기준</label>
        <select id="searchType" name="searchType">
            <option value="title" ${searchType ne 'author' ? 'selected' : ''}>제목</option>
            <option value="author" ${searchType eq 'author' ? 'selected' : ''}>작성자</option>
        </select>
        <label for="keyword">검색어</label>
        <input id="keyword" name="keyword" type="search" value="<c:out value='${keyword}' />">
        <button class="login-button" type="submit">검색</button>
    </form>
    <%-- ===== 게시글 목록 ===== --%>
    <div class="table-wrap">
        <table class="board-table">
            <colgroup>
                <col class="board-number">
                <col class="board-title">
                <col>
                <col class="board-author">
                <col class="board-date">
            </colgroup>
            <thead>
                <tr>
                    <th scope="col">번호</th>
                    <th scope="col">제목</th>
                    <th scope="col">내용</th>
                    <th scope="col">작성자</th>
                    <th scope="col">등록일</th>
                </tr>
            </thead>
            <tbody>
                <c:if test="${empty posts}">
                    <tr><td colspan="5" class="board-empty-message"><c:out value="${empty keyword ? '등록된 게시글이 없습니다.' : '검색 결과가 없습니다.'}" /></td></tr>
                </c:if>
                <c:forEach var="post" items="${posts}" varStatus="status">
                    <tr class="board-post">
                        <td><c:out value="${offset + status.count}" /></td>
                        <td>
                            <c:url var="detailUrl" value="/posts/${post.idx}">
                                <c:param name="page" value="${currentPage}" />
                            </c:url>
                            <div class="board-preview">
                                <a href="${detailUrl}"><c:out value="${post.title}" default="제목 없음" /></a>
                            </div>
                        </td>
                        <td>    	
                        	<div class="board-preview">
					        	<c:out value="${post.contentsText}" />
					    	</div>
					    </td>
                        <td class="board-author-name"><c:out value="${post.userName}" /></td>
                        <td><div class="board-single-line"><c:out value="${fn:substring(post.regDate, 0, 16)}" /></div></td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
    <%-- ===== 페이지 이동 ===== --%>
    <c:if test="${totalPages > 1}">
        <nav class="pagination" aria-label="게시판 페이지">
            <c:if test="${currentPage > 1}">
                <c:url var="firstUrl" value="/posts">
                    <c:if test="${not empty keyword}">
                        <c:param name="searchType" value="${searchType}" />
                        <c:param name="keyword" value="${keyword}" />
                    </c:if>
                    <c:param name="page" value="1" />
                </c:url>
                <a href="${firstUrl}">처음</a>
                <c:url var="previousUrl" value="/posts">
                    <c:if test="${not empty keyword}">
                        <c:param name="searchType" value="${searchType}" />
                        <c:param name="keyword" value="${keyword}" />
                    </c:if>
                    <c:param name="page" value="${currentPage - 1}" />
                </c:url>
                <a href="${previousUrl}">이전</a>
            </c:if>

            <c:forEach begin="${firstPageLink}" end="${lastPageLink}" var="pageNumber">
                <c:choose>
                    <c:when test="${pageNumber == currentPage}">
                        <span aria-current="page"><c:out value="${pageNumber}" /></span>
                    </c:when>
                    <c:otherwise>
                        <c:url var="pageUrl" value="/posts">
                            <c:if test="${not empty keyword}">
                                <c:param name="searchType" value="${searchType}" />
                                <c:param name="keyword" value="${keyword}" />
                            </c:if>
                            <c:param name="page" value="${pageNumber}" />
                        </c:url>
                        <a href="${pageUrl}"><c:out value="${pageNumber}" /></a>
                    </c:otherwise>
                </c:choose>
            </c:forEach>

            <c:if test="${currentPage < totalPages}">
                <c:url var="nextUrl" value="/posts">
                    <c:if test="${not empty keyword}">
                        <c:param name="searchType" value="${searchType}" />
                        <c:param name="keyword" value="${keyword}" />
                    </c:if>
                    <c:param name="page" value="${currentPage + 1}" />
                </c:url>
                <a href="${nextUrl}">다음</a>
                <c:url var="lastUrl" value="/posts">
                    <c:if test="${not empty keyword}">
                        <c:param name="searchType" value="${searchType}" />
                        <c:param name="keyword" value="${keyword}" />
                    </c:if>
                    <c:param name="page" value="${totalPages}" />
                </c:url>
                <a href="${lastUrl}">마지막</a>
            </c:if>
        </nav>
    </c:if>
    <%-- ===== 공통 푸터 ===== --%>
    <%@ include file="/WEB-INF/views/shared/footer.jspf" %>
</body>
</html>
