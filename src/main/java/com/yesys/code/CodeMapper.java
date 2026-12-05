package com.yesys.code;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CodeMapper {

	int selectCodeCount(CodeDTO parameter);

	List<CodeDTO> selectCodeGrpList(CodeDTO parameter);

	List<CodeDTO> selectCodeList(CodeDTO parameter);

	CodeDTO selectCodeDetail(String parameter);

	int insertCode(CodeDTO parameter);

	int updateCode(CodeDTO parameter);

	int deleteCode(String parameter);
}
