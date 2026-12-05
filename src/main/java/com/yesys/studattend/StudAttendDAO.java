package com.yesys.studattend;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.session.SqlSession;
import com.yesys.comm.MyBatisUtil;
import com.yesys.student.StudentDTO;
public class StudAttendDAO {
    private static final String NS="com.yesys.studattend.StudAttendMapper.";
    public List<String> attendanceYears() {
        try (SqlSession session=MyBatisUtil.getSqlSessionFactory().openSession()) { return new ArrayList<>(session.selectList(NS+"attendanceYears")); }
    }
    public List<Map<String,Object>> attendanceForReport(StudentDTO search, String year) {
        try (SqlSession session=MyBatisUtil.getSqlSessionFactory().openSession()) { return session.selectList(NS+"attendanceForReport", Map.of("search",search,"year",year)); }
    }
}