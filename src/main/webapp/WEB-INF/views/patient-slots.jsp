<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="header.jsp" />

<c:if test="${not empty error}">
    <p class="error"><c:out value="${error}"/></p>
</c:if>

<c:if test="${not empty doctor}">
    <h1>Dr <c:out value="${doctor.user.fullName}"/></h1>
    <p><c:out value="${doctor.specialty.name}"/>, ${doctor.consultationMinutes} min per consultation</p>

    <c:if test="${not empty param.code}">
        <p class="success">Booked! Your booking code is <strong class="code"><c:out value="${param.code}"/></strong>.
            Keep it: reception asks for it if you call.</p>
    </c:if>
    <c:if test="${not empty bookError}">
        <p class="error"><c:out value="${bookError}"/></p>
    </c:if>

    <%-- Choose the day (GET: the day goes in the URL) --%>
    <form method="get" class="row" action="${pageContext.request.contextPath}/patient/slots">
        <input type="hidden" name="doctorId" value="${doctor.id}">
        <label>Day <input type="date" name="date" value="${date}"></label>
        <button type="submit">Show free times</button>
    </form>

    <h2>Free times on ${date}</h2>
    <c:choose>
        <c:when test="${empty slots}">
            <p>No free time on this day. Try another day.</p>
        </c:when>
        <c:otherwise>
            <%-- One small POST form per block: the button sends that start time --%>
            <div class="slots">
                <c:forEach var="t" items="${slots}">
                    <form method="post" action="${pageContext.request.contextPath}/patient/slots" class="inline">
                        <input type="hidden" name="csrf" value="${sessionScope.csrfToken}">
                        <input type="hidden" name="doctorId" value="${doctor.id}">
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
