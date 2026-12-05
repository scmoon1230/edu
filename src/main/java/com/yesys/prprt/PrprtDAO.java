package com.yesys.prprt;

import java.util.List;
import org.apache.ibatis.session.SqlSession;
import com.yesys.comm.MyBatisUtil;

public class PrprtDAO {

	// 개수
	public int getCount(PrprtDTO search) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
			return session.getMapper(PrprtMapper.class).selectPrprtCount(search);
		}
	}

	// 목록
	public List<PrprtDTO> getList(PrprtDTO page) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
			return session.getMapper(PrprtMapper.class).selectPrprtList(page);
		}
	}

	// 상세
	public PrprtDTO getDetail(String id) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
			return session.getMapper(PrprtMapper.class).selectPrprtDetail(id);
		}
	}

	// 등록
	public void insert(PrprtDTO prprt) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession(true)) {
			session.getMapper(PrprtMapper.class).insertPrprt(prprt);
		}
	}

	// 수정
	public void update(PrprtDTO prprt) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession(true)) {
			session.getMapper(PrprtMapper.class).updatePrprt(prprt);
		}
	}

	// 삭제
	public void delete(String id) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession(true)) {
			session.getMapper(PrprtMapper.class).deletePrprt(id);
		}
	}
}