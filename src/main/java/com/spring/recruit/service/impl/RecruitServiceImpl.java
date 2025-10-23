package com.spring.recruit.service.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.spring.recruit.dao.CareerDao;
import com.spring.recruit.dao.CertificateDao;
import com.spring.recruit.dao.EducationDao;
import com.spring.recruit.dao.RecruitDao;
import com.spring.recruit.service.RecruitService;
import com.spring.recruit.vo.CareerVo;
import com.spring.recruit.vo.CertificateVo;
import com.spring.recruit.vo.EducationVo;
import com.spring.recruit.vo.RecruitVo;

@Service
public class RecruitServiceImpl implements RecruitService{
	@Autowired
	private RecruitDao recruitDao;
	
	@Autowired
	private EducationDao educationDao;
	
	@Autowired
	private CareerDao careerDao;
	
	@Autowired
	private CertificateDao certificateDao;

	@Override
	public RecruitVo validateLoginOnly(RecruitVo recruitVo) throws Exception {
		return recruitDao.validateLogin(recruitVo);
	}

	// 로그인 후 데이터 호출
	@Override
	public RecruitVo getFullRecruitFormBySeq(Long seq) throws Exception {
	    RecruitVo recruitInfo = recruitDao.selectRecruitBySeq(seq); 
	    
	    if (recruitInfo == null) {
	        return null;
	    }
	    
	    List<EducationVo> eduList = educationDao.selectEducations(seq);
	    List<CareerVo> carList = careerDao.selectCareers(seq);
	    List<CertificateVo> certList = certificateDao.selectCertificates(seq);
	    
        recruitInfo.setEducationList(eduList);
        recruitInfo.setCareerList(carList);
        recruitInfo.setCertificateList(certList);
	    
	    return recruitInfo; 
	}

	// 저장
	@Transactional(rollbackFor = Exception.class)
	@Override
	public Long saveRecruitForm(RecruitVo recruitVo) throws Exception {
		validateRecruitForm(recruitVo);
		
		recruitDao.insertRecruit(recruitVo);
		Long recruitSeq = recruitVo.getSeq();
		
		saveAllLists(recruitSeq, recruitVo);

		return recruitSeq;
	}

	// 수정
	@Transactional(rollbackFor = Exception.class)
	@Override
	public void updateRecruitForm(RecruitVo recruitVo) throws Exception {
		Long seq = recruitVo.getSeq();

	    RecruitVo currentStatus = recruitDao.selectRecruitBySeq(seq);
	    if ("Y".equals(currentStatus.getSubmit())) {
	        throw new Exception("이미 최종 제출된 지원서는 수정할 수 없습니다.");
	    }
		
		validateRecruitForm(recruitVo);
		
		if(isRecruitChanged(currentStatus, recruitVo)) {
			recruitDao.updateRecruit(recruitVo);
		}
		
	    
	    updateEducations(seq, recruitVo.getEducationList());
	    updateCareers(seq, recruitVo.getCareerList());
	    updateCertificates(seq, recruitVo.getCertificateList());
	   

	}
	
//	private void updateRecruits(Long seq, RecruitVo recruitVo) throws Exception {
//		if(recruitVo == null) {
//			recruitVo = new RecruitVo();
//		}
//		
//		RecruitVo recruit = recruitDao.selectRecruitBySeq(seq);
//		
//		Map<Long, RecruitVo> recMap = new HashMap<Long, RecruitVo>();
//		if(recruit != null) {
//			recMap.put(seq, recruit);
//		}
//		
//		RecruitVo toInsert = new RecruitVo();
//		RecruitVo toupdate = new RecruitVo();
//		
//		Long processedIds = new 
//	}
	
