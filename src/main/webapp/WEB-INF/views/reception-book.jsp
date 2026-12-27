<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="header.jsp" />

<h1>Book for a patient</h1>

<c:if test="${not empty param.code}">
    <p class="success">Booked! Booking code: <strong class="code"><c:out value="${param.code}"/></strong>
        (read it to the patient).</p>
</c:if>
<c:if test="${not empty error}"><p class="error"><c:out value="${error}"/></p></c:if>
<c:if test="${not empty bookError}"><p class="error"><c:out value="${bookError}"/></p></c:if>

<%-- Step 1: who, which doctor, which day (GET: everything goes in the URL) --%>
<form method="get" class="card" action="${pageContext.request.contextPath}/reception/book">
    <p><label>Patient username<br>
        <input type="text" name="patient" value="<c:out value='${param.patient}'/>"></label></p>
    <p><label>Doctor<br>
        <select name="doctorId">
            <option value="">-- choose --</option>
            <c:forEach var="d" items="${doctors}">
                <option value="${d.id}" ${param.doctorId == d.id ? 'selected' : ''}>
                    <c:out value="${d.specialty.name}"/>: Dr <c:out value="${d.user.fullName}"/>
                </option>
            </c:forEach>
        </select></label></p>
    <p><label>Day<br><input type="date" name="date" value="${date}"></label></p>
    <button type="submit">Show free times</button>
</form>

<%-- Step 2: the free times, one button each (POST) --%>
<c:if test="${not empty patientUser}">
    <h2>Free times on ${date} for <c:out value="${patientUser.fullName}"/></h2>
    <c:choose>
        <c:when test="${empty slots}"><p>No free time on this day.</p></c:when>
        <c:otherwise>
            <div class="slots">
                <c:forEach var="t" items="${slots}">
                    <form method="post" action="${pageContext.request.contextPath}/reception/book" class="inline">
                        <input type="hidden" name="csrf" value="${sessionScope.csrfToken}">
                        <input type="hidden" name="patient" value="<c:out value='${patientUser.username}'/>">
                        <input type="hidden" name="doctorId" value="${param.doctorId}">
                        <input type="hidden" name="date" value="${date}">
                        <input type="hidden" name="start" value="${t}">
                        <button type="submit">${t.toLocalTime()}</button>
                    </form>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</c:if>

<jsp:include page="footer.jsp" />
