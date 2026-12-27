<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="header.jsp" />

<h1>Reception area</h1>
<p class="muted">Welcome, <c:out value="${currentUser.fullName}"/>.</p>

<div class="cards">
    <a href="${pageContext.request.contextPath}/reception/doctors"><strong>Doctors to approve</strong><span>Approve or reject new doctor accounts.</span></a>
    <a href="${pageContext.request.contextPath}/reception/book"><strong>Book for a patient</strong><span>For a patient who phones or walks in.</span></a>
    <a href="${pageContext.request.contextPath}/reception/appointments"><strong>Appointments</strong><span>Search by booking code and cancel.</span></a>
    <a href="${pageContext.request.contextPath}/reception/staff"><strong>New reception account</strong><span>Create an account for a colleague.</span></a>
    <a href="${pageContext.request.contextPath}/reception/accounts"><strong>Accounts</strong><span>Disable or enable an account.</span></a>
</div>

<jsp:include page="footer.jsp" />
