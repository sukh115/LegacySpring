package com.spring.recruit.dao.impl;

import org.apache.ibatis.session.SqlSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.spring.recruit.dao.RecruitDao;
import com.spring.recruit.vo.RecruitVo;

@Repository
public class RecruitDaoImpl implements RecruitDao{
	
	@Autowired
	private	SqlSession sqlSession;

	@Override
	public RecruitVo validateLogin(RecruitVo recruitVo) throws Exception {
		
		return sqlSession.selectOne("recruit.login", recruitVo);
	}

	@Override
	public RecruitVo selectRecruitBySeq(Long seq) throws Exception {
		return sqlSession.selectOne("recruit.selectRecruitBySeq", seq);
	}

	@Override
	public int insertRecruit(RecruitVo recruitVo) throws Exception {
		return sqlSession.insert("recruit.insertRecruit", recruitVo);
	}
	
	@Override
	public int updateRecruit(RecruitVo recruitVo) throws Exception {
		return sqlSession.update("recruit.updateRecruit", recruitVo);
	}

	@Override
	public int updateSubmitStatus(Long seq) throws Exception {
		return sqlSession.update("recruit.updateSubmitStatus", seq);
	}


}


// 로그인(이름, 연락처 입력) >> jsp로 해당값 main으로 넘김requestpara형식으로 그걸 main에서 request.get으로 해당 칸에 자동입력 칸별로 입력후 저장하면 해당 사항들 DB에 저장 (저장 안하면 DB에 없어서 처음부터 다시) 
// >> 제출하면 수정 불가능 submit을 Y로 변경시키고 수정불가능 >> 제출 후 재 로그인 시 저장된 정보 불러오기(학력사항, 경력사항,희망연봉(회사내규로 고정), 희망근무지/근무형태 우측테이블에 출력
