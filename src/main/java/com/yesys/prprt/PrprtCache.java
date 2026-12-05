package com.yesys.prprt;

import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** 시작 시 로드하고 환경설정 변경 후 갱신하는 공통 기초 정보. */
public final class PrprtCache {
    private static final Logger logger = LogManager.getLogger(PrprtCache.class);
    private static volatile List<PrprtDTO> prprtList = List.of();

    private PrprtCache() {}

    public static List<PrprtDTO> getPrprtList() {
        return prprtList;
    }

    public static List<Integer> getRecordPerPageOptions(String mode) {
        boolean mobile = "m".equalsIgnoreCase(mode);
        List<Integer> fallback = mobile ? List.of(5, 15, 30, 60, 100) : List.of(15, 30, 60, 100, 150, 200);
        String key = mobile ? "RECORD_PER_PAGE_MOBILE" : "RECORD_PER_PAGE_PC";
        for (PrprtDTO property : getPrprtList()) {
            if (!key.equals(property.getPrprtKey())) continue;
            String value = property.getPrprtValue();
            if (value == null || value.isBlank()) value = property.getDefaultValue();
            if (value == null || value.isBlank()) return fallback;
            try {
                java.util.LinkedHashSet<Integer> sizes = new java.util.LinkedHashSet<>();
                for (String part : value.split(",", -1)) {
                    int size = Integer.parseInt(part.trim());
                    if (size <= 0) return fallback;
                    sizes.add(size);
                }
                return sizes.isEmpty() ? fallback : List.copyOf(sizes);
            } catch (NumberFormatException e) {
                return fallback;
            }
        }
        return fallback;
    }

    public static synchronized void setPrprtList(List<PrprtDTO> list) {
        if (list != null) prprtList = List.copyOf(list);
    }

    public static synchronized void refresh() {
        try {
            PrprtDTO search = new PrprtDTO();
            search.setPage(1);
            search.setRecordPerPage(Integer.MAX_VALUE);
            search.setSearchUseYn("Y");
            search.setSearchDelYn("N");
            search.setSortField("prprtKey");
            setPrprtList(new PrprtDAO().getList(search));
        } catch (Exception e) {
            logger.error("환경설정 기초 정보 로딩 실패", e);
        }
    }
}