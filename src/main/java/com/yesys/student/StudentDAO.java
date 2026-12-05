package com.yesys.student;

import java.util.*;
import org.apache.ibatis.session.SqlSession;
import com.yesys.comm.MyBatisUtil;
import com.yesys.attach.AttachMapper;
import com.yesys.org.OrgDTO;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class StudentDAO {
    private static final String NS="com.yesys.student.StudentMapper.";
    public List<Map<String,String>> accessibleOrganizations(String personId) {
        try (SqlSession session=MyBatisUtil.getSqlSessionFactory().openSession()) {
            List<Map<String,Object>> assignments=session.selectList("com.yesys.assign.AssignMapper.selectCurrent", personId);
            List<Map<String,Object>> nodes=session.selectList(NS+"organizationNodes");
            Map<String,List<String>> children=new HashMap<>();
            for (Map<String,Object> node : nodes) {
                String year=Objects.toString(node.get("year"), ""), parent=Objects.toString(node.get("parentId"), ""), id=Objects.toString(node.get("orgId"), "");
                if (!year.isEmpty() && !parent.isEmpty() && !id.isEmpty()) children.computeIfAbsent((year+"|"+parent).toLowerCase(Locale.ROOT), key->new ArrayList<>()).add(id);
            }
            List<Map<String,String>> result=new ArrayList<>();
            Set<String> seen=new HashSet<>();
            ArrayDeque<Map<String,String>> queue=new ArrayDeque<>();
            for (Map<String,Object> assignment : assignments) {
                String year=Objects.toString(assignment.get("year"), ""), id=Objects.toString(assignment.get("orgId"), "");
                if (!year.isEmpty() && !id.isEmpty()) queue.add(Map.of("year",year,"orgId",id));
            }
            while (!queue.isEmpty()) {
                Map<String,String> org=queue.remove();
                String year=org.get("year"), id=org.get("orgId");
                if (!seen.add((year+"|"+id).toLowerCase(Locale.ROOT))) continue;
                result.add(org);
                for (String child : children.getOrDefault((year+"|"+id).toLowerCase(Locale.ROOT),List.of())) queue.add(Map.of("year",year,"orgId",child));
            }
            return result;
        }
    }
    public int count(StudentDTO search) {
        try (SqlSession s=MyBatisUtil.getSqlSessionFactory().openSession()) { return s.selectOne(NS+"count",search); }
    }
    public List<StudentDTO> list(StudentDTO search) {
        try (SqlSession s=MyBatisUtil.getSqlSessionFactory().openSession()) { List<StudentDTO> students=s.selectList(NS+"list",search);
            var assignments=com.yesys.org.AssignmentLookup.load(s,students.stream().map(StudentDTO::getId).toList());
            for(StudentDTO student:students) student.setAssignments(assignments.getOrDefault(student.getId(),List.of()));
            return students; }
    }
    public List<Map<String,Object>> attendance(String id) {
        try (SqlSession session=MyBatisUtil.getSqlSessionFactory().openSession()) {
            return session.selectList(NS+"studentAttendance", id);
        }
    }
    public StudentDTO detail(String id) {
        try (SqlSession s=MyBatisUtil.getSqlSessionFactory().openSession()) {
            StudentDTO item=s.selectOne(NS+"detail",id);
            if(item==null) return null;
            item.setAssignments(com.yesys.org.AssignmentLookup.load(s,List.of(id)).getOrDefault(id,List.of()));
            StudentDTO assignment=s.selectOne("com.yesys.assign.AssignMapper.assignment",id);
            if(assignment!=null) {
                item.setOrgId(assignment.getOrgId()); item.setOrgYear(assignment.getOrgYear());
                LinkedList<OrgDTO> path=new LinkedList<>(); Set<String> seen=new HashSet<>(); String current=item.getOrgId();
                while(current!=null && !current.isBlank() && !"EDU".equalsIgnoreCase(current) && path.size()<3 && seen.add(current)) {
                    OrgDTO org=s.selectOne("com.yesys.org.OrgMapper.selectOrgByYear",Map.of("id",current,"year",Objects.toString(item.getOrgYear(),"")));
                    if(org==null) { org=new OrgDTO();org.setId(current);org.setNm(current); }
                    path.addFirst(org); current=org.getParentId();
                }
                item.setOrgPath(path);
            }
            return item;
        }
    }
    static String nextId(long max) {
        if(max<0 || max>=9999999999L) throw new IllegalArgumentException("학생 ID 발급 범위를 초과했습니다.");
        return String.format(Locale.ROOT,"s%010d",max+1);
    }
    static void validateOrganization(SqlSession s,String id) {
        if(id==null || id.isBlank()) return;
        Set<String> seen=new HashSet<>(); String current=id;
        for(int depth=0;depth<3;depth++) {
            OrgDTO org=s.selectOne("com.yesys.org.OrgMapper.selectOrgDetail",current);
            if(org==null || !"Y".equals(org.getUseYn()) || !"N".equals(org.getDelYn()) || !seen.add(org.getId().toLowerCase(Locale.ROOT))) break;
            if("EDU".equalsIgnoreCase(org.getParentId())) return;
            current=org.getParentId();if(current==null || current.isBlank()) break;
        }
        throw new IllegalArgumentException("EDU 하위의 사용 가능한 소속부서를 선택하세요.");
    }
    static void saveAssignment(SqlSession s,StudentDTO item,boolean create) {
        com.yesys.org.AssignmentManager.save(s,item.getId(),item.getAssignmentYear(),
            item.getAssignmentOrgId(),item.getAssignmentYear()!=null);
    }
    public void save(StudentDTO item,boolean create,boolean delete) {
        try(SqlSession s=MyBatisUtil.getSqlSessionFactory().openSession(false)) {
            // Share the database-wide allocation lock used by user and attachment saves.
            AttachMapper lock=s.getMapper(AttachMapper.class);
            if(!Integer.valueOf(1).equals(lock.acquireIdLock())) throw new IllegalArgumentException("저장이 지연되고 있습니다. 다시 시도하세요.");
            try {
                if(create) { Number max=s.selectOne(NS+"maxNumber");item.setId(nextId(max.longValue())); }
                else {
                    StudentDTO existing=s.selectOne(NS+"detail",item.getId());
                    if(existing==null || "Y".equals(existing.getDelYn())) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
                }
                if(delete) s.update(NS+"delete",item);
                else {
                    if(create) s.insert(NS+"insert",item);else s.update(NS+"update",item);
                    saveAssignment(s,item,create);
                }
                s.commit();
            } catch(RuntimeException error) { s.rollback();throw error; }
            finally { lock.releaseIdLock(); }
        }
    }
}