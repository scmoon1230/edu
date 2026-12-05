package com.yesys.comm;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import com.yesys.user.UserDTO;
import jakarta.servlet.http.HttpServletRequest;

@Controller
public class ScreenModeController {
    private static final Set<String> KEYS = Set.of("id", "grp", "cd", "page", "orderBy");

    @PostMapping("/screenMode")
    public String switchMode(HttpServletRequest req) {
        UserDTO user = CommUtil.getLoginUser(req);
        if (user == null) return "redirect:/login";
        String mode = req.getParameter("screenMode");
        if (!"m".equals(mode) && !"w".equals(mode)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid screen mode");
        }
        String path = req.getParameter("returnPath");
        String prefix = req.getContextPath();
        if (path != null && !prefix.isEmpty() && path.startsWith(prefix + "/")) {
            path = path.substring(prefix.length());
        }
        if (path != null) path = path.replaceAll("/doWrite$", "/write").replaceAll("/doUpdate$", "/update");
        if (path == null || !path.matches("/(board|code|prprt|org|connect|student|user)/(list|detail|write|update)")) {
            path = "/board/list";
        }
        StringBuilder query = new StringBuilder();
        for (Map.Entry<String, String[]> entry : req.getParameterMap().entrySet()) {
            if (!entry.getKey().startsWith("return.")) continue;
            String name = entry.getKey().substring(7);
            if (!KEYS.contains(name) && !name.matches("search[A-Za-z0-9]+")) continue;
            for (String value : entry.getValue()) {
                query.append(query.length() == 0 ? '?' : '&');
                query.append(URLEncoder.encode(name, StandardCharsets.UTF_8)).append('=');
                query.append(URLEncoder.encode(value, StandardCharsets.UTF_8));
            }
        }
        user.setContextSubPath(mode);
        req.getSession().setAttribute("loginUser", user);
        return "redirect:" + path + query;
    }
}