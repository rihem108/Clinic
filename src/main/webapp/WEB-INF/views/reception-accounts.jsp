<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="header.jsp" />

<h1>Accounts</h1>
<p class="muted">A disabled account cannot sign in. Doctors waiting for approval are on the
  <a href="${pageContext.request.contextPath}/reception/doctors">approval page</a>.</p>

<c:if test="${param.done == 'disabled'}"><p class="success">Account disabled.</p></c:if>
<c:if test="${param.done == 'enabled'}"><p class="success">Account enabled.</p></c:if>
<c:if test="${not empty error}"><p class="error"><c:out value="${error}"/></p></c:if>

<table>
  <tr><th>Name</th><th>Username</th><th>Role</th><th>Status</th><th></th></tr>
  <c:forEach var="u" items="${accounts}">
    <tr>
      <td><c:out value="${u.fullName}"/></td>
      <td><c:out value="${u.username}"/></td>
      <td>${u.role}</td>
      <td><span class="badge badge-${u.status}">${u.status}</span></td>
      <td>
        <c:if test="${u.id != currentUser.id}">
          <c:if test="${u.status == 'ACTIVE'}">
            <form method="post" action="${pageContext.request.contextPath}/reception/accounts" class="inline">
              <input type="hidden" name="csrf" value="${sessionScope.csrfToken}">
              <input type="hidden" name="userId" value="${u.id}">
              <button type="submit" name="action" value="disable" class="danger">Disable</button>
            </form>
          </c:if>
          <c:if test="${u.status == 'DISABLED'}">
            <form method="post" action="${pageContext.request.contextPath}/reception/accounts" class="inline">
              <input type="hidden" name="csrf" value="${sessionScope.csrfToken}">
              <input type="hidden" name="userId" value="${u.id}">
              <button type="submit" name="action" value="enable">Enable</button>
            </form>
          </c:if>
        </c:if>
      </td>
    </tr>
  </c:forEach>
</table>

<jsp:include page="footer.jsp" />
