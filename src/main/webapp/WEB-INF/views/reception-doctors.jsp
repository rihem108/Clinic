<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="header.jsp" />

<h1>Doctors waiting for approval</h1>

<c:if test="${param.done == 'approve'}"><p class="success">Doctor approved.</p></c:if>
<c:if test="${param.done == 'reject'}"><p class="success">Doctor rejected.</p></c:if>
<c:if test="${not empty error}">
    <p class="error"><c:out value="${error}"/></p>
</c:if>

<c:choose>
    <c:when test="${empty pending}">
        <p>No doctor is waiting.</p>
    </c:when>
    <c:otherwise>
        <table>
            <tr><th>Name</th><th>Username</th><th>Phone</th><th>Specialty</th><th>Consultation</th><th></th></tr>
            <c:forEach var="d" items="${pending}">
                <tr>
                    <td><c:out value="${d.user.fullName}"/></td>
                    <td><c:out value="${d.user.username}"/></td>
                    <td><c:out value="${d.user.phone}"/></td>
                    <td><c:out value="${d.specialty.name}"/></td>
                    <td>${d.consultationMinutes} min</td>
                    <td>
                        <form method="post" action="${pageContext.request.contextPath}/reception/doctors" class="inline">
                            <input type="hidden" name="csrf" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="doctorId" value="${d.id}">
                            <button type="submit" name="action" value="approve">Approve</button>
                            <button type="submit" name="action" value="reject">Reject</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
        </table>
    </c:otherwise>
</c:choose>

<jsp:include page="footer.jsp" />
