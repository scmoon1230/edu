package com.yesys.studattend;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.util.CellRangeAddress;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

public final class StudAttendExcel {
    private StudAttendExcel() {}
    public static ResponseEntity<byte[]> export(String year,List<String> days,List<Map<String,Object>> rows) throws IOException {
        try(HSSFWorkbook workbook=new HSSFWorkbook(); ByteArrayOutputStream output=new ByteArrayOutputStream()) {
            workbook.createInformationProperties();
            CellStyle header=workbook.createCellStyle(); var font=workbook.createFont(); font.setBold(true); header.setFont(font);
            header.setFillForegroundColor(IndexedColors.LIGHT_CORNFLOWER_BLUE.getIndex()); header.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            CellStyle body=workbook.createCellStyle(); body.setWrapText(true);
            int count=Math.max(1,(int)((rows.size()+65534L)/65535));
            for(int index=0;index<count;index++) {
                var sheet=workbook.createSheet("목록"+(index+1)); var heading=sheet.createRow(0);
                for(int column=0;column<days.size()+3;column++) {
                    String value=column==0?"학생이름":column==1?"연도":column==2?"소속부서":days.get(column-3).substring(5).replace('-','/');
                    var cell=heading.createCell(column); cell.setCellValue(value); cell.setCellStyle(header); sheet.setColumnWidth(column,(column==2?24:12)*256);
                }
                int start=index*65535,end=Math.min(rows.size(),start+65535);
                for(int i=start;i<end;i++) {
                    Map<String,Object> item=rows.get(i); var row=sheet.createRow(i-start+1);
                    @SuppressWarnings("unchecked") List<String> statuses=(List<String>)item.get("statuses");
                    for(int column=0;column<days.size()+3;column++) {
                        String value=column==0?Objects.toString(item.get("name"),""):column==1?year:column==2?Objects.toString(item.get("organizations"),""):statuses.get(column-3);
                        var cell=row.createCell(column); cell.setCellValue(value); cell.setCellStyle(body);
                    }
                }
                sheet.createFreezePane(0,1); sheet.setAutoFilter(new CellRangeAddress(0,end-start,0,days.size()+2));
            }
            workbook.write(output);
            return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=\"list.xls\"")
                .header(HttpHeaders.CACHE_CONTROL,"no-store").contentType(MediaType.parseMediaType("application/vnd.ms-excel")).body(output.toByteArray());
        }
    }
}