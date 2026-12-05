package com.yesys.user;

import java.util.Arrays;

import com.yesys.comm.PageDTO;

public class UserDTO extends PageDTO {
	public UserDTO() {
		super();
	}

	public UserDTO(int page, int totalRecordCount, String contextSubPath) {
		super(page, totalRecordCount, contextSubPath);
	}

	private String searchLoginId;
	private String searchNm;
	private String searchPhone;
	private String searchRankCd;
	private String searchRoleCd;
	private String searchApproveYn;
    public String getSearchApproveYn() { return searchApproveYn; }
    public void setSearchApproveYn(String value) { searchApproveYn = value; }
    private String searchUseYn;
	private String searchDelYn;

	    private java.util.List<java.util.Map<String, Object>> assignments = java.util.Collections.emptyList();
    public java.util.List<java.util.Map<String, Object>> getAssignments() { return assignments; }
    public void setAssignments(java.util.List<java.util.Map<String, Object>> value) { assignments = value; }
        private String[] assignmentYear;
    private String[] assignmentOrgId;
    public String[] getAssignmentYear() { return assignmentYear; }
    public void setAssignmentYear(String[] value) { assignmentYear = value; }
    public String[] getAssignmentOrgId() { return assignmentOrgId; }
    public void setAssignmentOrgId(String[] value) { assignmentOrgId = value; }
    private String id;
	private String loginId;
    private String approveYn;
	private String loginPw;
	private String nm;
	    private String birth, gender;
    public String getBirth() { return birth; }
    public String getBirthDate() {
        if (birth == null || birth.isBlank()) return "";
        try {
            java.time.format.DateTimeFormatter format = birth.matches("\\d{8}")
                ? java.time.format.DateTimeFormatter.BASIC_ISO_DATE : java.time.format.DateTimeFormatter.ISO_LOCAL_DATE;
            return java.time.LocalDate.parse(birth, format).toString();
        } catch (java.time.format.DateTimeParseException error) {
            return "";
        }
    }
    public void setBirth(String value) { birth = value; }
    public String getGender() { return gender; }
    public void setGender(String value) { gender = value; }
	private String phone;
	private String orgNm;
    public String getOrgNm() { return orgNm; }
    public void setOrgNm(String value) { orgNm = value; }
    private String orgYear;
    private java.util.List<com.yesys.org.OrgDTO> orgPath = java.util.Collections.emptyList();
    public String getOrgYear() { return orgYear; }
    public void setOrgYear(String value) { orgYear = value; }
    public java.util.List<com.yesys.org.OrgDTO> getOrgPath() { return orgPath; }
    public void setOrgPath(java.util.List<com.yesys.org.OrgDTO> value) { orgPath = value; }
    private String orgId;
    public String getOrgId() { return orgId; }
    public void setOrgId(String orgId) { this.orgId = orgId; }
	private String rankCd;
	private String rankNm;
	private String roleCd;
	private String roleNm;
    private String typeCd;
    private String typeNm;
    public String getTypeNm() { return typeNm; }
    public void setTypeNm(String value) { typeNm = value; }
    private String searchTypeCd;
    public String getTypeCd() { return typeCd; }
    public void setTypeCd(String value) { typeCd = value; }
    public String getSearchTypeCd() { return searchTypeCd; }
    public void setSearchTypeCd(String value) { searchTypeCd = value; }
	private String comment;
	private String contextSubPath;	// 로그인 후 사용자의 contextPath를 구분하기 위해 추가, 예: "m" 또는 "w"

	public String getApproveYn() { return approveYn; }
    public void setApproveYn(String approveYn) { this.approveYn = approveYn; }
    public String getId() { return id; }
	public void setId(String id) { this.id = id; }
	public String getLoginId() { return loginId; }
	public void setLoginId(String loginId) { this.loginId = loginId; }
	public String getLoginPw() { return loginPw; }
	public void setLoginPw(String loginPw) { this.loginPw = loginPw; }
	public String getNm() { return nm; }
	public void setNm(String nm) { this.nm = nm; }
	public String getPhone() { return phone; }
	public void setPhone(String phone) { this.phone = phone; }
	public String getRankCd() { return rankCd; }
	public void setRankCd(String rankCd) { this.rankCd = rankCd; }
	public String getRankNm() { return rankNm; }
	public void setRankNm(String rankNm) { this.rankNm = rankNm; }
	public String getRoleCd() { return roleCd; }
	public void setRoleCd(String roleCd) { this.roleCd = roleCd; }
	public String getRoleNm() { return roleNm; }
	public void setRoleNm(String roleNm) { this.roleNm = roleNm; }
	public String getComment() { return comment; }
	public void setComment(String comment) { this.comment = comment; }
	public String getContextSubPath() { return contextSubPath; }
	public void setContextSubPath(String contextSubPath) { this.contextSubPath = contextSubPath; }

	public String getSearchLoginId() {
		return searchLoginId;
	}

	public void setSearchLoginId(String searchLoginId) {
		this.searchLoginId = searchLoginId;
	}

	public String getSearchNm() {
		return searchNm;
	}

	public void setSearchNm(String searchNm) {
		this.searchNm = searchNm;
	}

	public String getSearchPhone() {
		return searchPhone;
	}

	public void setSearchPhone(String searchPhone) {
		this.searchPhone = searchPhone;
	}

	public String getSearchRankCd() {
		return searchRankCd;
	}

	public void setSearchRankCd(String searchRankCd) {
		this.searchRankCd = searchRankCd;
	}

	public String getSearchRoleCd() {
		return searchRoleCd;
	}

	public void setSearchRoleCd(String searchRoleCd) {
		this.searchRoleCd = searchRoleCd;
	}

	public String getSearchUseYn() {
		return searchUseYn;
	}

	public void setSearchUseYn(String searchUseYn) {
		this.searchUseYn = searchUseYn;
	}

	public String getSearchDelYn() {
		return searchDelYn;
	}

	public void setSearchDelYn(String searchDelYn) {
		this.searchDelYn = searchDelYn;
	}

	@Override
	public String toString() {
		return "UserDTO [searchLoginId=" + searchLoginId + ", searchNm=" + searchNm + ", searchPhone=" + searchPhone
				+ ", searchRankCd=" + searchRankCd + ", searchRoleCd=" + searchRoleCd + ", searchApproveYn="
				+ searchApproveYn + ", searchUseYn=" + searchUseYn + ", searchDelYn=" + searchDelYn + ", assignments="
				+ assignments + ", assignmentYear=" + Arrays.toString(assignmentYear) + ", assignmentOrgId="
				+ Arrays.toString(assignmentOrgId) + ", id=" + id + ", loginId=" + loginId + ", approveYn=" + approveYn
				+ ", loginPw=" + loginPw + ", nm=" + nm + ", birth=" + birth + ", gender=" + gender + ", phone=" + phone
				+ ", orgNm=" + orgNm + ", orgYear=" + orgYear + ", orgPath=" + orgPath + ", orgId=" + orgId
				+ ", rankCd=" + rankCd + ", rankNm=" + rankNm + ", roleCd=" + roleCd + ", roleNm=" + roleNm
				+ ", typeCd=" + typeCd + ", typeNm=" + typeNm + ", searchTypeCd=" + searchTypeCd + ", comment="
				+ comment + ", contextSubPath=" + contextSubPath + "]";
	}


}