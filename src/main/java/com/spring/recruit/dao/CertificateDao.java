package com.spring.recruit.dao;

import java.util.List;

import com.spring.recruit.vo.CertificateVo;

public interface CertificateDao {

	public List<CertificateVo> selectCertificates(long seq) throws Exception;
	
	public int insertCertificate(CertificateVo certificateVo) throws Exception;
	
	void deleteCertificate(long certSeq) throws Exception;
	
	void deleteCertificatesBySeq(long seq) throws Exception;
	
	int updateCertificate(CertificateVo certificateVo) throws Exception;
}