	private void updateEducations(Long seq, List<EducationVo> newList) throws Exception {
	    if (newList == null) {
	        newList = new ArrayList<EducationVo>();
	    }
	    
	    // DB에서 해당 리스트 조회해서 맵으로 저장
	    List<EducationVo> eduList = educationDao.selectEducations(seq);
	    
	    Map<Long, EducationVo> eduMap = new HashMap<Long, EducationVo>();
	    for (EducationVo e : eduList) {
	        if (e.getEduSeq() != null) {
	            eduMap.put(e.getEduSeq(), e);
	        }
	    }
	    
	    List<EducationVo> toInsert = new ArrayList<EducationVo>();
	    List<EducationVo> toUpdate = new ArrayList<EducationVo>();
	    Set<Long> processedIds = new HashSet<Long>();
	    
	    // 시퀀스 값이 없으면 insert로, 있으면 DB랑 비교해서 변화가 있으면 update로, 없으면 유지, 작업 완료한 값들 processeIds에 저장
	    for (EducationVo newEdu : newList) {
	        newEdu.setSeq(seq);
	        
	        if (newEdu.getEduSeq() == null) {
	            toInsert.add(newEdu);
	        } else {
	            EducationVo existing = eduMap.get(newEdu.getEduSeq());
	            if (existing != null) {
	                if (isEducationChanged(existing, newEdu)) {
	                    toUpdate.add(newEdu);
	                }
	                processedIds.add(newEdu.getEduSeq());
	            }
	        }
	    }
	    
	    // processeIds에 없는 데이터는 삭제
	    List<Long> toDelete = new ArrayList<Long>();
	    for (Long eduSeq : eduMap.keySet()) {
	        if (!processedIds.contains(eduSeq)) {
	            toDelete.add(eduSeq);
	        }
	    }
	    
	    for (EducationVo edu : toInsert) {
	        educationDao.insertEducation(edu);
	    }
	    for (EducationVo edu : toUpdate) {
	        educationDao.updateEducation(edu);
	    }
	    for (Long eduSeq : toDelete) {
	        educationDao.deleteEducation(eduSeq);
	    }
	}
	
	// 경력 수정 삭제 삽입
	private void updateCareers(Long seq, List<CareerVo> newList) throws Exception {
	    if (newList == null) {
	        newList = new ArrayList<CareerVo>();
	    }
	    
	    List<CareerVo> filteredList = new ArrayList<CareerVo>();
	    for (CareerVo career : newList) {
	        if (!isCareerEmpty(career)) {
	            filteredList.add(career);
	        }
	    }
	    newList = filteredList;
	    
	    List<CareerVo> carList = careerDao.selectCareers(seq);
	    
	    Map<Long, CareerVo> carMap = new HashMap<Long, CareerVo>();
	    for (CareerVo e : carList) {
	        if (e.getCarSeq() != null) {
	        	carMap.put(e.getCarSeq(), e);
	        }
	    }
	    
	    List<CareerVo> toInsert = new ArrayList<CareerVo>();
	    List<CareerVo> toUpdate = new ArrayList<CareerVo>();
	    Set<Long> processedIds = new HashSet<Long>();
	    
	    for (CareerVo newCar : newList) {
	    	newCar.setSeq(seq);
	        
	        if (newCar.getCarSeq() == null) {
	            toInsert.add(newCar);
	        } else {
	        	CareerVo existing = carMap.get(newCar.getCarSeq());
	            if (existing != null) {
	                if (isCareerChanged(existing, newCar)) {
	                    toUpdate.add(newCar);
	                }
	                processedIds.add(newCar.getCarSeq());
	            } else {
					newCar.setCarSeq(null);
					toInsert.add(newCar);
				}
	        }
	    }
	    
	    List<Long> toDelete = new ArrayList<Long>();
	    for (Long eduSeq : carMap.keySet()) {
	        if (!processedIds.contains(eduSeq)) {
	            toDelete.add(eduSeq);
	        }
	    }
	    
	    for (CareerVo car : toInsert) {
	    	careerDao.insertCareer(car);
	    }
	    for (CareerVo car : toUpdate) {
	        careerDao.updateCareer(car);
	    }
	    for (Long carSeq : toDelete) {
	        careerDao.deleteCareer(carSeq);
	    }
	}
	
