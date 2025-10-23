package com.spring.mbti.vo;

public class PageVo {
	
	private int pageNo = 1;
	private int pageSize = 5;
	private String[] boardTypes;

	public int getPageNo() {
		return pageNo;
	}

	public void setPageNo(int pageNo) {
		this.pageNo = pageNo;
	}

	public int getPageSize() {
		return pageSize;
	}

	public void setPageSize(int pageSize) {
		this.pageSize = pageSize;
	}
	
    public String[] getBoardTypes() {
        return boardTypes;
    }
    
    public void setBoardTypes(String[] boardTypes) {
        this.boardTypes = boardTypes;
    }
}
