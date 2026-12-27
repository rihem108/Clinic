<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="header.jsp" />

<h1>Appointments</h1>

<c:if test="${param.cancelled == '1'}"><p class="success">Appointment cancelled.</p></c:if>
<c:if test="${not empty error}"><p class="error"><c:out value="${error}"/></p></c:if>

<h2>Find by booking code</h2>
<form method="get" class="row" action="${pageContext.request.contextPath}/reception/appointments">
    <input type="text" name="code" value="<c:out value='${param.code}'/>" placeholder="e.g. 3F9A1C07">
    <button type="submit">Search</button>
</form>
<c:if test="${not empty searchError}"><p class="error"><c:out value="${searchError}"/></p></c:if>
<c:if test="${not empty found}">
    <p class="card">
    <strong><c:out value="${found.patient.fullName}"/></strong>
    (<c:out value="${found.patient.phone}"/>) with Dr <c:out value="${found.doctor.user.fullName}"/>,
    ${found.startTime.toLocalDate()} at ${found.startTime.toLocalTime()}, status ${found.status}
    <c:if test="${found.status == 'BOOKED'}">
        <form method="post" action="${pageContext.request.contextPath}/reception/appointments" class="inline">
            <input type="hidden" name="csrf" value="${sessionScope.csrfToken}">
            <input type="hidden" name="appointmentId" value="${found.id}">
            <button type="submit" class="danger">Cancel</button>
        </form>
    </c:if>
    </p>
</c:if>

<h2>Upcoming appointments</h2>
<c:choose>
    <c:when test="${empty upcoming}"><p>No upcoming appointment.</p></c:when>
    <c:otherwise>
        <table>
            <tr><th>Day</th><th>Time</th><th>Doctor</th><th>Patient</th><th>Phone</th><th>Code</th><th></th></tr>
            <c:forEach var="a" items="${upcoming}">
                <tr>
                    <td>${a.startTime.toLocalDate()}</td>
                    <td>${a.startTime.toLocalTime()} - ${a.endTime.toLocalTime()}</td>
                    <td>Dr <c:out value="${a.doctor.user.fullName}"/></td>
                    <td><c:out value="${a.patient.fullName}"/></td>
                    <td><c:out value="${a.patient.phone}"/></td>
                    <td><span class="code"><c:out value="${a.cancellationCode}"/></span></td>
                    <td>
                        <form method="post" action="${pageContext.request.contextPath}/reception/appointments" class="inline">
                            <input type="hidden" name="csrf" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="appointmentId" value="${a.id}">
                            <button type="submit" class="danger">Cancel</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
        </table>
    </c:otherwise>
</c:choose>

<jsp:include page="footer.jsp" />