	// 자격증 수정 삭제 삽입
	private void updateCertificates(Long seq, List<CertificateVo> newList) throws Exception {
	    if (newList == null) {
	        newList = new ArrayList<CertificateVo>();
	    }
	    
	    List<CertificateVo> filteredList = new ArrayList<CertificateVo>();
	    for (CertificateVo cert : newList) {
	        if (!isCertificateEmpty(cert)) {
	            filteredList.add(cert);
	        }
	    }
	    newList = filteredList;
	    
	    List<CertificateVo> certList = certificateDao.selectCertificates(seq);
	    
	    Map<Long, CertificateVo> certMap = new HashMap<Long, CertificateVo>();
	    for (CertificateVo e : certList) {
	        if (e.getCertSeq() != null) {
	            certMap.put(e.getCertSeq(), e);
	        }
	    }
	    
	    List<CertificateVo> toInsert = new ArrayList<CertificateVo>();
	    List<CertificateVo> toUpdate = new ArrayList<CertificateVo>();
	    Set<Long> processedIds = new HashSet<Long>();
	    
	    for (CertificateVo newCert : newList) {
	    	newCert.setSeq(seq);
	        
	        if (newCert.getCertSeq() == null) {
	            toInsert.add(newCert);
	        } else {
	        	CertificateVo existing = certMap.get(newCert.getCertSeq());
	            if (existing != null) {
	                if (isCertificateChanged(existing, newCert)) {
	                    toUpdate.add(newCert);
	                }
	                processedIds.add(newCert.getCertSeq());
	            } else {
					newCert.setCertSeq(null);
					toInsert.add(newCert);
				}
	        }
	    }
	    
	    List<Long> toDelete = new ArrayList<Long>();
	    for (Long certSeq : certMap.keySet()) {
	        if (!processedIds.contains(certSeq)) {
	            toDelete.add(certSeq);
	        }
	    }
	    
	    for (CertificateVo cert : toInsert) {
	    	certificateDao.insertCertificate(cert);
	    }
	    for (CertificateVo cert : toUpdate) {
	    	certificateDao.updateCertificate(cert);
	    }
	    for (Long certSeq : toDelete) {
	    	certificateDao.deleteCertificate(certSeq);
	    }
	}
	
	// 저장
	@Transactional(rollbackFor = Exception.class)
	@Override
	public void saveRecruit(RecruitVo recruitVo) throws Exception{
	    if (recruitVo.getSeq() == null) {
	        this.saveRecruitForm(recruitVo);
	    } else {
	        this.updateRecruitForm(recruitVo);
	    }
	}
	
	// 제출
	@Transactional(rollbackFor = Exception.class)
	@Override
	public void submitRecruitForm(RecruitVo recruitVo) throws Exception {
	    if (recruitVo.getSeq() == null) {
	        this.saveRecruitForm(recruitVo);
	    } else {
	        this.updateRecruitForm(recruitVo);
	    }

	    recruitDao.updateSubmitStatus(recruitVo.getSeq());
	}

	// 제출후 추가 정보 입력
	@Transactional(rollbackFor = Exception.class)
	@Override
	public void saveAdditionalInfo(RecruitVo recruitVo) throws Exception {
	    Long seq = recruitVo.getSeq();
	    
	    RecruitVo currentStatus = recruitDao.selectRecruitBySeq(seq);
	    if (!"Y".equals(currentStatus.getSubmit())) {
	        throw new Exception("제출된 지원서만 추가 정보를 입력할 수 있습니다.");
	    }
	    
	    validateAdditionalInfo(recruitVo);
	    saveAllLists(seq, recruitVo);
	}

	// 모든 리스트 저장
	private void saveAllLists(Long seq, RecruitVo recruitVo) throws Exception {
		saveEducationList(seq, recruitVo.getEducationList());
		saveCareerList(seq, recruitVo.getCareerList());
		saveCertificateList(seq, recruitVo.getCertificateList());
	}
	
	// 학력 저장
	private void saveEducationList(Long seq, List<EducationVo> educationList) throws Exception {
	    if (educationList != null && !educationList.isEmpty()) {
	        for (EducationVo edu : educationList) {
	            edu.setSeq(seq);
	            educationDao.insertEducation(edu);
	        }
	    }
	}

	// 경력 저장
	private void saveCareerList(Long seq, List<CareerVo> careerList) throws Exception {
	    if (careerList != null && !careerList.isEmpty()) {
	        for (CareerVo car : careerList) {
	            car.setSeq(seq);
	            careerDao.insertCareer(car);
	        }
	    }
	}

