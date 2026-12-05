package com.yesys.prprt;

import com.yesys.comm.PageDTO;

public class PrprtDTO extends PageDTO {
	public PrprtDTO() {
		super();
	}

	public PrprtDTO(int page, int totalRecordCount, String contextSubPath) {
		super(page, totalRecordCount, contextSubPath);
	}

	private String searchPrprtKey;
	private String searchPrprtValue;
	private String searchDefaultValue;
	private String searchUseYn;
	private String searchDelYn;

	private String prprtKey;
	private String prprtValue;
	private String defaultValue;
	private String comment;

	public String getComment() { return comment; }
	public void setComment(String comment) { this.comment = comment; }

	public String getPrprtKey() {
		return prprtKey;
	}

	public void setPrprtKey(String prprtKey) {
		this.prprtKey = prprtKey;
	}

	public String getPrprtValue() {
		return prprtValue;
	}

	public void setPrprtValue(String prprtValue) {
		this.prprtValue = prprtValue;
	}

	public String getDefaultValue() {
		return defaultValue;
	}

	public void setDefaultValue(String defaultValue) {
		this.defaultValue = defaultValue;
	}

	public String getSearchPrprtKey() {
		return searchPrprtKey;
	}

	public void setSearchPrprtKey(String searchPrprtKey) {
		this.searchPrprtKey = searchPrprtKey;
	}

	public String getSearchPrprtValue() {
		return searchPrprtValue;
	}

	public void setSearchPrprtValue(String searchPrprtValue) {
		this.searchPrprtValue = searchPrprtValue;
	}

	public String getSearchDefaultValue() {
		return searchDefaultValue;
	}

	public void setSearchDefaultValue(String searchDefaultValue) {
		this.searchDefaultValue = searchDefaultValue;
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