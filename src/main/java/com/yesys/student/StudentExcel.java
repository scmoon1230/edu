package com.yesys.student;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.util.CellRangeAddress;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

public final class StudentExcel {
    private StudentExcel() {}
    public static ResponseEntity<byte[]> export(List<StudentDTO> students) throws IOException {
        String[] headings={"학생명","소속부서","전화","생년월일","보호자 연락처","성별","학교","주소","기도제목","특이사항","사용","등록일시"};
        try (HSSFWorkbook workbook=new HSSFWorkbook(); ByteArrayOutputStream output=new ByteArrayOutputStream()) {
            workbook.createInformationProperties();
            CellStyle header=workbook.createCellStyle();
            var font=workbook.createFont(); font.setBold(true); header.setFont(font);
            header.setFillForegroundColor(IndexedColors.LIGHT_CORNFLOWER_BLUE.getIndex());
            header.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            CellStyle body=workbook.createCellStyle(); body.setWrapText(true);
            int sheetCount=Math.max(1,(int)((students.size()+65534L)/65535));
            for (int index=0;index<sheetCount;index++) {
                var sheet=workbook.createSheet("목록"+(index+1));
                var row=sheet.createRow(0);
                for(int column=0;column<headings.length;column++) { var cell=row.createCell(column); cell.setCellValue(headings[column]); cell.setCellStyle(header); sheet.setColumnWidth(column,24*256); }
                int start=index*65535, end=Math.min(students.size(),start+65535);
                for(int i=start;i<end;i++) {
                    StudentDTO s=students.get(i);
                    String orgs=s.getAssignments().stream().map(StudentExcel::assignment).collect(Collectors.joining(" · "));
                    String[] values={s.getNm(),orgs,s.getPhone(),s.getBirthDate(),s.getGuardian(),s.getGender(),s.getSchool(),s.getAddr(),s.getTopic(),s.getComment(),s.getUseYn(),s.getRegDate()};
                    var data=sheet.createRow(i-start+1);
                    for(int column=0;column<values.length;column++) { var cell=data.createCell(column); cell.setCellValue(Objects.toString(values[column],"")); cell.setCellStyle(body); }
                }
                sheet.createFreezePane(0,1); sheet.setAutoFilter(new CellRangeAddress(0,end-start,0,headings.length-1));
            }
            workbook.write(output);
            return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=\"list.xls\"")
                .header(HttpHeaders.CACHE_CONTROL,"no-store").contentType(MediaType.parseMediaType("application/vnd.ms-excel")).body(output.toByteArray());
        }
    }
    private static String assignment(Map<String,Object> value) {
        String year=Objects.toString(value.get("year"),"");
        String name=Objects.toString(value.get("orgNm"),Objects.toString(value.get("orgId"),"미지정"));
        return (year.isEmpty()?"연도 미지정":year+"년")+": "+name;
    }
}