<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="header.jsp" />

<h1>My availability</h1>

<c:if test="${not empty error}">
    <p class="error"><c:out value="${error}"/></p>
</c:if>

<h2>Add a window</h2>
<form method="post" action="${pageContext.request.contextPath}/doctor/availability" class="row">
    <input type="hidden" name="csrf" value="${sessionScope.csrfToken}">
    <label>Date <input type="date" name="date" value="<c:out value='${param.date}'/>"><c:if test="${not empty fieldErrors.date}"><span class="field-error"><c:out value="${fieldErrors.date}"/></span></c:if></label>
    <label>From <input type="time" name="from" value="<c:out value='${param.from}'/>"></label>
    <label>To <input type="time" name="to" value="<c:out value='${param.to}'/>"><c:if test="${not empty fieldErrors.to}"><span class="field-error"><c:out value="${fieldErrors.to}"/></span></c:if></label>
    <button type="submit">Add</button>
</form>

<h2>My windows</h2>
<c:choose>
    <c:when test="${empty slots}">
        <p>No availability yet. Patients cannot book you until you add a window.</p>
    </c:when>
    <c:otherwise>
        <table>
            <tr><th>Day</th><th>From</th><th>To</th><th></th></tr>
            <c:forEach var="s" items="${slots}">
                <tr>
                    <td>${s.startTime.toLocalDate()}</td>
                    <td>${s.startTime.toLocalTime()}</td>
                    <td>${s.endTime.toLocalTime()}</td>
                    <td>
                        <form method="post" action="${pageContext.request.contextPath}/doctor/availability" class="inline">
                            <input type="hidden" name="csrf" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="slotId" value="${s.id}">
                            <button type="submit" name="action" value="remove">Remove</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
        </table>
    </c:otherwise>
</c:choose>

<jsp:include page="footer.jsp" />
