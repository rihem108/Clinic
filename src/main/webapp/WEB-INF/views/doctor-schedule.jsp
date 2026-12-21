<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="header.jsp" />

<h1>My appointments</h1>

<form method="get" class="row" action="${pageContext.request.contextPath}/doctor/schedule">
    <label>Only this day <input type="date" name="date" value="${date}"></label>
    <button type="submit">Show</button>
    <a href="${pageContext.request.contextPath}/doctor/schedule">Show all upcoming</a>
</form>

<c:if test="${not empty error}"><p class="error"><c:out value="${error}"/></p></c:if>

<h2>
    <c:choose>
        <c:when test="${not empty date}">${date}</c:when>
        <c:otherwise>All upcoming</c:otherwise>
    </c:choose>
</h2>
<c:choose>
    <c:when test="${empty appointments}"><p>No booked appointment.</p></c:when>
    <c:otherwise>
        <table>
            <tr><th>Day</th><th>Time</th><th>Patient</th><th>Phone</th><th>Booking code</th></tr>
            <c:forEach var="a" items="${appointments}">
                <tr>
                    <td>${a.startTime.toLocalDate()}</td>
                    <td>${a.startTime.toLocalTime()} - ${a.endTime.toLocalTime()}</td>
                    <td><c:out value="${a.patient.fullName}"/></td>
                    <td><c:out value="${a.patient.phone}"/></td>
                    <td><span class="code"><c:out value="${a.cancellationCode}"/></span></td>
                </tr>
            </c:forEach>
        </table>
    </c:otherwise>
</c:choose>

<jsp:include page="footer.jsp" />
