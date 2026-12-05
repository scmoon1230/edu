package com.yesys.connect;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ConnectMapper {

	int selectConnectCount(ConnectDTO parameter);

	List<ConnectDTO> selectConnectList(ConnectDTO parameter);

	ConnectDTO selectConnectDetail(ConnectDTO parameter);

	int insertConnect(ConnectDTO parameter);
}
