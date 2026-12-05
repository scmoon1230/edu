package com.yesys.comm;

import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import com.yesys.code.CodeCache;
import com.yesys.connect.ConnectDAO;
import com.yesys.connect.ConnectDTO;
import com.yesys.user.UserCache;
import com.yesys.user.UserDTO;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class LoginCheckFilter implements HandlerInterceptor {
    private static final Logger logger = LogManager.getLogger(LoginCheckFilter.class);

	private final ConnectDAO connectDAO = new ConnectDAO();

    private static final String[] PUBLIC_PATHS = {
        "/login",
        "/logout",
        "/css/",
        "/js/",
        "/image/",
        "/favicon.ico"
    };

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse response, Object handler) throws Exception {
        String requestURI = req.getRequestURI();
        String contextPath = req.getContextPath();
        String path = requestURI.substring(contextPath.length());
        logger.info("path=> {}", path);

        Map<String, String[]> paramMap = req.getParameterMap();
        StringBuilder params = new StringBuilder();
        for (Map.Entry<String, String[]> entry : paramMap.entrySet()) {
            if (params.length() > 0) { params.append("&"); }
            params.append(entry.getKey()).append("=").append(path.startsWith("/userself/") ? "[REDACTED]" : String.join(",", entry.getValue()));
        }
        if (params.length() != 0) { logger.info("params=> {}", params); }

        if (isPublicPath(path)) {
            return true;
        }

        if (CommUtil.isLoggedIn(req)) {
    		UserDTO loginUser = CommUtil.getLoginUser(req);
    		if (path.startsWith("/prprt/") && !"ADMIN".equals(loginUser.getRoleCd()) && !"MANAGER".equals(loginUser.getRoleCd())) {
                response.sendError(403);
                return false;
            }
    		String urlPath = path + "?" + params;
            logger.info("userId=> {}, urlPath=> {}", loginUser.getId(), urlPath);

            if  (!urlPath.startsWith("/connect")) {
        		ConnectDTO connect = new ConnectDTO();
        		connect.setTypeCd(loginUser.getContextSubPath());
        		connect.setPath(urlPath);
        		connect.setUserId(loginUser.getId());
        		connectDAO.insert(connect, loginUser.getLoginId());
            }

            return true;
        }

        response.sendRedirect(contextPath + "/login");
        return false;
    }

    @Override
    public void postHandle(HttpServletRequest req, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
        if (modelAndView != null && modelAndView.getViewName() != null && !modelAndView.getViewName().startsWith("redirect:")) {
            modelAndView.addObject("globalCodeList", CodeCache.getCodeList());
            modelAndView.addObject("globalCodeGrpList", CodeCache.getCodeGrpList());
            modelAndView.addObject("globalUserList", UserCache.getUserList());
            modelAndView.addObject("globalPrprtList", com.yesys.prprt.PrprtCache.getPrprtList());
            String view = modelAndView.getViewName();
            if (view.matches("[wm]/[^/]+/list")) {
                UserDTO user = CommUtil.getLoginUser(req);
                modelAndView.addObject("recordPerPageOptions", com.yesys.prprt.PrprtCache.getRecordPerPageOptions(user.getContextSubPath()));
                Integer saved = new com.yesys.user.UserDAO().getPagePreference(user.getId(), user.getContextSubPath());
                modelAndView.addObject("listRecordPerPage", new PageDTO(1, 0, user.getContextSubPath(), saved == null ? 0 : saved).getRecordPerPage());
            }
            if (view.matches("w/(board|user|code|connect)/list")) {
                String menu = view.split("/")[1];
                modelAndView.addObject("menuAttachmentSummary",
                    new com.yesys.attach.AttachService().menuSummary(menu));
            }
        }
    }

    private boolean isPublicPath(String path) {
        if (path == null || path.isBlank()) {
            return true;
        }
        if ("/".equals(path)) {
            return true;
        }

        for (String publicPath : PUBLIC_PATHS) {
            if (path.equals(publicPath) || path.startsWith(publicPath)) {
                return true;
            }
        }

        return false;
    }
}