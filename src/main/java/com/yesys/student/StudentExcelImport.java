package com.yesys.student;

import java.io.InputStream;
import java.time.format.DateTimeFormatter;
import java.util.*;
import org.apache.ibatis.session.SqlSession;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import com.yesys.attach.AttachMapper;
import com.yesys.comm.MyBatisUtil;

public final class StudentExcelImport {
    private static final String NS = "com.yesys.student.StudentMapper.";
    private static final String[] HEADINGS = {"학생명","소속부서","전화","생년월일","보호자 연락처","성별","학교","주소","기도제목","특이사항","사용","등록일시"};
    private StudentExcelImport() {}

    public static List<StudentDTO> read(InputStream input) throws java.io.IOException {
        List<StudentDTO> students = new ArrayList<>();
        try (HSSFWorkbook workbook = new HSSFWorkbook(input)) {
            DataFormatter formatter = new DataFormatter(Locale.ROOT);
            if (workbook.getNumberOfSheets() == 0) throw new IllegalArgumentException("학생목록 엑셀 파일을 선택하세요.");
            for (Sheet sheet : workbook) {
                Row header = sheet.getRow(0);
                for (int i=0; i<HEADINGS.length; i++)
                    if (header == null || !HEADINGS[i].equals(text(header, i, formatter)))
                        throw new IllegalArgumentException("시트 " + sheet.getSheetName() + "의 열 제목이 학생목록 다운로드 형식과 다릅니다.");
                for (int n=1; n<=sheet.getLastRowNum(); n++) {
                    Row row=sheet.getRow(n);
                    if (row == null) continue;
                    boolean empty=true;
                    for (int i=0;i<HEADINGS.length;i++) if (!text(row,i,formatter).isBlank()) { empty=false; break; }
                    if (empty) continue;
                    try {
                        StudentDTO item=new StudentDTO();
                        item.setNm(text(row,0,formatter));
                        item.setPhone(text(row,2,formatter));
                        Cell birth=row.getCell(3);
                        if (birth != null && birth.getCellType()==CellType.NUMERIC && DateUtil.isCellDateFormatted(birth))
                            item.setBirth(birth.getLocalDateTimeCellValue().toLocalDate().format(DateTimeFormatter.ISO_LOCAL_DATE));
                        else item.setBirth(text(row,3,formatter));
                        item.setGuardian(text(row,4,formatter)); item.setGender(text(row,5,formatter));
                        item.setSchool(text(row,6,formatter)); item.setAddr(text(row,7,formatter));
                        item.setTopic(text(row,8,formatter)); item.setComment(text(row,9,formatter));
                        String use=text(row,10,formatter); item.setUseYn(use.isBlank() ? "Y" : use);
                        String error=StudentController.validate(item,true);
                        if (error != null) throw new IllegalArgumentException(error);
                        item.setOrgNm(text(row,1,formatter));
                        students.add(item);
                    } catch (IllegalArgumentException e) {
                        throw new IllegalArgumentException(sheet.getSheetName() + " " + (n+1) + "행: " + e.getMessage());
                    }
                }
            }
        } catch (org.apache.poi.poifs.filesystem.NotOLE2FileException e) {
            throw new IllegalArgumentException("학생목록 XLS 파일을 선택하세요.");
        }
        return students;
    }

    private static String text(Row row,int column,DataFormatter formatter) {
        Cell cell=row.getCell(column);
        if (cell == null) return "";
        if (cell.getCellType()==CellType.FORMULA) throw new IllegalArgumentException("수식 대신 값을 입력하세요.");
        return formatter.formatCellValue(cell).trim();
    }

    public static int save(List<StudentDTO> students,String userId) {
        try (SqlSession session=MyBatisUtil.getSqlSessionFactory().openSession(false)) {
            AttachMapper lock=session.getMapper(AttachMapper.class);
            if (!Integer.valueOf(1).equals(lock.acquireIdLock())) throw new IllegalArgumentException("저장이 지연되고 있습니다. 다시 시도하세요.");
            try {
                int inserted=0;
                Number max=session.selectOne(NS+"maxNumber");
                long next=max.longValue();
                for (StudentDTO item:students) {
                    Integer existing=session.selectOne(NS+"countSameStudent",item);
                    if (existing != null && existing > 0) continue;
                    List<String> years=new ArrayList<>(), ids=new ArrayList<>();
                    if (!item.getOrgNm().isBlank()) {
                        for (String part:item.getOrgNm().split("\\s*·\\s*")) {
                            java.util.regex.Matcher m=java.util.regex.Pattern.compile("^(\\d{4})년:\\s*(.+)$").matcher(part.trim());
                            if (!m.matches()) throw new IllegalArgumentException(item.getNm()+" 학생의 소속부서는 '2026년: 부서명' 형식으로 입력하세요.");
                            List<String> matches=session.selectList(NS+"findImportOrganization",Map.of("year",m.group(1),"name",m.group(2).trim()));
                            if (matches.size()!=1) throw new IllegalArgumentException(item.getNm()+" 학생의 소속부서 '"+part+"'를 하나로 확인할 수 없습니다.");
                            years.add(m.group(1)); ids.add(matches.get(0));
                        }
                    }
                    item.setId(StudentDAO.nextId(next++)); item.setRegUserId(userId);
                    session.insert(NS+"insert",item);
                    com.yesys.org.AssignmentManager.save(session,item.getId(),years.toArray(new String[0]),ids.toArray(new String[0]),true);
                    inserted++;
                }
                session.commit();
                return inserted;
            } catch (RuntimeException e) { session.rollback(); throw e; }
            finally { lock.releaseIdLock(); }
        }
    }
}
