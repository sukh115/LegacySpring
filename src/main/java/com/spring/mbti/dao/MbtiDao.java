package com.spring.mbti.dao;

import java.util.List;

import com.spring.mbti.vo.MbtiVo;
import com.spring.mbti.vo.PageVo;

public interface MbtiDao {

	public List<MbtiVo> selectMbtiList(PageVo pageVo) throws Exception;

}