	// 자격증 저장
	private void saveCertificateList(Long seq, List<CertificateVo> certificateList) throws Exception {
	    if (certificateList != null && !certificateList.isEmpty()) {
	        for (CertificateVo cert : certificateList) {
	            cert.setSeq(seq);
	            certificateDao.insertCertificate(cert);
	        }
	    }
	}

	// 기존 리스트 삭제
//	private void deleteAllLists(Long seq) throws Exception {
//	    educationDao.deleteEducationsBySeq(seq);
//	    careerDao.deleteCareersBySeq(seq);
//	    certificateDao.deleteCertificatesBySeq(seq);
//	}
	
	// 입사지원서 검증
	private void validateRecruitForm(RecruitVo recruitVo) throws Exception {
		validateBasicInfo(recruitVo);
		validateEducationList(recruitVo.getEducationList());
		validateDateLogic(recruitVo);
		
		// 경력과 자격증은 선택사항
		if (recruitVo.getCareerList() != null && !recruitVo.getCareerList().isEmpty()) {
			validateCareerList(recruitVo.getCareerList());
		}
		
		if (recruitVo.getCertificateList() != null && !recruitVo.getCertificateList().isEmpty()) {
			validateCertificateList(recruitVo.getCertificateList());
		}
	}
	
	// 추가 정보 검증
	private void validateAdditionalInfo(RecruitVo recruitVo) throws Exception {
		if (recruitVo.getEducationList() != null && !recruitVo.getEducationList().isEmpty()) {
			validateEducationList(recruitVo.getEducationList());
		}
		
		if (recruitVo.getCareerList() != null && !recruitVo.getCareerList().isEmpty()) {
			validateCareerList(recruitVo.getCareerList());
		}
		
		if (recruitVo.getCertificateList() != null && !recruitVo.getCertificateList().isEmpty()) {
			validateCertificateList(recruitVo.getCertificateList());
		}
		
		validateDateLogicForAdditional(recruitVo);
	}
	
	// 날짜 논리 검증
	private void validateDateLogic(RecruitVo recruitVo) throws Exception {
		Date birth = recruitVo.getBirth();
		
		validateBirthDateLogic(birth, recruitVo.getEducationList(), "학력");
		validateBirthDateLogic(birth, recruitVo.getCareerList(), "경력");
		
		validatePeriodLogic(recruitVo.getEducationList(), "학력");
		validatePeriodLogic(recruitVo.getCareerList(), "경력");
		
		validateOverlapLogic(recruitVo.getEducationList(), "학력");
		validateOverlapLogic(recruitVo.getCareerList(), "경력");
	}
	
	// 추가 입력 날짜 검증
	private void validateDateLogicForAdditional(RecruitVo recruitVo) throws Exception {
		RecruitVo existingData = recruitDao.selectRecruitBySeq(recruitVo.getSeq());
		Date birth = existingData.getBirth();
		
		validateBirthDateLogic(birth, recruitVo.getEducationList(), "학력");
		validateBirthDateLogic(birth, recruitVo.getCareerList(), "경력");
		validatePeriodLogic(recruitVo.getEducationList(), "학력");
		validatePeriodLogic(recruitVo.getCareerList(), "경력");
	}
	
	// 생년월일보다 이전 날짜 체크
	private void validateBirthDateLogic(Date birth, List<?> list, String listName) throws Exception {
		if (list == null || list.isEmpty() || birth == null) {
			return;
		}
		
		for (int i = 0; i < list.size(); i++) {
			Object item = list.get(i);
			Date startDate = null;
			Date endDate = null;
			Date acquDate = null;
			
			if (item instanceof EducationVo) {
				EducationVo edu = (EducationVo) item;
				startDate = edu.getStartPeriod();
				endDate = edu.getEndPeriod();
			} else if (item instanceof CareerVo) {
				CareerVo car = (CareerVo) item;
				startDate = car.getStartPeriod();
				endDate = car.getEndPeriod();
			} else if (item instanceof CertificateVo) {
				CertificateVo cer = (CertificateVo) item;
				acquDate = cer.getAcquDate();
			}
			
			if (startDate != null && startDate.before(birth)) {
				throw new Exception(listName + " " + (i + 1) + "번째: 시작일이 생년월일보다 이전일 수 없습니다.");
			}
			
			if (endDate != null && endDate.before(birth)) {
				throw new Exception(listName + " " + (i + 1) + "번째: 종료일이 생년월일보다 이전일 수 없습니다.");
			}
			
			if (acquDate !=null && acquDate.before(birth)) {
				throw new Exception(listName + " " + (i + 1) + "번째: 취득일이 생년월일보다 이전일 수 없습니다.");
			}
		}
	}
	
