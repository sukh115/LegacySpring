package com.spring.recruit.dao.impl;

import java.util.List;

import org.apache.ibatis.session.SqlSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.spring.recruit.dao.CertificateDao;
import com.spring.recruit.vo.CertificateVo;

@Repository
public class CertificateDaoImpl implements CertificateDao {

	@Autowired
	private SqlSession sqlSession;
	
	@Override
	public List<CertificateVo> selectCertificates(long seq) throws Exception {
		return sqlSession.selectList("certificate.selectCertificates", seq);
	}

	@Override
	public int insertCertificate(CertificateVo certificateVo) throws Exception {
		return sqlSession.insert("certificate.insertCertificate", certificateVo);
	}
	
	@Override
	public void deleteCertificate(long certSeq) throws Exception {
		sqlSession.delete("certificate.deleteCertificate", certSeq);
	}

	@Override
	public void deleteCertificatesBySeq(long seq) throws Exception {
		sqlSession.delete("certificate.deleteCertificatesBySeq", seq);
	}

	@Override
	public int updateCertificate(CertificateVo certificateVo) throws Exception {
		return sqlSession.update("certificate.updateCertificate", certificateVo);
	}

	

}
