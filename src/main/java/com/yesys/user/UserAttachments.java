package com.yesys.user;

import java.sql.*;
import java.util.Objects;
import org.apache.ibatis.session.SqlSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import com.yesys.attach.*;
import com.yesys.user.UserDTO;
import jakarta.servlet.http.HttpServletRequest;

@Component
public class UserAttachments implements AttachOwner {
    public String menu() { return "user"; }

    public String parentTable() { return "user"; }
    public String parentId(String key, String subKey, HttpServletRequest request) {
        if (key == null || key.isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);



        UserDTO row = new UserDAO().getDetail(key);
        if (row == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return row.getId();
    }

    // Validate the selected organization and every ancestor in the same save transaction.
    static void validateOrganization(SqlSession session, String id) {
        if (id == null || id.isBlank()) return;
        if (id.length() > 50) throw new IllegalArgumentException("소속부서를 확인하세요.");
        String current = id;
        java.util.Set<String> visited = new java.util.HashSet<>();
        for (int depth = 0; depth < 3; depth++) {
            com.yesys.org.OrgDTO org = session.selectOne("com.yesys.org.OrgMapper.selectOrgDetail", current);
            if (org == null || !"Y".equals(org.getUseYn()) || !"N".equals(org.getDelYn())
                    || !visited.add(org.getId().toLowerCase(java.util.Locale.ROOT))) break;
            if ("EDU".equalsIgnoreCase(org.getParentId())) return;
            current = org.getParentId();
            if (current == null || current.isBlank()) break;
        }
        throw new IllegalArgumentException("교육부 하위의 사용 가능한 소속부서를 선택하세요.");
    }
    public static AttachTarget target(UserDTO item, UserDTO user, boolean create) {
        return new AttachTarget() {
            public void lockForUpdate(SqlSession session) throws SQLException {
                if (create) {
                    item.setId(UserIds.next(session));
                    return;
                }
                try (PreparedStatement statement = session.getConnection().prepareStatement(
                    "SELECT reg_user_id FROM user WHERE id=? FOR UPDATE")) {
                    statement.setString(1, item.getId());

                    try (ResultSet row = statement.executeQuery()) {
                        if (!row.next()) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
                        if (!Objects.equals(user.getLoginId(), row.getString(1)) &&
                            !"ADMIN".equals(user.getRoleCd()) && !"MANAGER".equals(user.getRoleCd()))
                            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
                        return;
                    }
                }
            }

            public String parentTable() { return "user"; }
            public String parentId() { return item.getId(); }
            public void save(SqlSession session) {
                
                if (create) session.getMapper(UserMapper.class).insertUser(item);
                else session.getMapper(UserMapper.class).updateUser(item);
                com.yesys.org.AssignmentManager.save(session, item.getId(), item.getAssignmentYear(),
                    item.getAssignmentOrgId(), item.getAssignmentYear() != null);
            }
        };
    }
}
