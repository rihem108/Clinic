<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="header.jsp" />

<h1>Find a doctor</h1>

<c:if test="${not empty error}">
    <p class="error"><c:out value="${error}"/></p>
</c:if>

<%-- Step 1: choose a specialty (GET form: the choice goes in the URL) --%>
<form method="get" class="row" action="${pageContext.request.contextPath}/patient/doctors">
    <label>Specialty
        <select name="specialtyId">
            <option value="">-- choose --</option>
            <c:forEach var="s" items="${specialties}">
                <option value="${s.id}" ${param.specialtyId == s.id ? 'selected' : ''}>
                    <c:out value="${s.name}"/>
                </option>
            </c:forEach>
        </select>
    </label>
    <button type="submit">Show doctors</button>
</form>

<%-- Step 2: the doctors of that specialty --%>
<c:if test="${not empty param.specialtyId and empty error}">
    <c:choose>
        <c:when test="${empty doctors}">
            <p>No doctor available in this specialty yet.</p>
        </c:when>
        <c:otherwise>
            <table>
                <tr><th>Doctor</th><th>Consultation</th><th></th></tr>
                <c:forEach var="d" items="${doctors}">
                    <tr>
                        <td>Dr <c:out value="${d.user.fullName}"/></td>
                        <td>${d.consultationMinutes} min</td>
                        <td><a href="${pageContext.request.contextPath}/patient/slots?doctorId=${d.id}">Book</a></td>
                    </tr>
                </c:forEach>
            </table>
        </c:otherwise>
    </c:choose>
</c:if>

<jsp:include page="footer.jsp" />
