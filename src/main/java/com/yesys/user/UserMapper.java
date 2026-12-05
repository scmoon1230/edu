package com.yesys.user;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper {
    Integer selectPagePreference(@org.apache.ibatis.annotations.Param("id") String id, @org.apache.ibatis.annotations.Param("mode") String mode);

    int updatePagePreference(@org.apache.ibatis.annotations.Param("id") String id, @org.apache.ibatis.annotations.Param("mode") String mode, @org.apache.ibatis.annotations.Param("size") int size);

	int selectUserCount(UserDTO parameter);

	List<UserDTO> selectUserList(UserDTO parameter);

	UserDTO selectUserDetail(String parameter);

	UserDTO selectUserByLoginId(String parameter);

	int insertUser(UserDTO parameter);

	int updateUser(UserDTO parameter);

	int deleteUser(String parameter);
}
