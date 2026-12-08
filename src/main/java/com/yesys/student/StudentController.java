package com.yesys.student;

import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.http.*;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import jakarta.servlet.http.HttpServletRequest;
import com.yesys.comm.CommUtil;
import com.yesys.user.UserDTO;

@Controller
public class StudentController {
    private final StudentDAO dao=new StudentDAO();
    private final com.yesys.attach.AttachService attachService=new com.yesys.attach.AttachService();

    @ModelAttribute
    public void access(HttpServletRequest req) {
        UserDTO login=CommUtil.getLoginUser(req);
        if(login==null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        //String path = req.getRequestURI().substring(req.getContextPath().length());
        //boolean listRequest = "/student/list".equals(path) || "/student/listContent".equals(path) || "/student/excel".equals(path);
        //if(!listRequest && !"ADMIN".equals(login.getRoleCd()) && !"MANAGER".equals(login.getRoleCd()) && !"TE".equals(login.getRankCd())) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }

    @InitBinder("studentForm")
    public void bind(WebDataBinder binder) {
    	binder.setAllowedFields("id","nm","birth","phone","guardian","gender","school","addr","topic","comment","orgId","assignmentYear","assignmentOrgId","useYn");
    }

    private String view(HttpServletRequest req,String page) {
    	return CommUtil.getLoginUser(req).getContextSubPath()+"/student/"+page;
    }

    private void defaults(StudentDTO search) {
        try {
            if(search.getSearchBirthFrom()!=null && !search.getSearchBirthFrom().isBlank())
                search.setSearchBirthFrom(StudentDTO.parseBirth(search.getSearchBirthFrom()).toString());
            if(search.getSearchBirthTo()!=null && !search.getSearchBirthTo().isBlank())
                search.setSearchBirthTo(StudentDTO.parseBirth(search.getSearchBirthTo()).toString());
        } catch (java.time.format.DateTimeParseException error) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"올바른 생년월일 검색 기간을 선택하세요.");
        }
        if(search.getSearchBirthFrom()!=null && !search.getSearchBirthFrom().isBlank()
            && search.getSearchBirthTo()!=null && !search.getSearchBirthTo().isBlank()
            && search.getSearchBirthFrom().compareTo(search.getSearchBirthTo())>0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"생년월일 시작일은 종료일 이전이어야 합니다.");
        if(search.getSortField()==null || search.getSortField().isBlank()) { search.setSortField("nm"); search.setSortDirection("asc"); }
        if(search.getSearchUseYn()==null) search.setSearchUseYn("Y");
        if(search.getSearchDelYn()==null) search.setSearchDelYn("N");
    }

    @RequestMapping(value="/student/list",method={RequestMethod.GET,RequestMethod.POST})
    public String list(@ModelAttribute("studentSearch") StudentDTO search,HttpServletRequest req) {
    	defaults(search);
    	return view(req,"list");
    }

    @PostMapping(value="/student/listContent",produces="application/json")
    public ResponseEntity<?> listContent(@ModelAttribute StudentDTO search,HttpServletRequest req) {
        defaults(search);
        applyListAccess(search, req);
        com.yesys.comm.PageDTO page = new com.yesys.comm.PageDTO(search.getPage(),dao.count(search),CommUtil.getLoginUser(req).getContextSubPath(), search.getRecordPerPage());
        search.setPage(page.getPage());search.setRecordPerPage(page.getRecordPerPage());
        return ResponseEntity.ok(Map.of("studentList",dao.list(search),"pageInfo",Map.of(
            "page",page.getPage(),"recordPerPage",page.getRecordPerPage(),"totalRecordCount",page.getTotalRecordCount(),"startPage",page.getStartPage(),"endPage",page.getEndPage(),
            "prev",page.isPrev(),"next",page.isNext(),"sortField",search.getSortField(),"sortDirection",search.getSortDirection())));
    }

    private void applyListAccess(StudentDTO search, HttpServletRequest req) {
        UserDTO login=CommUtil.getLoginUser(req);
        search.setTeacherId("ADMIN".equals(login.getRoleCd()) || "MANAGER".equals(login.getRoleCd()) ? null : Objects.toString(login.getId(), ""));
        if (search.getTeacherId()!=null) search.setAccessibleOrgs(dao.accessibleOrganizations(search.getTeacherId()));
    }

    @PostMapping(value="/student/excel")
    public ResponseEntity<byte[]> excel(@ModelAttribute StudentDTO search, HttpServletRequest req) throws java.io.IOException {
        defaults(search);
        applyListAccess(search, req);
        search.setPage(1);
        search.setRecordPerPage(Integer.MAX_VALUE);
        return StudentExcel.export(dao.list(search));
    }


