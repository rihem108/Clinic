<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head><title>Specialties</title></head>
<body>
<p>
    Signed in as <c:out value="${currentUser.fullName}"/> (<c:out value="${currentUser.role}"/>)
</p>
<form method="post" action="${pageContext.request.contextPath}/logout">
    <button type="submit">Sign out</button>
</form>

<h1>Specialties</h1>

<c:if test="${not empty error}">
    <p style="color:red"><c:out value="${error}"/></p>
</c:if>

<ul>
    <c:forEach var="s" items="${specialties}">
        <li><c:out value="${s.name}"/></li>
    </c:forEach>
</ul>

<form method="post" action="${pageContext.request.contextPath}/specialties">
    <input type="text" name="name" placeholder="New specialty">
    <button type="submit">Add</button>
</form>
</body>
</html>
