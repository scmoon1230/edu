package com.yesys.org;

import com.yesys.comm.PageDTO;

public class OrgDTO extends PageDTO {
	public OrgDTO() {
		super();
	}

	public OrgDTO(int page, int totalRecordCount, String contextSubPath) {
		super(page, totalRecordCount, contextSubPath);
	}

	private String year;
    private String searchYear;
    public String getYear() { return year; }
    public void setYear(String year) { this.year = year; }
    public String getSearchYear() { return searchYear; }
    public void setSearchYear(String year) { this.searchYear = year; }
    private String searchParentId;
	private String searchId;
	private String searchNm;
	private String searchSort;
	private String searchUseYn;
	private String searchDelYn;

	private String parentId;
    private String parentNm;
    public String getParentNm() { return parentNm; }
    public void setParentNm(String parentNm) { this.parentNm = parentNm; }
	private String id;
	private String nm;
	private String sort;
	private String comment;
	public String getComment() { return comment; }
	public void setComment(String comment) { this.comment = comment; }
	public String getParentId() {
		return parentId;
	}

	public void setParentId(String parentId) {
		this.parentId = parentId;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getNm() {
		return nm;
	}

	public void setNm(String nm) {
		this.nm = nm;
	}

	public String getSort() {
		return sort;
	}

	public void setSort(String sort) {
		this.sort = sort;
	}

	public String getSearchParentId() {
		return searchParentId;
	}

	public void setSearchParentId(String searchParentId) {
		this.searchParentId = searchParentId;
	}

	public String getSearchId() {
		return searchId;
	}

	public void setSearchId(String searchId) {
		this.searchId = searchId;
	}

	public String getSearchNm() {
		return searchNm;
	}

	public void setSearchNm(String searchNm) {
		this.searchNm = searchNm;
	}

	public String getSearchSort() {
		return searchSort;
	}

	public void setSearchSort(String searchSort) {
		this.searchSort = searchSort;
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
}