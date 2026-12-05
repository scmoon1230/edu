package com.yesys.assign;

import java.util.List;
import java.util.Map;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.ibatis.session.SqlSession;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.yesys.comm.CommUtil;
import com.yesys.comm.MyBatisUtil;
import com.yesys.org.OrgDTO;
import com.yesys.user.UserDTO;

@Controller
public class AssignController {
    @GetMapping("/assign/list")
    public String list(HttpServletRequest request) {
        UserDTO user = CommUtil.getLoginUser(request);
        return user.getContextSubPath() + "/assign/list";
    }

    @GetMapping(value="/assign/members", produces="application/json")
    public ResponseEntity<?> members(@RequestParam("year") String year, @RequestParam("orgId") String orgId) {
        if (year.isBlank() || year.length() > 50 || orgId.isBlank() || orgId.length() > 50)
            return ResponseEntity.badRequest().build();
        try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
            Map<String,String> params = Map.of("year", year, "orgId", orgId);
            OrgDTO org = session.selectOne("com.yesys.org.OrgMapper.selectOrgByYear", Map.of("year", year, "id", orgId));
            if (org == null || !"Y".equals(org.getUseYn()) || !"N".equals(org.getDelYn()))
                return ResponseEntity.notFound().build();
            List<Map<String,Object>> users = session.selectList("com.yesys.assign.AssignMapper.assignUsers", params);
            List<Map<String,Object>> students = session.selectList("com.yesys.assign.AssignMapper.assignStudents", params);
            return ResponseEntity.ok(Map.of("users", users, "students", students));
        }
    }
}