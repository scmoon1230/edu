package com.yesys.login;

import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import com.yesys.comm.CommUtil;
import com.yesys.connect.ConnectDAO;
import com.yesys.connect.ConnectDTO;
import com.yesys.user.UserDAO;
import com.yesys.user.UserDTO;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
public class LoginController {
	private static final Logger logger = LogManager.getLogger(LoginController.class);

	private final ConnectDAO connectDAO = new ConnectDAO();
	private final UserDAO userDAO = new UserDAO();

	@RequestMapping(value = "/login", method = RequestMethod.GET)
	public String loginForm(HttpServletRequest req, Model model) {
		CommUtil.invalidateSession(req);

		String contextSubPath = req.getParameter("t");
		contextSubPath = "m".equals(contextSubPath) ? "m" : "w";

		logger.info("contextSubPath=> {}", contextSubPath);
		model.addAttribute("contextSubPath", contextSubPath);

		return contextSubPath+"/login/login";
	}

	@RequestMapping(value = "/login", method = RequestMethod.POST)
	public String login(HttpServletRequest req, Model model) {
        logger.info("login()");

        Map<String, String[]> paramMap = req.getParameterMap();
        StringBuilder params = new StringBuilder();
        for (Map.Entry<String, String[]> entry : paramMap.entrySet()) {
            if (params.length() > 0) { params.append("&"); }
            params.append(entry.getKey()).append("=").append("loginPw".equals(entry.getKey()) ? "[REDACTED]" : String.join(",", entry.getValue()));
        }
        if (params.length() != 0) { logger.info("params=> {}", params); }

		String loginId = req.getParameter("loginId");
		String loginPw = req.getParameter("loginPw");
		String contextSubPath = "m".equals(req.getParameter("contextSubPath")) ? "m" : "w";

		UserDTO user = userDAO.getByLoginId(loginId);
        logger.info("login(), user found = {}", user != null);

		if (user != null && loginPw != null && loginPw.equalsIgnoreCase(user.getLoginPw())) {
            if (!"Y".equals(user.getApproveYn())) {
                model.addAttribute("errorMessage", "관리자에게 사용승인을 요청하세요.");
                model.addAttribute("contextSubPath", contextSubPath);
                return contextSubPath + "/login/login";
            }

			user.setContextSubPath(contextSubPath); // 로그인 후 사용자의 contextPath를 구분하기 위해 추가

    		ConnectDTO connect = new ConnectDTO();
    		connect.setTypeCd(user.getContextSubPath());
    		connect.setPath("/login");
    		connect.setUserId(user.getId());
    		connectDAO.insert(connect, user.getLoginId());

			HttpSession session = req.getSession();
			session.setAttribute("loginUser", user);

			String rtnUrl = "redirect:/attend/list";
			if (!"TE".equals(user.getRankCd())) rtnUrl = "redirect:/board/list";
	        logger.info("login(), rtnUrl = {}",rtnUrl);

            return rtnUrl;
		}

		model.addAttribute("errorMessage", "아이디 또는 패스워드가 일치하지 않습니다.");
		model.addAttribute("contextSubPath", contextSubPath);
        return contextSubPath+"/login/login";
	}
}