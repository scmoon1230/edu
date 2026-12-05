package com.yesys.prprt;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PrprtMapper {

	int selectPrprtCount(PrprtDTO parameter);


	List<PrprtDTO> selectPrprtList(PrprtDTO parameter);

	PrprtDTO selectPrprtDetail(String parameter);

	int insertPrprt(PrprtDTO parameter);

	int updatePrprt(PrprtDTO parameter);

	int deletePrprt(String parameter);
}