	// 시작일 <= 종료일 검증
	private void validatePeriodLogic(List<?> list, String listName) throws Exception {
		if (list == null || list.isEmpty()) {
			return;
		}
		
		for (int i = 0; i < list.size(); i++) {
			Object item = list.get(i);
			Date startDate = null;
			Date endDate = null;
			
			if (item instanceof EducationVo) {
				EducationVo edu = (EducationVo) item;
				startDate = edu.getStartPeriod();
				endDate = edu.getEndPeriod();
			} else if (item instanceof CareerVo) {
				CareerVo car = (CareerVo) item;
				startDate = car.getStartPeriod();
				endDate = car.getEndPeriod();
			}
			
			if (startDate != null && endDate != null && startDate.after(endDate)) {
				throw new Exception(listName + " " + (i + 1) + "번째: 시작일은 종료일보다 이전이어야 합니다.");
			}
		}
	}
	
	// 기간 중복 검증
	private void validateOverlapLogic(List<?> list, String listName) throws Exception {
		if (list == null || list.size() < 2) {
			return;
		}
		
		List<DateRange> periods = new ArrayList<DateRange>();
		
		for (Object item : list) {
			Date startDate = null;
			Date endDate = null;
			
			if (item instanceof EducationVo) {
				EducationVo edu = (EducationVo) item;
				startDate = edu.getStartPeriod();
				endDate = edu.getEndPeriod();
			} else if (item instanceof CareerVo) {
				CareerVo car = (CareerVo) item;
				startDate = car.getStartPeriod();
				endDate = car.getEndPeriod();
			}
			
			if (startDate != null && endDate != null) {
				periods.add(new DateRange(startDate, endDate));
			}
		}
		
		Collections.sort(periods, new java.util.Comparator<DateRange>() {
			public int compare(DateRange r1, DateRange r2) {
				return r1.start.compareTo(r2.start);
			}
		});
		
		for (int i = 1; i < periods.size(); i++) {
			if (periods.get(i).start.before(periods.get(i - 1).end)) {
				throw new Exception(listName + " 기간이 서로 겹칩니다. 날짜를 확인해주세요.");
			}
		}
	}
	
	// 날짜 범위 클래스
	private static class DateRange {
		Date start;
		Date end;
		
		DateRange(Date start, Date end) {
			this.start = start;
			this.end = end;
		}
	}

	// 기본 정보 검증
	private void validateBasicInfo(RecruitVo recruitVo) throws Exception {
		if (recruitVo.getName() == null || recruitVo.getName().trim().isEmpty()) {
			throw new Exception("이름은 필수 입력 항목입니다.");
		}
		
		if (recruitVo.getBirth() == null) {
			throw new Exception("생년월일은 필수 입력 항목입니다.");
		}
		
		if (recruitVo.getGender() == null || recruitVo.getGender().trim().isEmpty()) {
			throw new Exception("성별은 필수 입력 항목입니다.");
		}
		
		if (recruitVo.getPhone() == null || recruitVo.getPhone().trim().isEmpty()) {
			throw new Exception("연락처는 필수 입력 항목입니다.");
		}
		
		if (recruitVo.getEmail() == null || recruitVo.getEmail().trim().isEmpty()) {
			throw new Exception("이메일은 필수 입력 항목입니다.");
		}
		
		if (recruitVo.getAddr() == null || recruitVo.getAddr().trim().isEmpty()) {
			throw new Exception("주소는 필수 입력 항목입니다.");
		}
		
		if (recruitVo.getLocation() == null || recruitVo.getLocation().trim().isEmpty()) {
			throw new Exception("희망근무지는 필수 입력 항목입니다.");
		}
		
		if (recruitVo.getWorkType() == null || recruitVo.getWorkType().trim().isEmpty()) {
			throw new Exception("희망직무는 필수 입력 항목입니다.");
		}
	}
	
