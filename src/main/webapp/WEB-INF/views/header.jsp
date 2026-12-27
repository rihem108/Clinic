<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Shared header (Lab 2, Step 7). Included at the top of every page. --%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Clinic Booking</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<header class="topbar">
    <div class="container topbar-inner">
        <a class="brand" href="${pageContext.request.contextPath}/">&#10010; Clinic Booking</a>

        <nav>
            <c:choose>
                <c:when test="${currentUser.loggedIn and currentUser.role == 'PATIENT'}">
                    <a href="${pageContext.request.contextPath}/patient/home">Home</a>
                    <a href="${pageContext.request.contextPath}/patient/doctors">Find a doctor</a>
                    <a href="${pageContext.request.contextPath}/patient/appointments">My appointments</a>
                </c:when>
                <c:when test="${currentUser.loggedIn and currentUser.role == 'DOCTOR'}">
                    <a href="${pageContext.request.contextPath}/doctor/home">Home</a>
                    <a href="${pageContext.request.contextPath}/doctor/availability">My availability</a>
                    <a href="${pageContext.request.contextPath}/doctor/schedule">My appointments</a>
                </c:when>
                <c:when test="${currentUser.loggedIn and currentUser.role == 'RECEPTION'}">
                    <a href="${pageContext.request.contextPath}/reception/home">Home</a>
                    <a href="${pageContext.request.contextPath}/reception/doctors">Doctors to approve</a>
                    <a href="${pageContext.request.contextPath}/reception/book">Book</a>
                    <a href="${pageContext.request.contextPath}/reception/appointments">Appointments</a>
                    <a href="${pageContext.request.contextPath}/reception/accounts">Accounts</a>
                </c:when>
            </c:choose>
        </nav>

        <div class="user">
            <c:choose>
                <c:when test="${currentUser.loggedIn}">
                    <span><c:out value="${currentUser.fullName}"/></span>
                    <form method="post" action="${pageContext.request.contextPath}/logout" class="inline">
                        <input type="hidden" name="csrf" value="${sessionScope.csrfToken}">
                        <button type="submit" class="btn btn-light">Sign out</button>
                    </form>
                </c:when>
                <c:otherwise>
                    <a href="${pageContext.request.contextPath}/login">Sign in</a>
                    <a class="btn btn-light" href="${pageContext.request.contextPath}/signup">Create account</a>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</header>
<main class="container">
