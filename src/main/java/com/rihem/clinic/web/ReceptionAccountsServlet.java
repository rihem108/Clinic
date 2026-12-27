package com.rihem.clinic.web;

import com.rihem.clinic.service.CurrentUser;
import com.rihem.clinic.service.ReceptionService;
import com.rihem.clinic.service.ValidationException;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

// Reception: list all accounts, disable / enable one.
// Under /reception/ -> the filter lets only RECEPTION in.
@WebServlet("/reception/accounts")
public class ReceptionAccountsServlet extends HttpServlet {

    @Inject
    private ReceptionService receptionService;

    @Inject
    private CurrentUser currentUser;

    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("accounts", receptionService.getAllAccounts());
        req.getRequestDispatcher("/WEB-INF/views/reception-accounts.jsp").forward(req, resp);
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            boolean enable = "enable".equals(req.getParameter("action"));
            receptionService.changeStatus(currentUser.getId(),
                    Long.valueOf(req.getParameter("userId")), enable);
            resp.sendRedirect(req.getContextPath() + "/reception/accounts?done=" + (enable ? "enabled" : "disabled"));
        } catch (NumberFormatException e) {
            req.setAttribute("error", "Unknown account");
            doGet(req, resp);
        } catch (ValidationException e) {
            req.setAttribute("error", e.getMessage());
            doGet(req, resp);
        }
    }
}
