package com.spring.recruit.dao;

import java.util.List;

import com.spring.recruit.vo.EducationVo;

public interface EducationDao {

	public List<EducationVo> selectEducations(long seq) throws Exception;
	
	public int insertEducation(EducationVo educationVo) throws Exception;
	
	void deleteEducationsBySeq(Long seq) throws Exception;
	
	void deleteEducation(long eduSeq) throws Exception;
	
	int updateEducation(EducationVo educationVo) throws Exception;

}
