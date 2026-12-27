<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="header.jsp" />

<h1>Doctor area</h1>
<p class="muted">Welcome, <c:out value="${currentUser.fullName}"/>.</p>

<div class="cards">
    <a href="${pageContext.request.contextPath}/doctor/availability"><strong>My availability</strong><span>Add the hours you work each day.</span></a>
    <a href="${pageContext.request.contextPath}/doctor/schedule"><strong>My appointments</strong><span>See who is coming and when.</span></a>
</div>

<jsp:include page="footer.jsp" />
