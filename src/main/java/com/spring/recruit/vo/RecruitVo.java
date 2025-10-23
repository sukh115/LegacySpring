package com.spring.recruit.vo;

import java.util.Date;
import java.util.List;

public class RecruitVo {
	private Long seq;
	private String name;
	private Date birth;
	private String gender;
	private String phone;
	private String  email;
	private String addr;
	private String location;
	private String workType;
	private String submit;
	
    private List<EducationVo> educationList;
    private List<CareerVo> careerList;
    private List<CertificateVo> certificateList;
	
	public Long getSeq() {
		return seq;
	}
	public void setSeq(Long seq) {
		this.seq = seq;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public Date getBirth() {
		return birth;
	}
	public void setBirth(Date birth) {
		this.birth = birth;
	}
	public String getPhone() {
		return phone;
	}
	public void setPhone(String phone) {
		this.phone = phone;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getAddr() {
		return addr;
	}
	public void setAddr(String addr) {
		this.addr = addr;
	}
	public String getLocation() {
		return location;
	}
	public void setLocation(String location) {
		this.location = location;
	}
	public String getWorkType() {
		return workType;
	}
	public void setWorkType(String workType) {
		this.workType = workType;
	}
	public String getSubmit() {
		return submit;
	}
	public void setSubmit(String submit) {
		this.submit = submit;
	}
	public String getGender() {
		return gender;
	}
	public void setGender(String gender) {
		this.gender = gender;
	}
	public List<EducationVo> getEducationList() {
		return educationList;
	}
	public void setEducationList(List<EducationVo> educationList) {
		this.educationList = educationList;
	}
	public List<CareerVo> getCareerList() {
		return careerList;
	}
	public void setCareerList(List<CareerVo> careerList) {
		this.careerList = careerList;
	}
	public List<CertificateVo> getCertificateList() {
		return certificateList;
	}
	public void setCertificateList(List<CertificateVo> certificateList) {
		this.certificateList = certificateList;
	}

}