	// 학력 검증
		private void validateEducationList(List<EducationVo> educationList) throws Exception {
			String gradePattern = "\\d\\.\\d{1,2}";
			
			if (educationList == null || educationList.isEmpty()) {
				throw new Exception("학력은 최소 1개 이상 입력해야 합니다.");
			}
			
			for (int i = 0; i < educationList.size(); i++) {
				EducationVo edu = educationList.get(i);
				int rowNum = i + 1;
				
				if (edu.getStartPeriod() == null) {
					throw new Exception("학력 " + rowNum + "번째: 시작일은 필수입니다.");
				}
				if (edu.getEndPeriod() == null) {
					throw new Exception("학력 " + rowNum + "번째: 종료일은 필수입니다.");
				}
				if (edu.getDivision() == null || edu.getDivision().trim().isEmpty()) {
					throw new Exception("학력 " + rowNum + "번째: 구분은 필수입니다.");
				}
				if (edu.getSchoolName() == null || edu.getSchoolName().trim().isEmpty()) {
					throw new Exception("학력 " + rowNum + "번째: 학교명은 필수입니다.");
				}
				if (edu.getLocation() == null || edu.getLocation().trim().isEmpty()) {
					throw new Exception("학력 " + rowNum + "번째: 소재지는 필수입니다.");
				}
				if (edu.getMajor() == null || edu.getMajor().trim().isEmpty()) {
					throw new Exception("학력 " + rowNum + "번째: 전공은 필수입니다.");
				}
				if (edu.getGrade() == null) {
					throw new Exception("학력 " + rowNum + "번째: 학점은 필수입니다.");
				}
				
				String gradeStr = edu.getGrade().toPlainString();
				if (!gradeStr.matches(gradePattern)) {
					throw new Exception("학력 " + rowNum + "번째: 학점은 '소수점.소수 1~2자리' 형식으로 입력해주세요. (예: 2.0, 4.5)");
				}
				
				double gradeValue = edu.getGrade().doubleValue();
				if (gradeValue < 0.0 || gradeValue > 4.5) {
					throw new Exception("학력 " + rowNum + "번째: 학점은 0.0에서 4.5 사이의 값이어야 합니다.");
				}
			}
		}
	
	// 경력 검증
	private void validateCareerList(List<CareerVo> careerList) throws Exception {
	    String taskPattern = "^[^/]+/[^/]+/[^/]+$";

	    for (int i = 0; i < careerList.size(); i++) {
	        CareerVo car = careerList.get(i);
	        int rowNum = i + 1;

	        boolean isRowEmpty = (car.getStartPeriod() == null) &&
	                             (car.getEndPeriod() == null) &&
	                             (car.getCompName() == null || car.getCompName().trim().isEmpty()) &&
	                             (car.getTask() == null || car.getTask().trim().isEmpty());

	        if (isRowEmpty) {
	            continue; 
	        }

	        if (car.getStartPeriod() == null) {
	            throw new Exception("경력 " + rowNum + "번째: 시작일은 필수입니다.");
	        }
	        if (car.getEndPeriod() == null) {
	            throw new Exception("경력 " + rowNum + "번째: 종료일은 필수입니다.");
	        }
	        if (car.getCompName() == null || car.getCompName().trim().isEmpty()) {
	            throw new Exception("경력 " + rowNum + "번째: 회사명은 필수입니다.");
	        }
	        if (car.getTask() == null || car.getTask().trim().isEmpty()) {
	            throw new Exception("경력 " + rowNum + "번째: 부서/직급/직책은 필수입니다.");
	        }
	        if (!car.getTask().matches(taskPattern)) {
	            throw new Exception("경력 " + rowNum + "번째: '부서/직급/직책' 형식에 맞춰 입력해주세요. (예: 개발팀/대리/팀원)");
	        }
	    }
	}
	
