package com.yesys.code;

import java.util.ArrayList;
import java.util.List;

/**
 * 웹서비스 시작 시 코드테이블 정보를 메모리에 한번만 저장해 두고 공유하는 캐시 클래스
 */
public class CodeCache {

    private static List<CodeDTO> codeList = new ArrayList<>();
    private static List<CodeDTO> codeGrpList = new ArrayList<>();

    public static synchronized void setCodeList(List<CodeDTO> list) {
        if (list != null) {
            codeList = list;
        }
    }

    public static List<CodeDTO> getCodeList() {
        return codeList;
    }

    public static synchronized void setCodeGrpList(List<CodeDTO> list) {
        if (list != null) {
            codeGrpList = list;
        }
    }

    public static List<CodeDTO> getCodeGrpList() {
        return codeGrpList;
    }

    /**
     * DB에서 코드테이블 정보를 읽어와 메모리를 갱신
     */
    public static void refresh() {
        try {
            CodeDAO codeDAO = new CodeDAO();
            CodeDTO codeDTO = new CodeDTO();
            codeDTO.setPage(1);
            codeDTO.setRecordPerPage(9999);
            codeDTO.setSearchUseYn("Y");
            codeDTO.setSearchDelYn("N");
            //codeDTO.setOrderBy("");
            codeDTO.setSortField("sort");
            List<CodeDTO> list = codeDAO.getList(codeDTO);
            setCodeList(list);

            List<CodeDTO> grplist = codeDAO.getGrpList(codeDTO);
            setCodeGrpList(grplist);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
