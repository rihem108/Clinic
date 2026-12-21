<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="header.jsp" />

<h1>Patient area</h1>
<p class="muted">Welcome, <c:out value="${currentUser.fullName}"/>.</p>

<div class="cards">
    <a href="${pageContext.request.contextPath}/patient/doctors"><strong>Find a doctor</strong><span>Choose a specialty, a doctor and a free time.</span></a>
    <a href="${pageContext.request.contextPath}/patient/appointments"><strong>My appointments</strong><span>See your bookings and cancel up to 48h before.</span></a>
</div>

<jsp:include page="footer.jsp" />