    @PostMapping(value="/student/excelUpload", produces="application/json")
    public ResponseEntity<?> excelUpload(@RequestParam("file") org.springframework.web.multipart.MultipartFile file, HttpServletRequest req) {
        if (file.isEmpty()) return ResponseEntity.badRequest().body(Map.of("message","엑셀 파일을 선택하세요."));
        try (java.io.InputStream input=file.getInputStream()) {
            List<StudentDTO> students=StudentExcelImport.read(input);
            int inserted=StudentExcelImport.save(students,CommUtil.getLoginUser(req).getId());
            return ResponseEntity.ok(Map.of("total",students.size(),"inserted",inserted));
        } catch (IllegalArgumentException | java.io.IOException error) {
            return ResponseEntity.badRequest().body(Map.of("message",Objects.toString(error.getMessage(),"올바른 XLS 파일을 선택하세요.")));
        }
    }

    @GetMapping("/student/write")
    public String write(HttpServletRequest req) {
    	return view(req,"write");
    }
    
    @RequestMapping(value="/student/detail",method={RequestMethod.GET,RequestMethod.POST})
    public String detail(@RequestParam("id") String id,HttpServletRequest req,Model model) {
    	StudentDTO item=require(id);
    	model.addAttribute("student",item);
    	model.addAttribute("attendanceGroups", attendanceGroups(item));
    	model.addAttribute("attachments",attachService.list("student", item.getId()));
    	return view(req,"detail");
    }

    @RequestMapping(value="/student/update",method={RequestMethod.GET,RequestMethod.POST})
    public String update(@RequestParam("id") String id,HttpServletRequest req,Model model) {
        StudentDTO item=require(id);
        if("Y".equals(item.getDelYn())) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        model.addAttribute("student",item);
        model.addAttribute("organizationOwner",item);
        model.addAttribute("attachments",attachService.list("student", item.getId()));
        return view(req,"update");
    }

    @PostMapping(value="/student/doWrite",produces="application/json")
    public ResponseEntity<?> create(@ModelAttribute("studentForm") StudentDTO item,HttpServletRequest req) {
    	return save(item,req,true);
    }

    @PostMapping(value="/student/doUpdate",produces="application/json")
    public ResponseEntity<?> edit(@ModelAttribute("studentForm") StudentDTO item,HttpServletRequest req) { return save(item,req,false); }
    private ResponseEntity<?> save(StudentDTO item,HttpServletRequest req,boolean create) {
        item.setAssignmentYear(req.getParameter("assignmentsPresent")==null ? null : java.util.Optional.ofNullable(req.getParameterValues("assignmentYear")).orElseGet(() -> new String[0]));
        item.setAssignmentOrgId(req.getParameterValues("assignmentOrgId"));
        String error=validate(item,create);
        if(error!=null) return ResponseEntity.badRequest().body(Map.of("message",error));
        UserDTO login=CommUtil.getLoginUser(req);item.setRegUserId(login.getId());item.setUpdUserId(login.getId());
        try {
            var files=req instanceof org.springframework.web.multipart.MultipartHttpServletRequest multipart
                ? multipart.getFiles("files") : java.util.Collections.<org.springframework.web.multipart.MultipartFile>emptyList();
            String[] selected=req.getParameterValues("deleteAttachIds");
            List<String> deleted=create || selected==null ? List.of() : Arrays.asList(selected);
            attachService.save(StudentAttachments.target(item,create),files,deleted,login.getId());
        } catch (IllegalArgumentException errorValue) {
            return ResponseEntity.badRequest().body(Map.of("message",Objects.toString(errorValue.getMessage(),"입력 내용을 확인하세요.")));
        } catch (java.io.IOException errorValue) {
            org.apache.logging.log4j.LogManager.getLogger(StudentController.class).error("Student attachment save failed",errorValue);
            return ResponseEntity.status(500).body(Map.of("message","첨부파일 저장에 실패했습니다. 다시 시도하세요."));
        }
        return ResponseEntity.ok(Map.of("redirectUrl",req.getContextPath()+"/student/"+(create?"list":"detail")+query(req,create?null:item.getId())));
    }

    @PostMapping(value="/student/delete",produces="application/json")
    public ResponseEntity<?> delete(@RequestParam("id") String id,HttpServletRequest req) {
        if(!"MANAGER".equals(CommUtil.getLoginUser(req).getRoleCd())) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        StudentDTO item=require(id);item.setUpdUserId(CommUtil.getLoginUser(req).getId());dao.save(item,false,true);
        return ResponseEntity.ok(Map.of("redirectUrl",req.getContextPath()+"/student/list"+query(req,null)));
    }

