package com.yesys.user;

import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.yesys.comm.CommUtil;
import com.yesys.comm.MyBatisUtil;
import com.yesys.org.OrgDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.ibatis.session.SqlSession;

@Controller
public class UserOrgController {
    @GetMapping(value = "/user/orgOptions", produces = "application/json")
    public ResponseEntity<?> options(@RequestParam("parentId") String parentId, HttpServletRequest req) {
        if (CommUtil.getLoginUser(req) == null)
            return ResponseEntity.status(401).body(Map.of("message", "로그인 후 다시 시도하세요."));
        return queryOptions(parentId);
    }

    @GetMapping(value = "/user/apply/orgOptions", produces = "application/json")
    public ResponseEntity<?> applicationOptions(@RequestParam("parentId") String parentId) {
        if (parentId == null || parentId.isBlank() || parentId.length() > 50)
            return ResponseEntity.badRequest().body(Map.of("message", "상위 부서를 확인하세요."));
        if (!"EDU".equals(parentId)) {
            try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
                UserAttachments.validateOrganization(session, parentId);
            } catch (IllegalArgumentException error) {
                return ResponseEntity.badRequest().body(Map.of("message", error.getMessage()));
            }
        }
        return queryOptions(parentId);
    }

    @GetMapping(value = "/user/orgTree", produces = "application/json")
    public ResponseEntity<?> tree(@RequestParam(value="year", required=false) String year, HttpServletRequest req) {
        if (CommUtil.getLoginUser(req) == null) return ResponseEntity.status(401).build();
        return queryTree(year);
    }

    @GetMapping(value = "/user/apply/orgTree", produces = "application/json")
    public ResponseEntity<?> applicationTree(@RequestParam(value="year", required=false) String year) {
        return queryTree(year);
    }

    private ResponseEntity<?> queryTree(String year) {
        String current = String.valueOf(java.time.LocalDate.now(java.time.ZoneId.of("Asia/Seoul")).getYear());
        String selected = year == null || year.isBlank() ? current : year;
        if (selected.length() > 50) return ResponseEntity.badRequest().build();
        try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
            List<String> years = session.selectList("com.yesys.org.OrgMapper.treeYears");
            List<OrgDTO> nodes = session.selectList("com.yesys.org.OrgMapper.treeNodes", selected);
            return ResponseEntity.ok(Map.of("year", selected, "currentYear", current, "years", years, "nodes", nodes));
        }
    }
    private ResponseEntity<?> queryOptions(String parentId) {
        if (parentId.isBlank() || parentId.length() > 50)
            return ResponseEntity.badRequest().body(Map.of("message", "상위 부서를 확인하세요."));
        try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
            List<OrgDTO> options = session.selectList("com.yesys.org.OrgMapper.selectOrgOptions", parentId);
            return ResponseEntity.ok(options.stream().map(org -> Map.of("id", org.getId(), "nm", org.getNm() == null ? org.getId() : org.getNm())).toList());
        }
    }
}