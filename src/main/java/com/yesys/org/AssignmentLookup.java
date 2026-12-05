package com.yesys.org;

import java.util.*;
import org.apache.ibatis.session.SqlSession;

public final class AssignmentLookup {
    private AssignmentLookup() {}
    public static Map<String, List<Map<String, Object>>> load(SqlSession session, List<String> ids) {
        Map<String, List<Map<String, Object>>> result = new HashMap<>();
        if (ids.isEmpty()) return result;
        List<Map<String, Object>> rows = session.selectList("com.yesys.assign.AssignMapper.selectAssignments", ids);
        for (Map<String, Object> row : rows) {
            String personId = Objects.toString(row.get("personId"), "");
            result.computeIfAbsent(personId, key -> new ArrayList<>()).add(row);
        }
        return result;
    }
}