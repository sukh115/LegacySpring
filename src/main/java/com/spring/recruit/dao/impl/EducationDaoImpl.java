package com.spring.recruit.dao.impl;

import java.util.List;

import org.apache.ibatis.session.SqlSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.spring.recruit.dao.EducationDao;
import com.spring.recruit.vo.EducationVo;

@Repository
public class EducationDaoImpl implements EducationDao{

	@Autowired
	private SqlSession sqlSession;
	
	@Override
	public List<EducationVo> selectEducations(long seq) throws Exception {
		return sqlSession.selectList("education.selectEducations", seq);
	}
	
	@Override
	public int insertEducation(EducationVo educationVo) throws Exception {
		return sqlSession.insert("education.insertEducation", educationVo);
	}

	@Override
	public void deleteEducation(long eduSeq) throws Exception {
		sqlSession.delete("education.deleteEducation", eduSeq);
	}

	@Override
	public void deleteEducationsBySeq(Long seq) throws Exception {
		sqlSession.delete("education.deleteEducationsBySeq", seq);
	}

	@Override
	public int updateEducation(EducationVo educationVo) throws Exception {
		return sqlSession.update("education.updateEducation", educationVo);
	}
}
