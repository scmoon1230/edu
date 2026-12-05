package com.yesys.code;

import com.yesys.comm.PageDTO;

public class CodeDTO extends PageDTO {
	public CodeDTO() {
		super();
	}

	public CodeDTO(int page, int totalRecordCount, String contextSubPath) {
		super(page, totalRecordCount, contextSubPath);
	}

	private String searchGrp;
	private String searchCd;
	private String searchNm;
	private String searchSort;
	private String searchUseYn;
	private String searchDelYn;

	private String grp;
	private String cd;
	private String nm;
	private String sort;
	public String getGrp() {
		return grp;
	}

	public void setGrp(String grp) {
		this.grp = grp;
	}

	public String getCd() {
		return cd;
	}

	public void setCd(String cd) {
		this.cd = cd;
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

	public String getSearchGrp() {
		return searchGrp;
	}

	public void setSearchGrp(String searchGrp) {
		this.searchGrp = searchGrp;
	}

	public String getSearchCd() {
		return searchCd;
	}

	public void setSearchCd(String searchCd) {
		this.searchCd = searchCd;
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