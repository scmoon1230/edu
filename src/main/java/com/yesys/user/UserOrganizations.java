package com.yesys.user;

import java.util.*;
import org.apache.ibatis.session.SqlSession;
import com.yesys.org.OrgDTO;

final class UserOrganizations {
    private UserOrganizations() {}

    static void load(SqlSession session, UserDTO user) {
        UserDTO assignment = session.selectOne("com.yesys.assign.AssignMapper.selectUserOrganization", user.getId());
        if (assignment == null) return;
        user.setOrgId(assignment.getOrgId());
        user.setOrgYear(assignment.getOrgYear());
        LinkedList<OrgDTO> path = new LinkedList<>();
        Set<String> seen = new HashSet<>();
        String id = user.getOrgId();
        while (id != null && !id.isBlank() && !"EDU".equalsIgnoreCase(id) && path.size() < 3 && seen.add(id)) {
            OrgDTO org = session.selectOne("com.yesys.org.OrgMapper.selectOrgByYear", Map.of("id", id, "year", Objects.toString(user.getOrgYear(), "")));
            if (org == null) { org = new OrgDTO(); org.setId(id); org.setNm(id); }
            path.addFirst(org);
            id = org.getParentId();
        }
        user.setOrgPath(path);
    }

    static void update(SqlSession session, UserDTO user) {
        // An omitted field from an older client must preserve the assignment.
        if (user.getOrgId() == null) return;
        UserDTO existing = session.selectOne("com.yesys.assign.AssignMapper.selectUserOrganization", user.getId());
        String previous = existing == null ? "" : Objects.toString(existing.getOrgId(), "");
        if (Objects.equals(previous, user.getOrgId())) return;
        UserAttachments.validateOrganization(session, user.getOrgId());
        String year = existing == null || existing.getOrgYear() == null
            ? String.valueOf(java.time.LocalDate.now(java.time.ZoneId.of("Asia/Seoul")).getYear()) : existing.getOrgYear();
        Map<String, String> values = Map.of("year", year, "orgId", user.getOrgId(), "personId", user.getId());
        if (existing != null) session.delete("com.yesys.assign.AssignMapper.deleteUserOrganization", values);
        session.insert("com.yesys.assign.AssignMapper.insertUserAssignment", values);
    }
}