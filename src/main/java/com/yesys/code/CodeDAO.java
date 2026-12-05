package com.yesys.code;

import java.util.List;
import org.apache.ibatis.session.SqlSession;
import com.yesys.comm.MyBatisUtil;

public class CodeDAO {

	// 개수
	public int getCount(CodeDTO search) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
			return session.getMapper(CodeMapper.class).selectCodeCount(search);
		}
	}

	public List<CodeDTO> getGrpList(CodeDTO page) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
			return session.getMapper(CodeMapper.class).selectCodeGrpList(page);
		}
	}

	// 목록
	public List<CodeDTO> getList(CodeDTO page) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
			return session.getMapper(CodeMapper.class).selectCodeList(page);
		}
	}

	// 상세
	public CodeDTO getDetail(String id) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
			return session.getMapper(CodeMapper.class).selectCodeDetail(id);
		}
	}

	// 등록
	public void insert(CodeDTO code) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession(true)) {
			session.getMapper(CodeMapper.class).insertCode(code);
		}
	}

	// 수정
	public void update(CodeDTO code) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession(true)) {
			session.getMapper(CodeMapper.class).updateCode(code);
		}
	}

	// 삭제
	public void delete(String id) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession(true)) {
			session.getMapper(CodeMapper.class).deleteCode(id);
		}
	}
}