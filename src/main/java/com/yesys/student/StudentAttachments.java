package com.yesys.student;

import com.yesys.attach.AttachOwner;
import com.yesys.attach.AttachTarget;
import com.yesys.comm.CommUtil;
import org.apache.ibatis.session.SqlSession;
import org.springframework.stereotype.Component;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import jakarta.servlet.http.HttpServletRequest;
import java.sql.*;

@Component
public class StudentAttachments implements AttachOwner {
    private static final String NS="com.yesys.student.StudentMapper.";
    public String menu() { return "student"; }
    public String parentTable() { return "student"; }
    public String parentId(String key,String subKey,HttpServletRequest request) {
        var user=CommUtil.getLoginUser(request);
        if(user==null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        if(!"ADMIN".equals(user.getRoleCd()) && !"MANAGER".equals(user.getRoleCd()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        if(key==null || key.isBlank() || key.length()>50) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        StudentDTO item=new StudentDAO().detail(key);
        if(item==null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return item.getId();
    }
    public static AttachTarget target(StudentDTO item,boolean create) {
        return new AttachTarget() {
            public void lockForUpdate(SqlSession session) throws SQLException {
                if(create) {
                    Number max=session.selectOne(NS+"maxNumber");
                    item.setId(StudentDAO.nextId(max.longValue()));
                    return;
                }
                try(PreparedStatement statement=session.getConnection().prepareStatement(
                    "SELECT id FROM student WHERE id=? AND del_yn='N' FOR UPDATE")) {
                    statement.setString(1,item.getId());
                    try(ResultSet row=statement.executeQuery()) {
                        if(!row.next()) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
                        return;
                    }
                }
            }
            public String parentTable() { return "student"; }
            public String parentId() { return item.getId(); }
            public void save(SqlSession session) {
                
                if(create) session.insert(NS+"insert",item);
                else session.update(NS+"update",item);
                StudentDAO.saveAssignment(session,item,create);
            }
        };
    }
}