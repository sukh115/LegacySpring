package com.spring.recruit.dao;

import java.util.List;

import com.spring.recruit.vo.CareerVo;

public interface CareerDao {

	public List<CareerVo> selectCareers(long seq) throws Exception;
	
	public int insertCareer(CareerVo careerVo) throws Exception;
	
	void deleteCareer(long carSeq) throws Exception;
	
	void deleteCareersBySeq(long seq) throws Exception;
	
	int updateCareer(CareerVo careerVo) throws Exception;
}
