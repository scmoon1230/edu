package com.yesys.board;

import java.util.List;
import org.apache.ibatis.session.SqlSession;
import com.yesys.comm.MyBatisUtil;

public class BoardDAO {

	// 개수
	public int getCount(BoardDTO search) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
			return session.getMapper(BoardMapper.class).selectBoardCount(search);
		}
	}

	// 목록
	public List<BoardDTO> getList(BoardDTO page) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
			return session.getMapper(BoardMapper.class).selectBoardList(page);
		}
	}

	// 상세
	public BoardDTO getDetail(String id) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
			return session.getMapper(BoardMapper.class).selectBoardDetail(id);
		}
	}

	// 등록
	public void insert(BoardDTO board) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession(true)) {
			session.getMapper(BoardMapper.class).insertBoard(board);
		}
	}

	// 수정
	public void update(BoardDTO board) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession(true)) {
			session.getMapper(BoardMapper.class).updateBoard(board);
		}
	}

	// 삭제
	public void delete(String id) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession(true)) {
			session.getMapper(BoardMapper.class).deleteBoard(id);
		}
	}
}