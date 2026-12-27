<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="header.jsp" />

<div class="card auth-card">
    <h1>Sign in</h1>

    <c:if test="${param.registered == 'doctor'}">
        <p class="success">Thank you! Your account will be active after the reception approves it.</p>
    </c:if>

    <c:if test="${not empty error}">
        <p class="error"><c:out value="${error}"/></p>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/login">
        <input type="hidden" name="csrf" value="${sessionScope.csrfToken}">
        <p>
            <label>Username<br>
                <input type="text" name="username" value="<c:out value='${username}'/>">
            </label>
        </p>
        <p>
            <label>Password<br>
                <input type="password" name="password">
            </label>
        </p>
        <button type="submit">Sign in</button>
    </form>

    <p>New here? <a href="${pageContext.request.contextPath}/signup">Create an account</a></p>
</div>

<jsp:include page="footer.jsp" />
