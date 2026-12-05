package com.yesys.user;

import java.sql.*;
import org.apache.ibatis.session.SqlSession;
import com.yesys.attach.AttachTarget;

/** The shared attachment service supplies the transaction and ID allocation lock. */
public final class UserApplicationStore {
    private UserApplicationStore() {}
    public static final class DuplicateLoginId extends IllegalArgumentException {
        public DuplicateLoginId() { super("이미 사용 중인 로그인 아이디입니다."); }
    }
    public static AttachTarget target(UserDTO user) {
        return new AttachTarget() {
            public void lockForUpdate(SqlSession session) throws SQLException {
                try (PreparedStatement statement = session.getConnection().prepareStatement(
                        "SELECT 1 FROM user WHERE login_id=? LIMIT 1")) {
                    statement.setString(1, user.getLoginId());
                    try (ResultSet result = statement.executeQuery()) {
                        if (result.next()) throw new DuplicateLoginId();
                    }
                }

                user.setId(UserIds.next(session));
                user.setRegUserId(user.getId());
                return;
            }
            public String parentTable() { return "user"; }
            public String parentId() { return user.getId(); }
            public void save(SqlSession session) throws SQLException {
                String sql = "INSERT INTO user (id,login_id,login_pw,nm,birth,gender,phone,rank_cd,role_cd,type_cd,"
                    + "comment,use_yn,del_yn,approve_yn,REG_USER_ID,REG_DATE) "
                    + "VALUES (?,?,?,?,?,?,?,?,?,NULLIF(?,''),?,?,'N','N',?,DATE_FORMAT(NOW(),'%Y%m%d%H%i%s'))";
                try (PreparedStatement statement = session.getConnection().prepareStatement(sql)) {
                    String[] values = {user.getId(), user.getLoginId(), user.getLoginPw(), user.getNm(),
                        user.getBirth(), user.getGender(), user.getPhone(), user.getRankCd(), user.getRoleCd(), user.getTypeCd(),
                        user.getComment(), user.getUseYn(), user.getRegUserId()};
                    for (int index = 0; index < values.length; index++) statement.setString(index + 1, values[index]);
                    if (statement.executeUpdate() != 1) throw new SQLException("Unexpected application insert count");
                    com.yesys.org.AssignmentManager.save(session, user.getId(), user.getAssignmentYear(),
                        user.getAssignmentOrgId(), user.getAssignmentYear() != null);
                    
                }
            }
        };
    }
}
