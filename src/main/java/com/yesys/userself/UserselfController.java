package com.yesys.userself;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import org.apache.ibatis.session.SqlSession;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import com.yesys.comm.CommUtil;
import com.yesys.comm.MyBatisUtil;
import com.yesys.comm.SaveResponse;
import com.yesys.user.UserCache;
import com.yesys.user.UserDAO;
import com.yesys.user.UserDTO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Controller
public class UserselfController {
    private static final String TOKEN="userselfCsrfToken";
    private final UserDAO users=new UserDAO();
    @GetMapping("/userself/update")
    public String form(HttpServletRequest req, HttpServletResponse response, Model model) {
        response.setHeader("Cache-Control", "no-store");
        UserDTO login=CommUtil.getLoginUser(req);
        if(login==null) return "redirect:/login";
        UserDTO user=users.getDetail(login.getId());
        if(user==null || !"Y".equals(user.getUseYn()) || !"N".equals(user.getDelYn())) {
            CommUtil.invalidateSession(req); return "redirect:/login";
        }
        HttpSession session=req.getSession(false);
        if(!(session.getAttribute(TOKEN) instanceof String)) session.setAttribute(TOKEN, UUID.randomUUID().toString());
        model.addAttribute("userself", user);
        model.addAttribute("userselfToken", session.getAttribute(TOKEN));
        model.addAttribute("userselfHome", "TE".equals(login.getRankCd()) ? "/attend/list" : "/board/list");
        return ("m".equals(login.getContextSubPath()) ? "m" : "w")+"/userself/update";
    }
    @PostMapping(value="/userself/doUpdate", produces="application/json")
    public ResponseEntity<Map<String,Object>> update(HttpServletRequest req, HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-store");
        UserDTO login=CommUtil.getLoginUser(req);
        if(login==null) return SaveResponse.unauthorized();
        Object token=req.getSession(false).getAttribute(TOKEN);
        if(!(token instanceof String) || !token.equals(req.getParameter("userselfToken")))
            return ResponseEntity.status(403).body(Map.of("message", "화면을 새로고침한 후 다시 저장하세요."));
        String password=Objects.toString(req.getParameter("loginPw"), "");
        String phone=Objects.toString(req.getParameter("phone"), "").trim();
        if(password.codePointCount(0,password.length())>50 || phone.codePointCount(0,phone.length())>50)
            return ResponseEntity.badRequest().body(Map.of("message", "비밀번호와 전화번호는 각각 50자 이내로 입력하세요."));
        if(!password.isEmpty() && password.isBlank())
            return ResponseEntity.badRequest().body(Map.of("message", "비밀번호를 공백만으로 설정할 수 없습니다."));
        Map<String,String> values=new HashMap<>();
        values.put("id",login.getId()); values.put("phone",phone); values.put("loginPw",password);
        try(SqlSession session=MyBatisUtil.getSqlSessionFactory().openSession(true)) {
            if(session.update("com.yesys.user.UserMapper.updateSelf", values)!=1) {
                CommUtil.invalidateSession(req); return SaveResponse.unauthorized();
            }
        }
        login.setPhone(phone); login.setLoginPw(null); UserCache.refresh();
        return SaveResponse.success(req, "/userself/update?saved=Y");
    }
}