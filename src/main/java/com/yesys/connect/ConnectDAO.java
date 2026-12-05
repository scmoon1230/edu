package com.yesys.connect;

import java.util.List;
import java.sql.SQLException;
import org.apache.ibatis.exceptions.PersistenceException;
import org.apache.ibatis.session.SqlSession;
import com.yesys.comm.MyBatisUtil;

public class ConnectDAO {

	// 개수
	public int getCount(ConnectDTO search) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
			return session.getMapper(ConnectMapper.class).selectConnectCount(search);
		}
	}

	// 목록
	public List<ConnectDTO> getList(ConnectDTO page) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
			return session.getMapper(ConnectMapper.class).selectConnectList(page);
		}
	}

	// 상세
	public ConnectDTO getDetail(ConnectDTO key) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
			return session.getMapper(ConnectMapper.class).selectConnectDetail(key);
		}
	}

	// 등록
	public void insert(ConnectDTO connect, String loginId) {
		if ("sys".equals(loginId) || "mngr".equals(loginId)) {
			return;
		}
		if ( connect.getPath().indexOf("/attach/") != -1 ) {	// 첨부파일 조회일 때
			return;
		}
		// Release the session and obtain a fresh sequence value on each attempt.
		for (int attempt = 1; attempt <= 3; attempt++) {
			try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession(true)) {
				session.getMapper(ConnectMapper.class).insertConnect(connect);
				return;
			} catch (PersistenceException e) {
				if (attempt == 3 || !isRetryableInsert(e)) {
					throw e;
				}
			}
		}
	}

	private boolean isRetryableInsert(Throwable error) {
		for (Throwable cause = error; cause != null; cause = cause.getCause()) {
			if (cause instanceof SQLException) {
				int code = ((SQLException) cause).getErrorCode();
				// MariaDB: duplicate key (concurrent MAX + 1) or deadlock.
				if (code == 1062 || code == 1213) {
					return true;
				}
			}
		}
		return false;
	}
	// 수정

	// 삭제
}
