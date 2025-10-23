package com.spring.recruit.dao.impl;

import java.util.List;

import org.apache.ibatis.session.SqlSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.spring.recruit.dao.CareerDao;
import com.spring.recruit.vo.CareerVo;

@Repository
public class CareerDaoImpl implements CareerDao {
	
	@Autowired
	private SqlSession sqlSession;

	@Override
	public List<CareerVo> selectCareers(long seq) throws Exception {
		return sqlSession.selectList("career.selectCareers",seq);
	}
	
	@Override
	public int insertCareer(CareerVo careerVo) throws Exception {
		return sqlSession.insert("career.insertCareer", careerVo);
	}

	@Override
	public void deleteCareer(long carSeq) throws Exception {
		sqlSession.delete("career.deleteCareer", carSeq);
	}

	@Override
	public void deleteCareersBySeq(long seq) throws Exception {
		sqlSession.delete("career.deleteCareersBySeq", seq);
	}

	@Override
	public int updateCareer(CareerVo careerVo) throws Exception {
		return sqlSession.update("career.updateCareer", careerVo);
	}


}