	// 자격증 검증
	private void validateCertificateList(List<CertificateVo> certificateList) throws Exception {
	    for (int i = 0; i < certificateList.size(); i++) {
	        CertificateVo cert = certificateList.get(i);
	        int rowNum = i + 1;
	        
	        boolean isRowEmpty = (cert.getQualifiedName() == null || cert.getQualifiedName().trim().isEmpty()) &&
	                             (cert.getAcquDate() == null) &&
	                             (cert.getOrganizeName() == null || cert.getOrganizeName().trim().isEmpty());

	        if (isRowEmpty) {
	            continue;
	        }

	        if (cert.getQualifiedName() == null || cert.getQualifiedName().trim().isEmpty()) {
	            throw new Exception("자격증 " + rowNum + "번째: 자격증명은 필수입니다.");
	        }
	        if (cert.getAcquDate() == null) {
	            throw new Exception("자격증 " + rowNum + "번째: 취득일은 필수입니다.");
	        }
	        if (cert.getOrganizeName() == null || cert.getOrganizeName().trim().isEmpty()) {
	            throw new Exception("자격증 " + rowNum + "번째: 발행처는 필수입니다.");
	        }
	    }
	}
	
	private boolean isRecruitChanged(RecruitVo existing, RecruitVo newData) {
		return !Objects.equals(existing.getName(), newData.getName()) ||
			   !Objects.equals(existing.getBirth(), newData.getBirth()) ||
			   !Objects.equals(existing.getGender(), newData.getGender()) ||
			   !Objects.equals(existing.getPhone(), newData.getPhone()) ||
			   !Objects.equals(existing.getEmail(), newData.getEmail()) ||
			   !Objects.equals(existing.getAddr(), newData.getAddr()) ||
			   !Objects.equals(existing.getLocation(), newData.getLocation()) ||
			   !Objects.equals(existing.getWorkType(), newData.getWorkType());
	}
	
    private boolean isEducationChanged(EducationVo existing, EducationVo newData) {
        return !Objects.equals(existing.getSchoolName(), newData.getSchoolName()) ||
               !Objects.equals(existing.getDivision(), newData.getDivision()) ||
               !Objects.equals(existing.getStartPeriod(), newData.getStartPeriod()) ||
               !Objects.equals(existing.getEndPeriod(), newData.getEndPeriod()) ||
               !Objects.equals(existing.getMajor(), newData.getMajor()) ||
               !Objects.equals(existing.getGrade(), newData.getGrade()) ||
               !Objects.equals(existing.getLocation(), newData.getLocation());
    }
    
    private boolean isCareerChanged(CareerVo existing, CareerVo newData) {
        return !Objects.equals(existing.getCompName(), newData.getCompName()) ||
               !Objects.equals(existing.getLocation(), newData.getLocation()) ||
               !Objects.equals(existing.getStartPeriod(), newData.getStartPeriod()) ||
               !Objects.equals(existing.getEndPeriod(), newData.getEndPeriod()) ||
               !Objects.equals(existing.getTask(), newData.getTask()) ||
               !Objects.equals(existing.getSalary(), newData.getSalary());
    }
    
    private boolean isCertificateChanged(CertificateVo existing, CertificateVo newData) {
        return !Objects.equals(existing.getQualifiedName(), newData.getQualifiedName()) ||
               !Objects.equals(existing.getAcquDate(), newData.getAcquDate()) ||
               !Objects.equals(existing.getOrganizeName(), newData.getOrganizeName());
    }
    
    private boolean isCareerEmpty(CareerVo career) {
        return career.getStartPeriod() == null &&
               career.getEndPeriod() == null &&
               (career.getCompName() == null || career.getCompName().trim().isEmpty()) &&
               (career.getTask() == null || career.getTask().trim().isEmpty());
    }
    
    private boolean isCertificateEmpty(CertificateVo cert) {
        return (cert.getQualifiedName() == null || cert.getQualifiedName().trim().isEmpty()) &&
               cert.getAcquDate() == null &&
               (cert.getOrganizeName() == null || cert.getOrganizeName().trim().isEmpty());
    }
}