package com.yesys.comm;

import com.yesys.user.UserDTO;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

public class CommUtil {

    public static UserDTO getLoginUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return null;
        }
        try {
            Object loginUser = session.getAttribute("loginUser");
            return loginUser instanceof UserDTO ? (UserDTO) loginUser : null;
        } catch (IllegalStateException e) {
            // The session may have been invalidated by a concurrent request.
            return null;
        }
    }

    public static boolean isLoggedIn(HttpServletRequest req) {
        return getLoginUser(req) != null;
    }

    public static int getPage(HttpServletRequest req) {
        int page = 1;
        String pageStr = req.getParameter("page");
        if (pageStr != null && !pageStr.trim().isEmpty()) {
            try {
                page = Integer.parseInt(pageStr.trim());
            } catch (NumberFormatException e) {
                page = 1;
            }
        }
        if (page <= 0) {
            page = 1;
        }
        return page;
    }

    public static void invalidateSession(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session != null) {
            try {
                session.invalidate();
            } catch (IllegalStateException e) {
                // An already invalidated session needs no further cleanup.
            }
        }
    }
}
