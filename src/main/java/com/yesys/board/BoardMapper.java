package com.yesys.board;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface BoardMapper {

	int selectBoardCount(BoardDTO parameter);

	List<BoardDTO> selectBoardList(BoardDTO parameter);

	BoardDTO selectBoardDetail(String parameter);

	int insertBoard(BoardDTO parameter);

	int updateBoard(BoardDTO parameter);

	int deleteBoard(String parameter);
}
