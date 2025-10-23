package com.spring.recruit.vo;

import java.util.Date;

public class CertificateVo {
	private Long certSeq;
	private Long seq;
	private String qualifiedName;
	private Date acquDate;
	private String organizeName;
	public Long getCertSeq() {
		return certSeq;
	}
	public void setCertSeq(Long certSeq) {
		this.certSeq = certSeq;
	}
	public Long getSeq() {
		return seq;
	}
	public void setSeq(Long seq) {
		this.seq = seq;
	}
	public String getQualifiedName () {
		return qualifiedName;
	}
	public void setQualifiedName(String qualifiedName) {
		this.qualifiedName = qualifiedName;
	}
	public Date getAcquDate() {
		return acquDate;
	}
	public void setAcquDate(Date acquDate) {
		this.acquDate = acquDate;
	}
	public String getOrganizeName() {
		return organizeName;
	}
	public void setOrganizeName(String organizeName) {
		this.organizeName = organizeName;
	}
	
}
