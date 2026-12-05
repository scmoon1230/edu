package com.yesys.attend;

import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.ibatis.session.SqlSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.yesys.comm.*;
import com.yesys.org.OrgDTO;
import com.yesys.user.UserDTO;

@Controller
public class AttendController {
    private UserDTO authorized(HttpServletRequest request) {
        UserDTO user = CommUtil.getLoginUser(request);
        if (user == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        //if (!"TE".equals(user.getRankCd()) && !"MANAGER".equals(user.getRoleCd()))
        //    throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return user;
    }

    private LocalDate date(String value, String year) {
        try {
            LocalDate parsed = LocalDate.parse(value);
            if (!String.valueOf(parsed.getYear()).equals(year)) throw new DateTimeParseException("year", value, 0);
            return parsed;
        } catch (DateTimeParseException | NullPointerException error) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "날짜를 확인하세요.");
        }
    }

    @GetMapping("/attend/list")
    public String list(@RequestParam(value="year", required=false) String year,
                       @RequestParam(value="orgId", required=false) String orgId,
                       @RequestParam(value="day", required=false) String day,
                       HttpServletRequest request, Model model) {
        UserDTO user = authorized(request);
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Seoul"));
        String currentYear = String.valueOf(today.getYear());
        try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
            List<OrgDTO> all = session.selectList("com.yesys.assign.AssignMapper.attendClasses", user.getId());
            Set<String> years = new TreeSet<>(Comparator.reverseOrder());
            years.add(currentYear);
            for (OrgDTO item : all) if (item.getYear() != null) years.add(item.getYear());
            if (year == null || !years.contains(year)) year = currentYear;
            if (day == null || day.isBlank()) day = year.equals(currentYear) ? today.toString() : year + "-01-01";
            String dbDay = date(day, year).format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE);
            List<OrgDTO> classes = new ArrayList<>();
            for (OrgDTO item : all) if (year.equals(item.getYear())) classes.add(item);
            OrgDTO selected = null;
            for (OrgDTO item : classes) if (item.getId().equals(orgId)) selected = item;
            if (selected == null && !classes.isEmpty()) selected = classes.get(0);
            List<Map<String,Object>> students = selected == null ? List.of() :
                session.selectList("com.yesys.assign.AssignMapper.attendStudents", Map.of("year", year, "orgId", selected.getId(), "day", dbDay));
            model.addAttribute("years", years);
            model.addAttribute("selectedYear", year);
            model.addAttribute("selectedDay", day);
            model.addAttribute("today", today.toString());
            model.addAttribute("classes", classes);
            model.addAttribute("selectedOrgId", selected == null ? "" : selected.getId());
            model.addAttribute("students", students);
        }
        return user.getContextSubPath() + "/attend/list";
    }

    @PostMapping("/attend/save")
    public String save(@RequestParam("year") String year, @RequestParam("orgId") String orgId,
                       @RequestParam("day") String day, HttpServletRequest request,
                       RedirectAttributes redirect) {
        UserDTO user = authorized(request);
        LocalDate selectedDate = date(day, year);
        if (selectedDate.getDayOfWeek() != DayOfWeek.SUNDAY) {
            redirect.addAttribute("year", year);
            redirect.addAttribute("orgId", orgId);
            redirect.addAttribute("day", day);
            redirect.addFlashAttribute("invalidSaveDay", true);
            return "redirect:/attend/list";
        }
        String dbDay = selectedDate.format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE);
        try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession(false)) {
            List<OrgDTO> classes = session.selectList("com.yesys.assign.AssignMapper.attendClasses", user.getId());
            if (classes.stream().noneMatch(item -> year.equals(item.getYear()) && orgId.equals(item.getId())))
                throw new ResponseStatusException(HttpStatus.FORBIDDEN);
            Map<String,String> key = Map.of("year", year, "orgId", orgId, "day", day);
            List<Map<String,Object>> students = session.selectList("com.yesys.assign.AssignMapper.assignStudents", key);
            try {
                for (Map<String,Object> student : students) {
                    String id = Objects.toString(student.get("id"), "");
                    String comment = Objects.toString(request.getParameter("comment_" + id), "");
                    Map<String,String> record = Map.of("day", dbDay, "orgId", orgId, "studentId", id,
                            "attendYn", request.getParameter("attend_" + id) == null ? "N" : "Y", "comment", comment);
                    session.delete("com.yesys.assign.AssignMapper.deleteAttendance", record);
                    session.insert("com.yesys.assign.AssignMapper.insertAttendance", record);
                }
                session.commit();
            } catch (RuntimeException error) { session.rollback(); throw error; }
        }
        redirect.addAttribute("year", year);
        redirect.addAttribute("orgId", orgId);
        redirect.addAttribute("day", day);
        redirect.addFlashAttribute("saved", true);
        return "redirect:/attend/list";
    }
}