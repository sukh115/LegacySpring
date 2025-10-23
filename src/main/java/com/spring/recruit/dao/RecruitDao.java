package com.spring.recruit.dao;

import com.spring.recruit.vo.RecruitVo;

public interface RecruitDao {
	public RecruitVo validateLogin(RecruitVo recruitVo) throws Exception;
	
	public RecruitVo selectRecruitBySeq(Long seq) throws Exception;
	
	public int insertRecruit(RecruitVo recruitVo) throws Exception;
	
	public int updateRecruit(RecruitVo recruitVo) throws Exception;
	
	public int updateSubmitStatus(Long seq) throws Exception;
}
