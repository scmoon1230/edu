package com.yesys.comm;


import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import com.yesys.user.UserDAO;
import com.yesys.user.UserDTO;
import jakarta.servlet.http.HttpServletRequest;

@RestController
public class PagePreferenceController {
    @PostMapping("/pagePreference")
    public void save(@RequestParam("size") int size, HttpServletRequest request) {
        UserDTO user = CommUtil.getLoginUser(request);
        String mode = user.getContextSubPath();
        java.util.List<Integer> allowed = com.yesys.prprt.PrprtCache.getRecordPerPageOptions(mode);
        if (!allowed.contains(size)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        new UserDAO().updatePagePreference(user.getId(), mode, size);
    }
}