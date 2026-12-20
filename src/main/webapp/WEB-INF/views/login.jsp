<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head><title>Sign in</title></head>
<body>
<h1>Sign in</h1>

<c:if test="${not empty error}">
    <p style="color:red"><c:out value="${error}"/></p>
</c:if>

<form method="post" action="${pageContext.request.contextPath}/login">
    <p>
        <label>Username<br>
            <input type="text" name="username" value="<c:out value='${username}'/>">
        </label>
    </p>
    <p>
        <label>Password<br>
            <input type="password" name="password">
        </label>
    </p>
    <button type="submit">Sign in</button>
</form>
</body>
</html>
