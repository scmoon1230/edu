package com.yesys.org;

import java.util.*;
import org.apache.ibatis.session.SqlSession;

public final class AssignmentManager {
    private static final String NS = "com.yesys.assign.AssignMapper.";
    private AssignmentManager() {}
    private record Key(String year, String orgId) {}

    public static void save(SqlSession session, String personId, String[] years, String[] ids, boolean submitted) {
        if (!submitted) return;
        if (years == null) years = new String[0];
        if (ids == null) ids = new String[0];
        if (years.length != ids.length || years.length > 1000)
            throw new IllegalArgumentException("부서 선택을 확인하세요.");

        Set<Key> current = new HashSet<>();
        List<Map<String, Object>> rows = session.selectList(NS + "selectCurrent", personId);
        for (Map<String, Object> row : rows) {
            String year = (String) row.get("year"), id = (String) row.get("orgId");
            if (year != null && id != null && !year.isBlank() && !id.isBlank())
                current.add(new Key(year, id));
        }

        Set<Key> selected = new LinkedHashSet<>();
        for (int i = 0; i < years.length; i++) {
            String year = years[i], id = ids[i];
            if (year == null || year.isBlank() || year.length() > 50 || id == null || id.isBlank() || id.length() > 50)
                throw new IllegalArgumentException("부서 선택을 확인하세요.");
            Key key = new Key(year, id);
            if (!selected.add(key)) throw new IllegalArgumentException("동일한 부서를 중복 선택할 수 없습니다.");
            if (!current.contains(key)) {
                OrgDTO org = session.selectOne("com.yesys.org.OrgMapper.selectOrgByYear", Map.of("id", id, "year", year));
                if (org == null || !"Y".equals(org.getUseYn()) || !"N".equals(org.getDelYn()))
                    throw new IllegalArgumentException("사용 가능한 부서를 선택하세요.");
            }
        }
        for (Key key : current) if (!selected.contains(key))
            session.delete(NS + "deleteOne", Map.of("personId", personId, "year", key.year(), "orgId", key.orgId()));
        for (Key key : selected) if (!current.contains(key))
            session.insert(NS + "insertOne", Map.of("personId", personId, "year", key.year(), "orgId", key.orgId()));
    }
}