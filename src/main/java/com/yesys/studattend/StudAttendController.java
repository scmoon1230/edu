package com.yesys.studattend;

import java.util.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import com.yesys.comm.CommUtil;
import com.yesys.student.StudentDAO;
import com.yesys.student.StudentDTO;
import com.yesys.user.UserDTO;

@Controller
public class StudAttendController {
    private final StudAttendDAO dao=new StudAttendDAO();
    private final StudentDAO students=new StudentDAO();
    private void applyListAccess(StudentDTO search, HttpServletRequest req) {
        UserDTO login=CommUtil.getLoginUser(req);
        if(login==null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        search.setTeacherId("ADMIN".equals(login.getRoleCd()) || "MANAGER".equals(login.getRoleCd()) ? null : Objects.toString(login.getId(), ""));
        if(search.getTeacherId()!=null) search.setAccessibleOrgs(students.accessibleOrganizations(search.getTeacherId()));
    }
    @org.springframework.web.bind.annotation.PostMapping("/studattend/excel")
    public org.springframework.http.ResponseEntity<byte[]> export(@RequestParam(value="year",required=false) String year, HttpServletRequest req) throws java.io.IOException {
        org.springframework.ui.ExtendedModelMap model=new org.springframework.ui.ExtendedModelMap();
        attendanceReport(year,req,model);
        @SuppressWarnings("unchecked") List<String> days=(List<String>)model.get("sundays");
        @SuppressWarnings("unchecked") List<Map<String,Object>> rows=(List<Map<String,Object>>)model.get("attendanceRows");
        return StudAttendExcel.export((String)model.get("selectedYear"),days,rows);
    }

    @GetMapping("/studattend/list")
    public String attendanceReport(@RequestParam(value="year", required=false) String year, HttpServletRequest req, Model model) {
        int current=java.time.LocalDate.now(java.time.ZoneId.of("Asia/Seoul")).getYear();
        String currentYear=String.valueOf(current);
        List<String> years=dao.attendanceYears();
        if (!years.contains(currentYear)) years.add(currentYear);
        years.sort(Comparator.reverseOrder());
        if(year==null || year.isBlank()) year=currentYear;
        if(!year.matches("[0-9]{4}") || year.equals("0000") || !years.contains(year)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        StudentDTO search=new StudentDTO(); search.setSearchUseYn("Y"); search.setSearchDelYn("N"); applyListAccess(search,req);
        search.setPage(1); search.setRecordPerPage(Integer.MAX_VALUE); search.setSortField("nm");
        List<StudentDTO> studentList=students.list(search);
        Map<String,Map<String,String>> attendance=new HashMap<>();
        for(Map<String,Object> record:dao.attendanceForReport(search,year)) {
            String id=Objects.toString(record.get("studentId"),""), day=Objects.toString(record.get("day"),""), value=Objects.toString(record.get("attendYn"),"");
            if(!"Y".equals(value) && !"N".equals(value)) continue;
            attendance.computeIfAbsent(id,k->new HashMap<>()).merge(day,value,(a,b)->"Y".equals(a)||"Y".equals(b)?"Y":"N");
        }
        List<String> sundays=new ArrayList<>();
        java.time.LocalDate date=java.time.LocalDate.of(Integer.parseInt(year),1,1).with(java.time.temporal.TemporalAdjusters.nextOrSame(java.time.DayOfWeek.SUNDAY));
        while(date.getYear()==Integer.parseInt(year)) { sundays.add(date.toString()); date=date.plusWeeks(1); }
        List<Map<String,Object>> rows=new ArrayList<>();
        for(StudentDTO student:studentList) {
            Map<String,String> records=attendance.getOrDefault(student.getId(),Map.of());
            List<String> statuses=new ArrayList<>();
            for(String sunday:sundays) { String value=records.getOrDefault(sunday.replace("-",""),""); statuses.add("Y".equals(value)?"출석":"N".equals(value)?"결석":""); }
            List<String> organizations=new ArrayList<>();
            for(Map<String,Object> assignment:student.getAssignments()) {
                if(year.equals(Objects.toString(assignment.get("year"),""))) {
                    String name=Objects.toString(assignment.get("orgNm"),Objects.toString(assignment.get("orgId"),""));
                    if(!name.isBlank()) organizations.add(name);
                }
            }
            rows.add(Map.of("name",Objects.toString(student.getNm(),""),"organizations",String.join(" · ",organizations),"statuses",statuses));
        }
        Comparator<String> textOrder=Comparator.nullsFirst(String.CASE_INSENSITIVE_ORDER);
        rows.sort(Comparator.comparing((Map<String,Object> row)->Objects.toString(row.get("organizations"),""),textOrder)
            .thenComparing(row->Objects.toString(row.get("name"),""),textOrder));
        model.addAttribute("years",years); model.addAttribute("selectedYear",year);
        model.addAttribute("sundays",sundays); model.addAttribute("attendanceRows",rows);
        return CommUtil.getLoginUser(req).getContextSubPath()+"/studattend/list";
    }


}