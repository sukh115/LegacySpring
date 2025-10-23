package com.spring.mbti.service;

import java.util.List;
import java.util.Map;

import com.spring.mbti.vo.MbtiVo;
import com.spring.mbti.vo.PageVo;

public interface MbtiService {
	

	public List<MbtiVo> selectMbtiList(PageVo pageVo) throws Exception;
	
	public Map<String, Integer> updateScores(Map<String, Integer> currentScores, Map<String, String> answers) throws Exception;
	
	String calculateMbtiType(Map<String, Integer> finalScores, List<String> mbtiOrder) throws Exception;

}
