<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="header.jsp" />

<h1>New reception account</h1>

<c:if test="${param.created == '1'}">
    <p class="success">Account created. Your colleague can sign in now.</p>
</c:if>
<c:if test="${not empty error}">
    <p class="error"><c:out value="${error}"/></p>
</c:if>

<form method="post" class="card auth-card" style="margin-left:0" action="${pageContext.request.contextPath}/reception/staff">
    <input type="hidden" name="csrf" value="${sessionScope.csrfToken}">
    <p><label>Full name<br>
        <input type="text" name="fullName" value="<c:out value='${param.fullName}'/>"></label><c:if test="${not empty fieldErrors.fullName}"><span class="field-error"><c:out value="${fieldErrors.fullName}"/></span></c:if></p>
    <p><label>Phone<br>
        <input type="text" name="phone" value="<c:out value='${param.phone}'/>"></label></p>
    <p><label>Username<br>
        <input type="text" name="username" value="<c:out value='${param.username}'/>"></label><c:if test="${not empty fieldErrors.username}"><span class="field-error"><c:out value="${fieldErrors.username}"/></span></c:if></p>
    <p><label>Password (at least 8 characters)<br>
        <input type="password" name="password"></label><c:if test="${not empty fieldErrors.password}"><span class="field-error"><c:out value="${fieldErrors.password}"/></span></c:if></p>
    <button type="submit">Create account</button>
</form>

<jsp:include page="footer.jsp" />
