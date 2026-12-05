package com.yesys.board;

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
public class BoardAttachments implements AttachOwner {
    public String menu() { return "board"; }

    public String parentTable() { return "board"; }
    public String parentId(String key, String subKey, HttpServletRequest request) {
        if (key == null || key.isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        
        

        BoardDTO row = new BoardDAO().getDetail(key);
        if (row == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return row.getId();
    }

    public static AttachTarget target(BoardDTO board, UserDTO user, boolean create) {
        return new AttachTarget() {
            public void lockForUpdate(SqlSession session) throws SQLException {
                if (create) return;
                try (PreparedStatement statement = session.getConnection().prepareStatement(
                    "SELECT reg_user_id FROM board WHERE id=? FOR UPDATE")) {
                    statement.setString(1, board.getId());

                    try (ResultSet row = statement.executeQuery()) {
                        if (!row.next()) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
                        if (!Objects.equals(user.getLoginId(), row.getString(1)) &&
                            !"ADMIN".equals(user.getRoleCd()) && !"MANAGER".equals(user.getRoleCd()))
                            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
                        return;
                    }
                }
            }

            public String parentTable() { return "board"; }
            public String parentId() { return board.getId(); }
            public void save(SqlSession session) {
                
                if (create) session.getMapper(BoardMapper.class).insertBoard(board);
                else session.getMapper(BoardMapper.class).updateBoard(board);
            }
        };
    }
}
