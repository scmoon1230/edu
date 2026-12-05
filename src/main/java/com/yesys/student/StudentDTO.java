package com.yesys.student;

import java.util.List;
import com.yesys.comm.PageDTO;
import com.yesys.org.OrgDTO;

public class StudentDTO extends PageDTO {
    public StudentDTO() {}
    public StudentDTO(int page, int count, String mode) { super(page, count, mode); }
    private String guardian, gender, school, topic;
    public String getGuardian() { return guardian; }
    public void setGuardian(String value) { guardian=value; }
    public String getGender() { return gender; }
    public void setGender(String value) { gender=value; }
    public String getSchool() { return school; }
    public void setSchool(String value) { school=value; }
    public String getTopic() { return topic; }
    public void setTopic(String value) { topic=value; }
    private String comment;
    public String getComment() { return comment; }
    public void setComment(String value) { comment=value; }
        private java.util.List<java.util.Map<String, Object>> assignments = java.util.Collections.emptyList();
    public java.util.List<java.util.Map<String, Object>> getAssignments() { return assignments; }
    public void setAssignments(java.util.List<java.util.Map<String, Object>> value) { assignments = value; }
        private String[] assignmentYear;
    private String[] assignmentOrgId;
    public String[] getAssignmentYear() { return assignmentYear; }
    public void setAssignmentYear(String[] value) { assignmentYear = value; }
    public String[] getAssignmentOrgId() { return assignmentOrgId; }
    public void setAssignmentOrgId(String[] value) { assignmentOrgId = value; }
    private String id, nm, birth, phone, addr, orgId, orgNm, orgYear;
    private String searchNm, searchBirthFrom, searchBirthTo, searchPhone, searchUseYn, searchDelYn;
    private java.util.List<java.util.Map<String,String>> accessibleOrgs = java.util.List.of();
    public java.util.List<java.util.Map<String,String>> getAccessibleOrgs() { return accessibleOrgs; }
    public void setAccessibleOrgs(java.util.List<java.util.Map<String,String>> value) { accessibleOrgs = value; }
    private String teacherId;
    public String getTeacherId() { return teacherId; }
    public void setTeacherId(String value) { teacherId=value; }
    private List<OrgDTO> orgPath = List.of();
    public String getId() { return id; }
    public void setId(String value) { id=value; }
    public String getNm() { return nm; }
    public void setNm(String value) { nm=value; }
    public String getBirth() { return birth; }
    public void setBirth(String value) { birth=value; }
    static java.time.LocalDate parseBirth(String value) {
        return java.time.LocalDate.parse(value, value.matches("[0-9]{8}")
            ? java.time.format.DateTimeFormatter.BASIC_ISO_DATE : java.time.format.DateTimeFormatter.ISO_LOCAL_DATE);
    }
    // ISO value is used only by the detail view and the native date input.
    public String getBirthDate() {
        if (birth == null || birth.isBlank()) return "";
        try { return parseBirth(birth).toString(); }
        catch (java.time.format.DateTimeParseException error) { return birth; }
    }
    public String getPhone() { return phone; }
    public void setPhone(String value) { phone=value; }
    public String getAddr() { return addr; }
    public void setAddr(String value) { addr=value; }
    public String getOrgId() { return orgId; }
    public void setOrgId(String value) { orgId=value; }
    public String getOrgNm() { return orgNm; }
    public void setOrgNm(String value) { orgNm=value; }
    public String getOrgYear() { return orgYear; }
    public void setOrgYear(String value) { orgYear=value; }
    public List<OrgDTO> getOrgPath() { return orgPath; }
    public void setOrgPath(List<OrgDTO> value) { orgPath=value; }
    public String getSearchNm() { return searchNm; }
    public void setSearchNm(String value) { searchNm=value; }
    public String getSearchBirthFrom() { return searchBirthFrom; }
    public void setSearchBirthFrom(String value) { searchBirthFrom=value; }
    public String getSearchBirthTo() { return searchBirthTo; }
    public void setSearchBirthTo(String value) { searchBirthTo=value; }
    public String getSearchPhone() { return searchPhone; }
    public void setSearchPhone(String value) { searchPhone=value; }
    public String getSearchUseYn() { return searchUseYn; }
    public void setSearchUseYn(String value) { searchUseYn=value; }
    public String getSearchDelYn() { return searchDelYn; }
    public void setSearchDelYn(String value) { searchDelYn=value; }
}