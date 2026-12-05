package com.yesys.attach;

import java.sql.SQLException;
import org.apache.ibatis.session.SqlSession;

/** Menu callbacks share the attachment transaction; never commit the session here. */
public interface AttachTarget {
    /** Lock an existing owner row and check write access; do nothing for inserts. */
    void lockForUpdate(SqlSession session) throws SQLException;
    void save(SqlSession session) throws SQLException;
    String parentTable();
    /** Read after save so generated primary keys are available. */
    String parentId();
}