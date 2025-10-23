package com.spring.recruit.service;

import com.spring.recruit.vo.RecruitVo;

public interface RecruitService {
	public RecruitVo validateLoginOnly(RecruitVo recruitVo) throws Exception;
	
	public RecruitVo getFullRecruitFormBySeq(Long seq) throws Exception;
	
	public Long saveRecruitForm(RecruitVo recruitVo) throws Exception;
	
	public void updateRecruitForm(RecruitVo recruitVo) throws Exception;
	
	public void saveRecruit(RecruitVo recruitVo) throws Exception;
	
	public void submitRecruitForm(RecruitVo recruitVo) throws Exception;

	public void saveAdditionalInfo(RecruitVo recruitVo) throws Exception;
}
