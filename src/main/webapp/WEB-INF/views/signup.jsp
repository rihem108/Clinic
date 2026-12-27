<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="header.jsp" />

<div class="card auth-card">
    <h1>Create an account</h1>

    <c:if test="${not empty error}">
        <p class="error"><c:out value="${error}"/></p>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/signup">
        <input type="hidden" name="csrf" value="${sessionScope.csrfToken}">

        <fieldset>
            <legend>I am a...</legend>
            <label><input type="radio" name="role" value="PATIENT"
            ${param.role == 'PATIENT' ? 'checked' : ''}> Patient</label>
            <label><input type="radio" name="role" value="DOCTOR"
            ${param.role == 'DOCTOR' ? 'checked' : ''}> Doctor</label>
        </fieldset>

        <p><label>Full name<br>
            <input type="text" name="fullName" value="<c:out value='${param.fullName}'/>"></label><c:if test="${not empty fieldErrors.fullName}"><span class="field-error"><c:out value="${fieldErrors.fullName}"/></span></c:if></p>
        <p><label>Phone<br>
            <input type="text" name="phone" value="<c:out value='${param.phone}'/>"></label></p>
        <p><label>Username<br>
            <input type="text" name="username" value="<c:out value='${param.username}'/>"></label><c:if test="${not empty fieldErrors.username}"><span class="field-error"><c:out value="${fieldErrors.username}"/></span></c:if></p>
        <p><label>Password (at least 8 characters)<br>
            <input type="password" name="password"></label><c:if test="${not empty fieldErrors.password}"><span class="field-error"><c:out value="${fieldErrors.password}"/></span></c:if></p>

        <%-- Hidden until "Doctor" is chosen. Stays open after an error if Doctor was chosen. --%>
        <fieldset id="doctorFields" ${param.role == 'DOCTOR' ? '' : 'hidden'}>
            <legend>Doctors only</legend>
            <p>Your account will be active after the reception approves it.</p>
            <p><label>Specialty<br>
                <select name="specialtyId">
                    <option value="">-- choose --</option>
                    <c:forEach var="s" items="${specialties}">
                        <option value="${s.id}" ${param.specialtyId == s.id ? 'selected' : ''}>
                            <c:out value="${s.name}"/>
                        </option>
                    </c:forEach>
                </select></label><c:if test="${not empty fieldErrors.specialtyId}"><span class="field-error"><c:out value="${fieldErrors.specialtyId}"/></span></c:if></p>
            <p><label>...or a new specialty<br>
                <input type="text" name="newSpecialty" value="<c:out value='${param.newSpecialty}'/>"></label></p>
            <p><label>Consultation length (minutes)<br>
                <input type="number" name="consultationMinutes" min="10" max="120" step="5"
                       value="${empty param.consultationMinutes ? 30 : param.consultationMinutes}"></label><c:if test="${not empty fieldErrors.consultationMinutes}"><span class="field-error"><c:out value="${fieldErrors.consultationMinutes}"/></span></c:if></p>
        </fieldset>

        <button type="submit">Create account</button>
    </form>

    <p>Already have an account? <a href="${pageContext.request.contextPath}/login">Sign in</a></p>
</div>

<script>
    // Plain JavaScript, no framework (R2).
    // When the user clicks a role, show the doctor fields only for "Doctor".
    const doctorFields = document.getElementById("doctorFields");
    document.querySelectorAll('input[name="role"]').forEach(radio => {
        radio.addEventListener("change", () => {
            doctorFields.hidden = (radio.value !== "DOCTOR");
        });
    });
</script>

<jsp:include page="footer.jsp" />
