package com.yesys.user;

import java.util.*;
import jakarta.servlet.http.*;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.*;
import com.yesys.attach.AttachService;

@Controller
public class UserApplicationController {
    private static final String TOKEN = UserApplicationController.class.getName() + ".token";
    private final UserDAO users = new UserDAO();
    private final AttachService attachments = new AttachService();

    @InitBinder("applicationForm")
    public void bind(WebDataBinder binder) {
        binder.setAllowedFields("loginId", "loginPw", "nm", "birth", "gender", "phone", 
            "rankCd", "comment", "useYn");
    }

    @GetMapping("/user/apply")
    public String form(HttpServletRequest request, Model model) {
        HttpSession session = request.getSession();
        synchronized (session) {
            if (session.getAttribute(TOKEN) == null) session.setAttribute(TOKEN, UUID.randomUUID().toString());
            model.addAttribute("applicationToken", session.getAttribute(TOKEN));
        }
        model.addAttribute("applicationMode", mode(request.getParameter("t")));
        return mode(request.getParameter("t")) + "/user/apply";
    }

    @GetMapping("/user/apply/checkIdUnique")
    public ResponseEntity<Map<String, Boolean>> unique(@RequestParam("loginId") String loginId) {
        String id = loginId.trim();
        boolean unique = !id.isEmpty() && id.codePointCount(0, id.length()) <= 50
            && users.getByLoginId(id) == null;
        return ResponseEntity.ok(Map.of("isUnique", unique));
    }

    @PostMapping(value = "/user/doApply", produces = "application/json")
    public ResponseEntity<Map<String, String>> save(@ModelAttribute("applicationForm") UserDTO user,
            HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        String token = request.getParameter("applicationToken");
        if (session == null || token == null || !token.equals(session.getAttribute(TOKEN)))
            return ResponseEntity.status(403).body(Map.of("message", "화면을 새로고침한 후 다시 신청하세요."));
        String[] years = request.getParameterValues("assignmentYear");
        String[] orgIds = request.getParameterValues("assignmentOrgId");
        if (years == null || orgIds == null || years.length == 0 || orgIds.length == 0
                || years[0] == null || years[0].isBlank() || orgIds[0] == null || orgIds[0].isBlank())
            return ResponseEntity.badRequest().body(Map.of("message", "소속부서를 선택하세요."));
        if ((years == null) != (orgIds == null) || (years != null && (years.length != 1 || orgIds.length != 1)))
            return ResponseEntity.badRequest().body(Map.of("message", "부서는 한 개만 선택할 수 있습니다."));
        user.setAssignmentYear(years);
        user.setAssignmentOrgId(orgIds);
        user.setRoleCd("USER");
        user.setTypeCd("USER");
        String error = validate(user);
        if (error != null) return ResponseEntity.badRequest().body(Map.of("message", error));
        // The save transaction allocates the sequential user ID.
        if (user.getTypeCd() != null) user.setTypeCd(user.getTypeCd().trim());
        user.setLoginId(user.getLoginId().trim());

        user.setDelYn("N");
        user.setApproveYn("N");
        user.setUseYn(Objects.toString(user.getUseYn(), "Y"));
        List<MultipartFile> files = request instanceof MultipartHttpServletRequest multipart
            ? multipart.getFiles("files") : Collections.emptyList();
        if (files.stream().anyMatch(file -> file.getSize() > 20L * 1024 * 1024)
                || files.stream().mapToLong(MultipartFile::getSize).sum() > 95L * 1024 * 1024)
            return ResponseEntity.badRequest().body(Map.of("message", "파일당 20MB, 전체 95MB 이하로 첨부하세요."));
        try {
            attachments.save(UserApplicationStore.target(user), files, Collections.emptyList(), user::getId);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(e instanceof UserApplicationStore.DuplicateLoginId ? 409 : 400)
                .body(Map.of("message", Objects.toString(e.getMessage(), "입력 내용을 확인하세요.")));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("message", "등록신청을 저장하지 못했습니다. 잠시 후 다시 시도하세요."));
        }
        UserCache.refresh();
        return ResponseEntity.ok(Map.of("redirectUrl", request.getContextPath() + "/login?t=" + mode(request.getParameter("t"))));
    }

    static String mode(String value) { return "m".equals(value) ? "m" : "w"; }

    static String validate(UserDTO user) {
        if (blank(user.getLoginId())) return "로그인 아이디를 입력하세요.";
        if (blank(user.getLoginPw())) return "로그인 패스워드를 입력하세요.";
        if (blank(user.getNm())) return "이름을 입력하세요.";
        for (String value : new String[] {user.getLoginId(), user.getLoginPw(), user.getNm(),
                user.getBirth(), user.getPhone(), user.getRankCd(), user.getRoleCd(), user.getTypeCd()}) {
            if (value != null && value.codePointCount(0, value.length()) > 50)
                return "입력 항목은 각각 50자 이내로 입력하세요.";
        }
        if (user.getGender() != null && user.getGender().codePointCount(0, user.getGender().length()) > 8) return "성별은 8자 이내로 입력하세요.";
        if (user.getUseYn() != null && !Set.of("Y", "N").contains(user.getUseYn()))
            return "사용여부는 Y 또는 N이어야 합니다.";
        if (user.getComment() != null && user.getComment().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 65535)
            return "특이사항이 너무 깁니다.";
        return null;
    }
    private static boolean blank(String value) { return value == null || value.isBlank(); }
}
