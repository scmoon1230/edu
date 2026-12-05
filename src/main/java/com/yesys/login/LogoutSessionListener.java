package com.yesys.login;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.yesys.connect.ConnectDAO;
import com.yesys.connect.ConnectDTO;
import com.yesys.user.UserDTO;

import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;

/** Records logout for both explicit invalidation and inactive session expiry. */
public class LogoutSessionListener implements HttpSessionListener {
    private static final Logger logger = LogManager.getLogger(LogoutSessionListener.class);
    private final ConnectDAO connectDAO;

    public LogoutSessionListener() {
        this(new ConnectDAO());
    }

    LogoutSessionListener(ConnectDAO connectDAO) {
        this.connectDAO = connectDAO;
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent event) {
        Object attribute = event.getSession().getAttribute("loginUser");
        if (!(attribute instanceof UserDTO)) {
            return;
        }
        UserDTO user = (UserDTO) attribute;
        ConnectDTO connect = new ConnectDTO();
        connect.setTypeCd(user.getContextSubPath());
        connect.setPath("/logout");
        connect.setUserId(user.getId());
        try {
            connectDAO.insert(connect, user.getLoginId());
            logger.info("logout: session ended, userId={}", user.getId());
        } catch (RuntimeException e) {
            // Audit storage failure must not prevent the session from ending.
            logger.error("Failed to record logout for ended session, userId={}", user.getId(), e);
        }
    }
}
