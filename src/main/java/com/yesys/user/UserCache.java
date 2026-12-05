package com.yesys.user;

import java.util.ArrayList;
import java.util.List;

/**
 * 웹서비스 시작 시 사용자 정보를 메모리에 한번만 저장해 두고 공유하는 캐시 클래스
 */
public class UserCache {

    private static List<UserDTO> userList = new ArrayList<>();

    public static synchronized void setUserList(List<UserDTO> list) {
        if (list != null) {
            userList = list;
        }
    }

    public static List<UserDTO> getUserList() {
        return userList;
    }

    /**
     * DB에서 사용자 정보를 읽어와 메모리를 갱신
     */
    public static void refresh() {
        try {
            UserDAO userDAO = new UserDAO();
            UserDTO userDTO = new UserDTO();
            userDTO.setPage(1);
            userDTO.setRecordPerPage(9999);
            userDTO.setSearchUseYn("Y");
            userDTO.setSearchDelYn("N");
            //userDTO.setOrderBy("USR_NM");
            userDTO.setSortField("nm");
            List<UserDTO> list = userDAO.getList(userDTO);
            setUserList(list);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