    static String validate(StudentDTO item,boolean create) {
        if(!create && (item.getId()==null || item.getId().isBlank() || item.getId().length()>50)) return "학생 ID를 확인하세요.";
        if(item.getNm()==null || item.getNm().isBlank()) return "이름을 입력하세요.";
        if(item.getBirth()==null || item.getBirth().isBlank()) return "생년월일을 입력하세요.";
        item.setNm(item.getNm().trim());item.setBirth(item.getBirth().trim());
        try {
            item.setBirth(StudentDTO.parseBirth(item.getBirth()).format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE));
        } catch (java.time.format.DateTimeParseException error) {
            return "올바른 생년월일을 선택하세요.";
        }
        for(String value:new String[]{item.getNm(),item.getBirth(),item.getPhone(),item.getGuardian(),item.getSchool(),item.getAddr(),item.getOrgId()})
            if(value!=null && value.codePointCount(0,value.length())>50) return "입력 항목은 각각 50자 이내로 입력하세요.";
        if(item.getGender()!=null && item.getGender().codePointCount(0,item.getGender().length())>8) return "성별은 8자 이내로 입력하세요.";
        if(item.getTopic()!=null && item.getTopic().getBytes(java.nio.charset.StandardCharsets.UTF_8).length>65535) return "기도제목이 너무 깁니다.";
        if(item.getUseYn()==null) item.setUseYn("Y");
        if(!"Y".equals(item.getUseYn()) && !"N".equals(item.getUseYn())) return "사용여부는 Y 또는 N이어야 합니다.";
        return null;
    }

    private List<Map<String,Object>> attendanceGroups(StudentDTO student) {
        Map<String, Map<String,Object>> records = new HashMap<>();
        for (Map<String,Object> record : dao.attendance(student.getId())) {
            String day = Objects.toString(record.get("day"), "");
            String orgId = Objects.toString(record.get("orgId"), "");
            records.put(orgId + "|" + day, record);
        }
        List<Map<String,Object>> groups = new ArrayList<>();
        for (Map<String,Object> assignment : student.getAssignments()) {
            String year = Objects.toString(assignment.get("year"), "");
            String orgId = Objects.toString(assignment.get("orgId"), "");
            String name = Objects.toString(assignment.get("orgNm"), orgId);
            List<Map<String,String>> days = new ArrayList<>();
            if (year.matches("[0-9]{4}") && !year.equals("0000")) {
                java.time.LocalDate date = java.time.LocalDate.of(Integer.parseInt(year), 1, 1)
                    .with(java.time.temporal.TemporalAdjusters.nextOrSame(java.time.DayOfWeek.SUNDAY));
                while (date.getYear() == Integer.parseInt(year)) {
                    Map<String,Object> record = records.get(orgId + "|" + date.format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE));
                    String value = record == null ? "" : Objects.toString(record.get("attendYn"), "");
                    String status = "Y".equals(value) ? "출석" : "N".equals(value) ? "결석" : "기록 없음";
                    days.add(Map.of("date", date.toString(), "status", status, "comment", record == null ? "" : Objects.toString(record.get("comment"), "")));
                    date = date.plusWeeks(1);
                }
            }
            groups.add(Map.of("year", year, "orgName", name, "days", days));
        }
        return groups;
    }

    private StudentDTO require(String id) {
        if(id==null || id.isBlank() || id.length()>50) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        StudentDTO item=dao.detail(id);if(item==null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);return item;
    }

    private String query(HttpServletRequest req,String id) {
        StringJoiner query=new StringJoiner("&");
        if(id!=null) query.add("id="+encode(id));
        for(String name:new String[]{"page","recordPerPage","sortField","sortDirection","searchNm","searchBirthFrom","searchBirthTo","searchPhone","searchUseYn","searchDelYn"}) {
            String value=req.getParameter(name);if(value!=null && !value.isEmpty()) query.add(name+"="+encode(value));
        }
        return query.length()==0?"":"?"+query;
    }

    private String encode(String value) { return java.net.URLEncoder.encode(value,java.nio.charset.StandardCharsets.UTF_8); }

    @ExceptionHandler(org.apache.ibatis.exceptions.PersistenceException.class)
    public ResponseEntity<?> databaseError(org.apache.ibatis.exceptions.PersistenceException error) {
        for(Throwable cause=error;cause!=null;cause=cause.getCause())
            if(cause instanceof java.sql.SQLException sql && sql.getErrorCode()==1062)
                return ResponseEntity.status(409).body(Map.of("message","같은 이름과 생년월일의 학생이 이미 등록되어 있습니다."));
        org.apache.logging.log4j.LogManager.getLogger(StudentController.class).error("Student operation failed",error);
        return ResponseEntity.status(500).body(Map.of("message","학생 정보를 처리하지 못했습니다. 다시 시도하세요."));
    }
}