package com.yesys.user;

import java.util.List;
import org.apache.ibatis.session.SqlSession;
import com.yesys.comm.MyBatisUtil;

public class UserDAO {
    public Integer getPagePreference(String id, String mode) {
        try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
            return session.getMapper(UserMapper.class).selectPagePreference(id, mode);
        }
    }
    public void updatePagePreference(String id, String mode, int size) {
        try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession(true)) {
            session.getMapper(UserMapper.class).updatePagePreference(id, mode, size);
        }
    }

	// 개수
	public int getCount(UserDTO search) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
			return session.getMapper(UserMapper.class).selectUserCount(search);
		}
	}

	// 목록
	public List<UserDTO> getList(UserDTO page) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
			List<UserDTO> users = session.getMapper(UserMapper.class).selectUserList(page);
            var assignments = com.yesys.org.AssignmentLookup.load(session, users.stream().map(UserDTO::getId).toList());
            for (UserDTO user : users) user.setAssignments(assignments.getOrDefault(user.getId(), java.util.List.of()));
            return users;
		}
	}

	// 상세
	public UserDTO getDetail(String id) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
			UserDTO user = session.getMapper(UserMapper.class).selectUserDetail(id);
            if (user != null) {
                UserOrganizations.load(session, user);
                user.setAssignments(com.yesys.org.AssignmentLookup.load(session, java.util.List.of(id)).getOrDefault(id, java.util.List.of()));
            }
            return user;
		}
	}

    public UserDTO getByLoginId(String loginId) {
        try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
            return session.getMapper(UserMapper.class).selectUserByLoginId(loginId);
        }
    }
	// 등록
	public void insert(UserDTO user) {
        try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession(false)) {
            com.yesys.attach.AttachMapper lock = session.getMapper(com.yesys.attach.AttachMapper.class);
            if (!Integer.valueOf(1).equals(lock.acquireIdLock()))
                throw new IllegalArgumentException("교사 등록이 지연되고 있습니다. 다시 시도하세요.");
            try {
                user.setId(UserIds.next(session));
                session.getMapper(UserMapper.class).insertUser(user);
                session.commit();
            } catch (RuntimeException error) {
                session.rollback();
                throw error;
            } finally {
                lock.releaseIdLock();
            }
        }
	}

	// 수정
	public void update(UserDTO user) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession(true)) {
			session.getMapper(UserMapper.class).updateUser(user);
		}
	}

	// 삭제
	public void delete(String id) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession(true)) {
			session.getMapper(UserMapper.class).deleteUser(id);
		}
	}
}