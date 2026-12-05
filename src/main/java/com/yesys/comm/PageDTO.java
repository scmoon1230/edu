package com.yesys.comm;

public class PageDTO extends CommDTO {

    // Attachment summary for list rows; sizes are stored in KB.
    private int attachmentCount;
    private long attachmentTotalKb;
    public int getAttachmentCount() { return attachmentCount; }
    public void setAttachmentCount(int attachmentCount) { this.attachmentCount = attachmentCount; }
    public long getAttachmentTotalKb() { return attachmentTotalKb; }
    public void setAttachmentTotalKb(long attachmentTotalKb) { this.attachmentTotalKb = attachmentTotalKb; }

	private int page = 1;			// 현재 페이지 번호 (기본값: 1)
	private int pageSize = 10;		// 하단에 표시할 페이지 번호 개수 (1 2 3 4 5)
	private int recordPerPage = 10;	// 페이지당 출력할 게시글 수

	private int totalRecordCount;	// 전체 게시글 수
	private int totalPageCount;		// 전체 페이지 수
	private int startPage;			// 시작 페이지 번호
	private int endPage;			// 끝 페이지 번호
	private boolean prev;			// 이전 버튼 활성화 여부
	private boolean next;			// 다음 버튼 활성화 여부

	private String sortField = "";
	private String sortDirection = "asc";

	public PageDTO() {}

	public PageDTO(int page, int totalRecordCount, String contextSubPath) {
		this(page, totalRecordCount, contextSubPath, 0);
	}

	public PageDTO(int page, int totalRecordCount, String contextSubPath, int requestedRecordPerPage) {
		this.recordPerPage = requestedRecordPerPage;
		this.page = page <= 0 ? 1 : page;
		this.totalRecordCount = totalRecordCount;
		calculate(contextSubPath);
	}

	private void calculate(String contextSubPath) {
		if ("m".equalsIgnoreCase(contextSubPath)) {
			this.recordPerPage = com.yesys.prprt.PrprtCache.getRecordPerPageOptions(contextSubPath).contains(recordPerPage) ? recordPerPage : com.yesys.prprt.PrprtCache.getRecordPerPageOptions(contextSubPath).get(0);
			this.pageSize = 1;
		} else if ("w".equalsIgnoreCase(contextSubPath)) {
			this.recordPerPage = com.yesys.prprt.PrprtCache.getRecordPerPageOptions(contextSubPath).contains(recordPerPage) ? recordPerPage : com.yesys.prprt.PrprtCache.getRecordPerPageOptions(contextSubPath).get(0);
			this.pageSize = 20;
		} else {
			this.recordPerPage = 10; // 기본값
			this.pageSize = 10; // 기본값
		}

		// 전체 페이지 수 계산
		this.totalPageCount = (int) Math.ceil((double) totalRecordCount / recordPerPage);

		// 현재 페이지가 전체 페이지 수보다 크면 마지막 페이지로 조정
		if (this.page > this.totalPageCount && this.totalPageCount > 0) {
			this.page = this.totalPageCount;
		}

		// 끝 페이지 및 시작 페이지 계산
		this.endPage = (int) (Math.ceil((double) this.page / pageSize)) * pageSize;
		this.startPage = this.endPage - pageSize + 1;

		if (this.endPage > this.totalPageCount) {
			this.endPage = this.totalPageCount;
		}

		// 이전/다음 버튼 활성화 조건
		this.prev = this.startPage > 1;
		this.next = this.endPage < this.totalPageCount;
	}

	// MyBatis LIMIT 계산용 (OFFSET = (page - 1) * recordPerPage)
	public int getOffset() {
		return (this.page - 1) * recordPerPage;
	}

	// Getters and Setters
	public int getPage() { return page; }
	public void setPage(int page) { this.page = page; }

	public int getRecordPerPage() { return recordPerPage; }
	public void setRecordPerPage(int recordPerPage) { this.recordPerPage = recordPerPage; }

	public int getTotalRecordCount() { return totalRecordCount; }
	public int getTotalPageCount() { return totalPageCount; }
	public int getStartPage() { return startPage; }
	public int getEndPage() { return endPage; }
	public boolean isPrev() { return prev; }
	public boolean isNext() { return next; }

	public String getSortField() { return sortField; }
	public void setSortField(String sortField) {
		this.sortField = sortField;
	}
	public String getSortDirection() { return sortDirection; }
	public void setSortDirection(String sortDirection) {
		this.sortDirection = "desc".equalsIgnoreCase(sortDirection) ? "desc" : "asc";
	}


}