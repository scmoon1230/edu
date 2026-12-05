package com.yesys.dashboard;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Map;
import com.yesys.comm.CommUtil;
import com.yesys.comm.MyBatisUtil;
import com.yesys.user.UserDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.ibatis.session.SqlSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class DashboardController {
    private void requireManager(HttpServletRequest request) {
        UserDTO user = CommUtil.getLoginUser(request);
        if (user == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        if (!"ADMIN".equals(user.getRoleCd()) && !"MANAGER".equals(user.getRoleCd()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }

    @GetMapping("/dashboard/general")
    public String general(HttpServletRequest request) {
        requireManager(request);
        return CommUtil.getLoginUser(request).getContextSubPath() + "/dashboard/general";
    }

    @GetMapping(value="/dashboard/statistics", produces="application/json")
    public ResponseEntity<?> statistics(@RequestParam("year") String year, HttpServletRequest request) {
        requireManager(request);
        if (!year.matches("[0-9]{4}") || "0000".equals(year))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        int selectedYear = Integer.parseInt(year);
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Seoul"));
        LocalDate start = LocalDate.of(selectedYear, 1, 1);
        LocalDate end = LocalDate.of(selectedYear, 12, 31);
        if (today.isBefore(end)) end = today;
        int sundays = 0;
        for (LocalDate day = start.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
             !day.isAfter(end); day = day.plusWeeks(1)) sundays++;
        String endDate = end.isBefore(start) ? year + "0100" : end.format(DateTimeFormatter.BASIC_ISO_DATE);
        try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
            List<Map<String,Object>> stats = session.selectList("com.yesys.org.OrgMapper.dashboardStatistics",
                Map.of("year", year, "startDay", year + "0101", "endDay", endDate));
            return ResponseEntity.ok(Map.of("year", year, "sundays", sundays, "organizations", stats));
        }
    }
}
