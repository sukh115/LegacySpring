package com.spring.recruit.vo;

import java.math.BigDecimal;
import java.util.Date;

public class CareerVo {
	private Long carSeq;
	private Long seq;
	private String compName;
	private String location;
	private Date startPeriod;
	private Date endPeriod;
	private String task;
	private BigDecimal salary;
	
	public Long getCarSeq() {
		return carSeq;
	}
	public void setCarSeq(Long carSeq) {
		this.carSeq = carSeq;
	}
	public Long getSeq() {
		return seq;
	}
	public void setSeq(Long seq) {
		this.seq = seq;
	}
	public String getCompName() {
		return compName;
	}
	public void setCompName(String compName) {
		this.compName = compName;
	}
	public String getLocation() {
		return location;
	}
	public void setLocation(String location) {
		this.location = location;
	}
	public Date getStartPeriod() {
		return startPeriod;
	}
	public void setStartPeriod(Date startPeriod) {
		this.startPeriod = startPeriod;
	}
	public Date getEndPeriod() {
		return endPeriod;
	}
	public void setEndPeriod(Date endPeriod) {
		this.endPeriod = endPeriod;
	}
	public String getTask() {
		return task;
	}
	public void setTask(String task) {
		this.task = task;
	}
	public BigDecimal getSalary() {
		return salary;
	}
	public void setSalary(BigDecimal salary) {
		this.salary = salary;
	}
}
