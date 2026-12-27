<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- R7: controlled error page. Shows the status code and a simple message, NEVER the stack trace. --%>
<c:set var="code" value="${requestScope['jakarta.servlet.error.status_code']}"/>
<jsp:include page="header.jsp" />

<div class="card auth-card" style="text-align:center">
    <c:choose>
        <c:when test="${code == 403}">
            <h1>403</h1>
            <p>You are not allowed to do this.</p>
            <p class="muted">If you were filling a form, your session may have expired: go back, reload the page and try again.</p>
        </c:when>
        <c:when test="${code == 404}">
            <h1>404</h1>
            <p>This page does not exist.</p>
        </c:when>
        <c:otherwise>
            <h1>Something went wrong</h1>
            <p>Please try again. If it happens again, call the clinic.</p>
        </c:otherwise>
    </c:choose>
    <p><a class="btn" href="${pageContext.request.contextPath}/">Back to the start</a></p>
</div>

<jsp:include page="footer.jsp" />
