<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="header.jsp" />

<h1>My appointments</h1>

<c:if test="${param.cancelled == '1'}"><p class="success">Appointment cancelled.</p></c:if>
<c:if test="${not empty error}"><p class="error"><c:out value="${error}"/></p></c:if>

<c:choose>
    <c:when test="${empty appointments}">
        <p>No appointment yet. <a href="${pageContext.request.contextPath}/patient/doctors">Find a doctor</a></p>
    </c:when>
    <c:otherwise>
        <table>
            <tr><th>Day</th><th>Time</th><th>Doctor</th><th>Booking code</th><th>Status</th><th></th></tr>
            <c:forEach var="a" items="${appointments}">
                <tr>
                    <td>${a.startTime.toLocalDate()}</td>
                    <td>${a.startTime.toLocalTime()} - ${a.endTime.toLocalTime()}</td>
                    <td>Dr <c:out value="${a.doctor.user.fullName}"/> (<c:out value="${a.doctor.specialty.name}"/>)</td>
                    <td><span class="code"><c:out value="${a.cancellationCode}"/></span></td>
                    <td><span class="badge badge-${a.status}">${a.status}</span></td>
                    <td>
                        <c:choose>
                            <c:when test="${a.status == 'BOOKED' and a.startTime.isAfter(cancelLimit)}">
                                <form method="post" action="${pageContext.request.contextPath}/patient/appointments" class="inline">
                                    <input type="hidden" name="csrf" value="${sessionScope.csrfToken}">
                                    <input type="hidden" name="appointmentId" value="${a.id}">
                                    <button type="submit" class="danger">Cancel</button>
                                </form>
                            </c:when>
                            <c:when test="${a.status == 'BOOKED' and a.startTime.isAfter(now)}">
                                <span class="muted">Less than 48h: call reception</span>
                            </c:when>
                        </c:choose>
                    </td>
                </tr>
            </c:forEach>
        </table>
    </c:otherwise>
</c:choose>

<jsp:include page="footer.jsp" />
