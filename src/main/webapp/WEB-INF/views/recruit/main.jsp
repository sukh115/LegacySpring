<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>입사 지원서</title>
<script src="https://cdn.jsdelivr.net/npm/axios/dist/axios.min.js"></script>
<style>
    body { font-family: sans-serif; padding: 20px; }
    .form-container { max-width: 1000px; margin: 0 auto; }
    h2 { text-align: center; padding-bottom: 10px; border-bottom: 2px solid #333; }
    h3 { margin-top: 40px; padding-bottom: 5px; border-bottom: 1px solid #ccc; }
    table { width: 100%; border-collapse: collapse; margin-top: 10px; table-layout: fixed; }
    th, td { border: 1px solid #ccc; padding: 8px; text-align: center; vertical-align: middle; }
    th { background-color: #f2f2f2; min-width: 80px; }
    input[type="text"], input[type="date"], input[type="month"], input[type="email"] { width: 100%; padding: 6px; box-sizing: border-box; }
    select { width: 100%; padding: 6px; box-sizing: border-box; }
    .btn-group { text-align: right; margin: 10px 0; }
    .submit-group { text-align: center; margin-top: 40px; }
    .submit-group button { padding: 10px 40px; font-size: 1.1em; margin: 0 10px; }
    .readonly-section { background-color: #f9f9f9; }
    .readonly-select { pointer-events: none; background-color: #f0f0f0; }
    
    /* 기본 정보 테이블 열 너비 */
    .basic-info-table th { width: 15%; }
    .basic-info-table td { width: 35%; }
    
    /* 학력/경력/자격증 테이블 열 너비 */
    .edu-table th:nth-child(1), 
    .career-table th:nth-child(1),
    .cert-table th:nth-child(1) { width: 5%; } /* 체크박스 */
    
    .edu-table th:nth-child(2) { width: 25%; } /* 재학기간 */
    .edu-table th:nth-child(3) { width: 10%; } /* 구분 */
    .edu-table th:nth-child(4) { width: 25%; } /* 학교명(소재지) */
    .edu-table th:nth-child(5) { width: 20%; } /* 전공 */
    .edu-table th:nth-child(6) { width: 15%; } /* 학점 */
    
    .career-table th:nth-child(2) { width: 25%; } /* 근무기간 */
    .career-table th:nth-child(3) { width: 25%; } /* 회사명 */
    .career-table th:nth-child(4) { width: 30%; } /* 부서/직급/직책 */
    .career-table th:nth-child(5) { width: 15%; } /* 지역 */
    
    .cert-table th:nth-child(2) { width: 30%; } /* 자격증명 */
    .cert-table th:nth-child(3) { width: 20%; } /* 취득일 */
    .cert-table th:nth-child(4) { width: 35%; } /* 발행처 */
    
    /* 기간 입력 필드 스타일 */
    .period-inputs { display: flex; flex-direction: column; gap: 3px; align-items: center; }
    .period-inputs input[type="date"] { width: 100%; }
    .period-inputs span { flex-shrink: 0; font-size: 0.9em; }
    
    /* 학교명(소재지) 스타일 */
    .school-location { display: flex; flex-direction: column; gap: 5px; }
    .school-location input[type="text"] { width: 100%; }
    .school-location select { width: 100%; }
</style>
</head>
<body>
<c:set var="locationList" value="전국,서울,경기,인천,부산,강원도,충청도,전라도,경상도,제주도,해외" />
    <div class="form-container">
        <h2>입사 지원서</h2>

        <form id="recruitForm">
            
            <c:if test="${!isNew}">
                <input type="hidden" name="seq" value="${recruitForm.seq}">
            </c:if>

            <h3>기본 정보</h3>
            <table class="basic-info-table">
                <tbody>
                    <tr>
                        <th>이름</th>
                        <td><input type="text" name="name" value="${recruitForm.name}" readonly="readonly" <c:if test="${recruitForm.submit == 'Y'}">readonly</c:if>></td>
                        <th>생년월일</th>
                        <td>
                            <fmt:formatDate value="${recruitForm.birth}" pattern="yyyy-MM" var="formattedBirth" />
                            <input type="month" id="birth-date" name="birth" value="${formattedBirth}" <c:if test="${recruitForm.submit == 'Y'}">readonly</c:if>>
                        </td>
                    </tr>
                    <tr>
                        <th>성별</th>
                        <td>
                            <c:choose>
                                <c:when test="${recruitForm.submit == 'Y'}">
                                    <select class="readonly-select" disabled>
                                        <option value="0" ${recruitForm.gender == '0' ? 'selected' : ''}>남</option>
                                        <option value="1" ${recruitForm.gender == '1' ? 'selected' : ''}>여</option>
                                    </select>
                                    <input type="hidden" name="gender" value="${recruitForm.gender}">
                                </c:when>
                                <c:otherwise>
                                    <select name="gender">
                                        <option value="0" ${recruitForm.gender == '0' ? 'selected' : ''}>남</option>
                                        <option value="1" ${recruitForm.gender == '1' ? 'selected' : ''}>여</option>
                                    </select>
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <th>연락처</th>
                        <td><input type="text" name="phone" value="${recruitForm.phone}" readonly="readonly" <c:if test="${recruitForm.submit == 'Y'}">readonly</c:if>></td>
                    </tr>
                    <tr>
                        <th>이메일</th>
                        <td><input type="email" name="email" value="${recruitForm.email}" <c:if test="${recruitForm.submit == 'Y'}">readonly</c:if>></td>
                        <th>주소</th>
                        <td><input type="text" name="addr" value="${recruitForm.addr}" <c:if test="${recruitForm.submit == 'Y'}">readonly</c:if>></td>
                    </tr>
                    <tr>
                        <th>희망근무지</th>
							<td>
							    <c:choose>
							        <c:when test="${recruitForm.submit == 'Y'}">
							            <select name="location" class="readonly-select">
							                <c:forEach var="loc" items="${fn:split(locationList, ',')}">
							                    <option value="${loc}" ${recruitForm.location == loc ? 'selected' : ''}>${loc}</option>
							                </c:forEach>
							            </select>
							        </c:when>
							        <c:otherwise>
							            <select name="location">
							                <c:forEach var="loc" items="${fn:split(locationList, ',')}">
							                    <option value="${loc}" ${recruitForm.location == loc ? 'selected' : ''}>${loc}</option>
							                </c:forEach>
							            </select>
							        </c:otherwise>
							    </c:choose>
							</td>
                        <th>희망직무</th>
                        <td>
                            <c:choose>
                                <c:when test="${recruitForm.submit == 'Y'}">
                                    <select name="workType" class="readonly-select">
                                        <option value="정규직" ${recruitForm.workType == '정규직' ? 'selected' : ''}>정규직</option>
                                        <option value="계약직" ${recruitForm.workType == '계약직' ? 'selected' : ''}>계약직</option>
                                    </select>
                                </c:when>
                                <c:otherwise>
                                    <select name="workType">
                                        <option value="정규직" ${recruitForm.workType == '정규직' ? 'selected' : ''}>정규직</option>
                                        <option value="계약직" ${recruitForm.workType == '계약직' ? 'selected' : ''}>계약직</option>
                                    </select>
                                </c:otherwise>
                            </c:choose>
                        </td>
                    </tr>
                </tbody>
            </table>

            <c:if test="${recruitForm.submit != null}">
			    <table>
			        <thead>
			            <tr>
			                <th>학력사항</th>
			                <th>경력사항</th>
			                <th>희망연봉</th>
			                <th>희망근무지/근무형태</th>
			            </tr>
			        </thead>
						<tbody>
					    <tr>
					        <td>
					            <c:if test="${not empty recruitForm.educationList}">
					                <c:set var="lastEdu" value="${recruitForm.educationList[fn:length(recruitForm.educationList) - 1]}" />
					
					                <c:if test="${not empty lastEdu.startPeriod and not empty lastEdu.endPeriod}">
					                    <c:set var="durationMillis" value="${lastEdu.endPeriod.time - lastEdu.startPeriod.time}" />
					                    <c:set var="durationYears" value="${durationMillis / (1000 * 60 * 60 * 24 * 365.25)}" />
					                    
					                    <c:choose>
					                        <c:when test="${durationYears >= 4}">
					                            <c:set var="displayDuration" value="4년" />
					                        </c:when>
					                        <c:when test="${durationYears >= 3}">
					                            <c:set var="displayDuration" value="3년" />
					                        </c:when>
					                        <c:otherwise>
					                            <c:set var="displayDuration" value="2년" />
					                        </c:otherwise>
					                    </c:choose>
					                </c:if>
					                
					                ${lastEdu.schoolName}
					                <c:if test="${not empty displayDuration}">(${displayDuration})</c:if>
					                ${lastEdu.division}
					            </c:if>
					        </td>
					
					        <td>
					            <c:set var="totalCareerMillis" value="0" />
					            
					            <c:forEach var="car" items="${recruitForm.careerList}">
					                <c:if test="${not empty car.startPeriod and not empty car.endPeriod}">
					                    <c:set var="durationMillis" value="${car.endPeriod.time - car.startPeriod.time}" />
					                    <c:set var="totalCareerMillis" value="${totalCareerMillis + durationMillis}" />
					                </c:if>
					            </c:forEach>
					            
					            <c:choose>
					                <c:when test="${totalCareerMillis > 0}">
					                    <c:set var="totalMonths" value="${totalCareerMillis / (1000 * 60 * 60 * 24 * 30.4375)}" />
					                    <fmt:formatNumber value="${totalMonths}" maxFractionDigits="0" var="totalMonthsRounded"/>
					                    
					                    <c:set var="totalYearsValue" value="${totalMonthsRounded / 12}" />
					                    <c:set var="totalYears" value="${totalYearsValue - (totalYearsValue % 1)}" /> 
					                    <c:set var="remainingMonths" value="${totalMonthsRounded % 12}" />
					                    
					                    경력 <fmt:formatNumber value="${totalYears}" pattern="0" />년 ${remainingMonths}개월
					                </c:when>
					                <c:otherwise>
					                    신입
					                </c:otherwise>
					            </c:choose>
					        </td>
					
					        <td>회사내규에 따름</td>
					        <td>
					            ${recruitForm.location} <br/>
					            ${recruitForm.workType}
					        </td>
					    </tr>
					</tbody>
			    </table>
			</c:if>

<%--             <c:if test="${recruitForm.submit == 'Y'}">
                
                <h4 style="margin-top: 20px;">학력 추가</h4>
                <div class="btn-group">
                    <button type="button" onclick="addRow('edu-additional-tbody', 'educationList')">추가</button>
                    <button type="button" onclick="deleteRow('edu-additional-tbody')">삭제</button>
                </div>
                <table class="edu-table">
                    <thead>
                        <tr>
                            <th><input type="checkbox" onclick="checkAll(this, 'edu-additional-tbody')"></th>
                            <th>재학기간</th>
                            <th>구분</th>
                            <th>학교명(소재지)</th>
                            <th>전공</th>
                            <th>학점</th>
                        </tr>
                    </thead>
                    <tbody id="edu-additional-tbody">
                    </tbody>
                </table>

                <h4 style="margin-top: 20px;">경력 추가</h4>
                <div class="btn-group">
                    <button type="button" onclick="addRow('career-additional-tbody', 'careerList')">추가</button>
                    <button type="button" onclick="deleteRow('career-additional-tbody')">삭제</button>
                </div>
                <table class="career-table">
                    <thead>
                        <tr>
                            <th><input type="checkbox" onclick="checkAll(this, 'career-additional-tbody')"></th>
                            <th>근무기간</th>
                            <th>회사명</th>
                            <th>부서/직급/직책</th>
                            <th>지역</th>
                        </tr>
                    </thead>
                    <tbody id="career-additional-tbody">
                    </tbody>
                </table>

                <h4 style="margin-top: 20px;">자격증 추가</h4>
                <div class="btn-group">
                    <button type="button" onclick="addRow('cert-additional-tbody', 'certificateList')">추가</button>
                    <button type="button" onclick="deleteRow('cert-additional-tbody')">삭제</button>
                </div>
                <table class="cert-table">
                    <thead>
                        <tr>
                            <th><input type="checkbox" onclick="checkAll(this, 'cert-additional-tbody')"></th>
                            <th>자격증명</th>
                            <th>취득일</th>
                            <th>발행처</th>
                        </tr>
                    </thead>
                    <tbody id="cert-additional-tbody">
                    </tbody>
                </table>
                
                <div class="submit-group">
                    <button type="button" onclick="saveAdditionalData()">추가 정보 저장</button>
                </div>
            </c:if> --%>

            <h3>학력</h3>
            <c:if test="${recruitForm.submit != 'Y'}">
                <div class="btn-group">
                    <button type="button" onclick="addRow('edu-tbody', 'educationList')">추가</button>
                    <button type="button" onclick="deleteRow('edu-tbody')">삭제</button>
                </div>
            </c:if>
            <table class="edu-table">
                <thead>
                    <tr>
                        <c:choose>
                            <c:when test="${recruitForm.submit == 'Y'}">
                                <th>순번</th>
                            </c:when>
                            <c:otherwise>
                                <th><input type="checkbox" onclick="checkAll(this, 'edu-tbody')"></th>
                            </c:otherwise>
                        </c:choose>
                        <th>재학기간</th>
                        <th>구분</th>
                        <th>학교명(소재지)</th>
                        <th>전공</th>
                        <th>학점</th>
                    </tr>
                </thead>
                <tbody id="edu-tbody">
                    <c:forEach var="edu" items="${recruitForm.educationList}" varStatus="status">
                        <tr>
                            <c:choose>
                                <c:when test="${recruitForm.submit == 'Y'}">
                                      <input type="hidden" name="educationList[${status.index}].eduSeq" value="${edu.eduSeq}" />
                                    <td>
                                    	<input type="hidden" name="educationList[${status.index}].eduSeq" value="${edu.eduSeq}" />
                    					${status.index + 1}
                                    </td>
                                </c:when>
                                <c:otherwise>
                                    <td>
                                    <input type="hidden" name="educationList[${status.index}].eduSeq" value="${edu.eduSeq}" />
                                    <input type="checkbox" name="edu-check">
                                    </td>
                                </c:otherwise>
                            </c:choose>
                            <td>
                                <fmt:formatDate value="${edu.startPeriod}" pattern="yyyy-MM" var="eduStart" />
                                <fmt:formatDate value="${edu.endPeriod}" pattern="yyyy-MM" var="eduEnd" />
                                <div class="period-inputs">
                                    <input type="month" class="start-date" name="educationList[${status.index}].startPeriod" value="${eduStart}" <c:if test="${recruitForm.submit == 'Y'}">readonly</c:if>>
                                    <span>~</span>
                                    <input type="month" class="end-date" name="educationList[${status.index}].endPeriod" value="${eduEnd}" <c:if test="${recruitForm.submit == 'Y'}">readonly</c:if>>
                                </div>
                            </td>
                            <td>
                                <c:choose>
                                    <c:when test="${recruitForm.submit == 'Y'}">
                                        <select name="educationList[${status.index}].division" class="readonly-select">
                                            <option value="재학" ${edu.division == '재학' ? 'selected' : ''}>재학</option>
                                            <option value="중퇴" ${edu.division == '중퇴' ? 'selected' : ''}>중퇴</option>
                                            <option value="졸업" ${edu.division == '졸업' ? 'selected' : ''}>졸업</option>
                                        </select>
                                    </c:when>
                                    <c:otherwise>
                                        <select name="educationList[${status.index}].division">
                                            <option value="재학" ${edu.division == '재학' ? 'selected' : ''}>재학</option>
                                            <option value="중퇴" ${edu.division == '중퇴' ? 'selected' : ''}>중퇴</option>
                                            <option value="졸업" ${edu.division == '졸업' ? 'selected' : ''}>졸업</option>
                                        </select>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td>
                                <div class="school-location">
                                    <input type="text" name="educationList[${status.index}].schoolName" value="${edu.schoolName}" placeholder="학교명" <c:if test="${recruitForm.submit == 'Y'}">readonly</c:if>>
                                    <c:choose>
									    <c:when test="${recruitForm.submit == 'Y'}">
									        <select name="educationList[${status.index}].location" class="readonly-select">
									            <c:forEach var="loc" items="${fn:split(locationList, ',')}">
									                <option value="${loc}" ${edu.location == loc ? 'selected' : ''}>${loc}</option>
									            </c:forEach>
									        </select>
									    </c:when>
									    <c:otherwise>
									        <select name="educationList[${status.index}].location">
									            <c:forEach var="loc" items="${fn:split(locationList, ',')}">
									                <option value="${loc}" ${edu.location == loc ? 'selected' : ''}>${loc}</option>
									            </c:forEach>
									        </select>
									    </c:otherwise>
									</c:choose>
                                </div>
                            </td>
                            <td><input type="text" name="educationList[${status.index}].major" value="${edu.major}" <c:if test="${recruitForm.submit == 'Y'}">readonly</c:if>></td>
                            <td>
							    <fmt:formatNumber value="${edu.grade}" pattern="0.00" minFractionDigits="1" var="formattedGrade" />
							    <input type="text" name="educationList[${status.index}].grade" value="${formattedGrade}" <c:if test="${recruitForm.submit == 'Y'}">readonly</c:if>>
							</td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
            
            <h3>경력</h3>
            <c:if test="${recruitForm.submit != 'Y'}">
                <div class="btn-group">
                    <button type="button" onclick="addRow('career-tbody', 'careerList')">추가</button>
                    <button type="button" onclick="deleteRow('career-tbody')">삭제</button>
                </div>
            </c:if>
            <table class="career-table">
                <thead>
                    <tr>
                        <c:choose>
                            <c:when test="${recruitForm.submit == 'Y'}">
                                <th>순번</th>
                            </c:when>
                            <c:otherwise>
                                <th><input type="checkbox" onclick="checkAll(this, 'career-tbody')"></th>
                            </c:otherwise>
                        </c:choose>
                        <th>근무기간</th>
                        <th>회사명</th>
                        <th>부서/직급/직책</th>
                        <th>지역</th>
                    </tr>
                </thead>
                <tbody id="career-tbody">
                     <c:forEach var="car" items="${recruitForm.careerList}" varStatus="status">
                        <tr>
                            <c:choose>
                                <c:when test="${recruitForm.submit == 'Y'}">
                                    <td>
                                    	<input type="hidden" name="careerList[${status.index}].carSeq" value="${car.carSeq}" />
                                    	${status.index + 1}
                                    </td>
                                </c:when>
                                <c:otherwise>
                                    <td>
					                    <input type="hidden" name="careerList[${status.index}].carSeq" value="${car.carSeq}" />
					                    <input type="checkbox" name="car-check">
					                </td>
                                </c:otherwise>
                            </c:choose>
                            <td>
                                <fmt:formatDate value="${car.startPeriod}" pattern="yyyy-MM" var="carStart" />
                                <fmt:formatDate value="${car.endPeriod}" pattern="yyyy-MM" var="carEnd" />
                                <div class="period-inputs">
                                    <input type="month" class="start-date" name="careerList[${status.index}].startPeriod" value="${carStart}" <c:if test="${recruitForm.submit == 'Y'}">readonly</c:if>>
                                    <span>~</span>
                                    <input type="month" class="end-date" name="careerList[${status.index}].endPeriod" value="${carEnd}" <c:if test="${recruitForm.submit == 'Y'}">readonly</c:if>>
                                </div>
                            </td>
                            <td><input type="text" name="careerList[${status.index}].compName" value="${car.compName}" <c:if test="${recruitForm.submit == 'Y'}">readonly</c:if>></td>
                            <td><input type="text" name="careerList[${status.index}].task" value="${car.task}" <c:if test="${recruitForm.submit == 'Y'}">readonly</c:if>></td>
                            <td>
							    <c:choose>
							        <c:when test="${recruitForm.submit == 'Y'}">
							            <select name="careerList[${status.index}].location" class="readonly-select">
							                <c:forEach var="loc" items="${fn:split(locationList, ',')}">
							                    <option value="${loc}" ${car.location == loc ? 'selected' : ''}>${loc}</option>
							                </c:forEach>
							            </select>
							        </c:when>
							        <c:otherwise>
							            <select name="careerList[${status.index}].location">
							                <c:forEach var="loc" items="${fn:split(locationList, ',')}">
							                    <option value="${loc}" ${car.location == loc ? 'selected' : ''}>${loc}</option>
							                </c:forEach>
							            </select>
							        </c:otherwise>
							    </c:choose>
							</td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
            
            <h3>자격증</h3>
            <c:if test="${recruitForm.submit != 'Y'}">
                <div class="btn-group">
                    <button type="button" onclick="addRow('cert-tbody', 'certificateList')">추가</button>
                    <button type="button" onclick="deleteRow('cert-tbody')">삭제</button>
                </div>
            </c:if>
            <table class="cert-table">
                <thead>
                    <tr>
                        <c:choose>
                            <c:when test="${recruitForm.submit == 'Y'}">
                                <th>순번</th>
                            </c:when>
                            <c:otherwise>
                                <th><input type="checkbox" onclick="checkAll(this, 'cert-tbody')"></th>
                            </c:otherwise>
                        </c:choose>
                        <th>자격증명</th>
                        <th>취득일</th>
                        <th>발행처</th>
                    </tr>
                </thead>
                <tbody id="cert-tbody">
                     <c:forEach var="cert" items="${recruitForm.certificateList}" varStatus="status">
                        <tr>
                            <c:choose>
                                <c:when test="${recruitForm.submit == 'Y'}">
                                    <td>
										<input type="hidden" name="certificateList[${status.index}].certSeq" value="${cert.certSeq}" />
					                    ${status.index + 1}                                    </td>
                                </c:when>
                                <c:otherwise>
                                    <td>
										<input type="hidden" name="certificateList[${status.index}].certSeq" value="${cert.certSeq}" />
                   						<input type="checkbox" name="cert-check">                                    </td>
                                </c:otherwise>
                            </c:choose>
                            <td><input type="text" name="certificateList[${status.index}].qualifiedName" value="${cert.qualifiedName}" <c:if test="${recruitForm.submit == 'Y'}">readonly</c:if>></td>
                            <td>
                                <fmt:formatDate value="${cert.acquDate}" pattern="yyyy-MM" var="certDate" />
                                <input type="month" name="certificateList[${status.index}].acquDate" value="${certDate}" <c:if test="${recruitForm.submit == 'Y'}">readonly</c:if>>
                            </td>
                            <td><input type="text" name="certificateList[${status.index}].organizeName" value="${cert.organizeName}" <c:if test="${recruitForm.submit == 'Y'}">readonly</c:if>></td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>

            <c:if test="${recruitForm.submit != 'Y'}">
                <div class="submit-group">
                    <button type="button" onclick="saveData()">저장</button>
                    <button type="button" onclick="submitData()">제출</button>
                </div>
            </c:if>
        </form>
    </div>

<script type="text/javascript">
const LOCATION_LIST = ['전국', '서울', '경기', '인천', '부산', '강원도', '충청도', '전라도', '경상도', '제주도', '해외'];

function getLocationOptions(selectedValue) {
    let options = '';
    LOCATION_LIST.forEach(function(location) {
        const selected = (selectedValue === location) ? 'selected' : '';
        options += '<option value="' + location + '" ' + selected + '>' + location + '</option>';
    });
    return options;
}

document.addEventListener('DOMContentLoaded', function() {
    
    if (document.querySelector('.submit-group button[onclick="saveData()"]')) {
        const eduTbody = document.getElementById('edu-tbody');
        if (eduTbody.rows.length === 0) {
            addRow('edu-tbody', 'educationList');
        }

        const careerTbody = document.getElementById('career-tbody');
        if (careerTbody.rows.length === 0) {
            addRow('career-tbody', 'careerList');
        }

        const certTbody = document.getElementById('cert-tbody');
        if (certTbody.rows.length === 0) {
            addRow('cert-tbody', 'certificateList');
        }
    }
});

function saveData() {
    if (!validateForm()) { return; }
    
    removeEmptyRows();
    reindexAllRows();

    var form = document.getElementById('recruitForm');
    var urlEncodedData = getUrlEncodedData(form);

    axios.post('/recruit/save.do', urlEncodedData, {
        headers: { 'Content-Type': 'application/x-www-form-urlencoded' }
    })
    .then(function(response) {
        if (response.data.result === 'success') {
            alert('성공적으로 저장되었습니다.');
            location.href = '/recruit/login.do';
        } else {
            alert('저장에 실패했습니다: ' + (response.data.message || ''));
        }
    })
    .catch(function(error) {
        console.error(error);
        alert('저장 중 오류가 발생했습니다. 잠시 후 다시 시도해주세요.');
    });
}

function submitData() {
    if (!validateForm()) { return; }
    if (confirm("제출 후에는 수정할 수 없습니다. 정말 제출하시겠습니까?")) {
        removeEmptyRows();
        reindexAllRows();
        
        var form = document.getElementById('recruitForm');
        var urlEncodedData = getUrlEncodedData(form);

        axios.post('/recruit/submit.do', urlEncodedData, {
            headers: { 'Content-Type': 'application/x-www-form-urlencoded' }
        })
        .then(function(response) {
            if (response.data.result === 'success') {
                alert('성공적으로 제출되었습니다.');
                location.href = '/recruit/login.do';
            } else {
                alert('제출에 실패했습니다: ' + (response.data.message || ''));
            }
        })
        .catch(function(error) {
            console.error(error);
            alert('제출 중 오류가 발생했습니다. 잠시 후 다시 시도해주세요.');
        });
    }
}

function removeEmptyRows() {
    var careerTbody = document.getElementById('career-tbody');
    var careerRows = careerTbody.getElementsByTagName('tr');
    for (var i = careerRows.length - 1; i >= 0; i--) {
        var row = careerRows[i];
        var startDate = row.querySelector('input[name*="startPeriod"]');
        var endDate = row.querySelector('input[name*="endPeriod"]');
        var compName = row.querySelector('input[name*="compName"]');
        var task = row.querySelector('input[name*="task"]');
        
        if ((!startDate.value || startDate.value.trim() === '') &&
            (!endDate.value || endDate.value.trim() === '') &&
            (!compName.value || compName.value.trim() === '') &&
            (!task.value || task.value.trim() === '')) {
            row.parentNode.removeChild(row);
        }
    }
    
    var certTbody = document.getElementById('cert-tbody');
    var certRows = certTbody.getElementsByTagName('tr');
    for (var i = certRows.length - 1; i >= 0; i--) {
        var row = certRows[i];
        var qualifiedName = row.querySelector('input[name*="qualifiedName"]');
        var acquDate = row.querySelector('input[name*="acquDate"]');
        var organizeName = row.querySelector('input[name*="organizeName"]');
        
        if ((!qualifiedName.value || qualifiedName.value.trim() === '') &&
            (!acquDate.value || acquDate.value.trim() === '') &&
            (!organizeName.value || organizeName.value.trim() === '')) {
            row.parentNode.removeChild(row);
        }
    }
}
/* 
function saveAdditionalData() {
    if (!validateAdditionalData()) {
        return;
    }
    
    reindexRows('edu-additional-tbody');
    reindexRows('career-additional-tbody');
    reindexRows('cert-additional-tbody');
    
    var form = document.getElementById('recruitForm');
    var seq = form.querySelector('input[name="seq"]').value;
    
    var params = ['seq=' + encodeURIComponent(seq)];
    
    var eduAdditionalRows = document.getElementById('edu-additional-tbody').getElementsByTagName('tr');
    for (var i = 0; i < eduAdditionalRows.length; i++) {
        var inputs = eduAdditionalRows[i].querySelectorAll('input, select');
        for (var j = 0; j < inputs.length; j++) {
            var input = inputs[j];
            if (input.name && input.name.indexOf('-check') === -1 && !input.disabled) {
                params.push(encodeURIComponent(input.name) + '=' + encodeURIComponent(input.value));
            }
        }
    }
    
    var careerAdditionalRows = document.getElementById('career-additional-tbody').getElementsByTagName('tr');
    for (var i = 0; i < careerAdditionalRows.length; i++) {
        var inputs = careerAdditionalRows[i].querySelectorAll('input, select');
        for (var j = 0; j < inputs.length; j++) {
            var input = inputs[j];
            if (input.name && input.name.indexOf('-check') === -1 && !input.disabled) {
                params.push(encodeURIComponent(input.name) + '=' + encodeURIComponent(input.value));
            }
        }
    }
    
    var certAdditionalRows = document.getElementById('cert-additional-tbody').getElementsByTagName('tr');
    for (var i = 0; i < certAdditionalRows.length; i++) {
        var inputs = certAdditionalRows[i].querySelectorAll('input, select');
        for (var j = 0; j < inputs.length; j++) {
            var input = inputs[j];
            if (input.name && input.name.indexOf('-check') === -1 && !input.disabled) {
                params.push(encodeURIComponent(input.name) + '=' + encodeURIComponent(input.value));
            }
        }
    }
    
    var urlEncodedData = params.join('&');
    
    axios.post('/recruit/saveAdditional.do', urlEncodedData, {
        headers: { 'Content-Type': 'application/x-www-form-urlencoded' }
    })
    .then(function(response) {
        if (response.data.result === 'success') {
            alert('추가 정보가 저장되었습니다.');
            location.reload();
        } else {
            alert('저장에 실패했습니다: ' + (response.data.message || ''));
        }
    })
    .catch(function(error) {
        console.error(error);
        alert('저장 중 오류가 발생했습니다.');
    });
}

function validateAdditionalData() {
    var eduRows = document.getElementById('edu-additional-tbody').getElementsByTagName('tr');
    var careerRows = document.getElementById('career-additional-tbody').getElementsByTagName('tr');
    var certRows = document.getElementById('cert-additional-tbody').getElementsByTagName('tr');
    
    if (eduRows.length === 0 && careerRows.length === 0 && certRows.length === 0) {
        alert('추가할 학력, 경력 또는 자격증 정보를 입력해주세요.');
        return false;
    }
    
    for (var i = 0; i < eduRows.length; i++) {
        var row = eduRows[i];
        var startDate = row.querySelector('input[name*="startPeriod"]');
        var endDate = row.querySelector('input[name*="endPeriod"]');
        var schoolName = row.querySelector('input[name*="schoolName"]');
        var major = row.querySelector('input[name*="major"]');
        var grade = row.querySelector('input[name*="grade"]');
        
        if (!startDate.value || !endDate.value || !schoolName.value.trim() || 
            !major.value.trim() || !grade.value.trim()) {
            alert('추가 학력 ' + (i + 1) + '번째: 모든 필드를 입력해주세요.');
            return false;
        }
    }
    
    for (var i = 0; i < careerRows.length; i++) {
        var row = careerRows[i];
        var startDate = row.querySelector('input[name*="startPeriod"]');
        var endDate = row.querySelector('input[name*="endPeriod"]');
        var compName = row.querySelector('input[name*="compName"]');
        var task = row.querySelector('input[name*="task"]');
        
        if (!startDate.value || !endDate.value || !compName.value.trim()) {
            alert('추가 경력 ' + (i + 1) + '번째: 모든 필드를 입력해주세요.');
            return false;
        }
    }
    
    for (var i = 0; i < certRows.length; i++) {
        var row = certRows[i];
        var qualifiedName = row.querySelector('input[name*="qualifiedName"]');
        var acquDate = row.querySelector('input[name*="acquDate"]');
        var organizeName = row.querySelector('input[name*="organizeName"]');
        
        if (!qualifiedName.value.trim() || !acquDate.value || !organizeName.value.trim()) {
            alert('추가 자격증 ' + (i + 1) + '번째: 모든 필드를 입력해주세요.');
            return false;
        }
    }
    
    return true;
} */

function getUrlEncodedData(form) {
    var elements = form.elements;
    var params = [];
    for (var i = 0; i < elements.length; i++) {
        var element = elements[i];
        if (element.name) {
            if (!element.disabled) {
                if (element.type === 'checkbox') {
                    if (element.name.indexOf('-check') === -1 && element.checked) {
                        var key = encodeURIComponent(element.name);
                        var value = encodeURIComponent(element.value);
                        params.push(key + "=" + value);
                    }
                } else {
                    var key = encodeURIComponent(element.name);
                    var value = encodeURIComponent(element.value);
                    params.push(key + "=" + value);
                }
            }
        }
    }
    return params.join("&");
}

function reindexAllRows() {
    reindexRows('edu-tbody');
    reindexRows('career-tbody');
    reindexRows('cert-tbody');
}

function reindexRows(tbodyId) {
    var tbody = document.getElementById(tbodyId);
    if (!tbody) return;
    
    var rows = tbody.getElementsByTagName('tr');
    for (var i = 0; i < rows.length; i++) {
        var inputs = rows[i].querySelectorAll('input, select');
        for (var j = 0; j < inputs.length; j++) {
            var input = inputs[j];
            var originalName = input.getAttribute('name');
            if (originalName && originalName.indexOf('[') > -1 && originalName.indexOf('.') > -1) {
                var bracketPos = originalName.indexOf('[');
                var dotPos = originalName.indexOf('.');
                if (bracketPos > 0 && dotPos > bracketPos) {
                    var baseName = originalName.substring(0, bracketPos);
                    var fieldName = originalName.substring(dotPos + 1);
                    var newName = baseName + '[' + i + '].' + fieldName;
                    input.setAttribute('name', newName);
                }
            }
        }
    }
}

function addRow(tbodyId, listName) {
    var tbody = document.getElementById(tbodyId);
    var currentRowCount = tbody.getElementsByTagName('tr').length;
    
    // 함수 사용으로 변경
    var locationOptions = getLocationOptions('전국');
    
    var newRowHtml = '';
    if (listName === 'educationList') {
        newRowHtml = '<tr>' +
                '<td><input type="checkbox" name="edu-check"></td>' +
                '<td><div class="period-inputs">' +
                    '<input type="month" class="start-date" name="educationList[' + currentRowCount + '].startPeriod">' +
                    '<span>~</span>' +
                    '<input type="month" class="end-date" name="educationList[' + currentRowCount + '].endPeriod">' +
                '</div></td>' +
                '<td><select name="educationList[' + currentRowCount + '].division">' +
                    '<option value="재학">재학</option>' +
                    '<option value="중퇴">중퇴</option>' +
                    '<option value="졸업">졸업</option>' +
                '</select></td>' +
                '<td><div class="school-location">' +
                    '<input type="text" name="educationList[' + currentRowCount + '].schoolName" placeholder="학교명">' +
                    '<select name="educationList[' + currentRowCount + '].location">' + locationOptions + '</select>' +
                '</div></td>' +
                '<td><input type="text" name="educationList[' + currentRowCount + '].major"></td>' +
                '<td><input type="text" name="educationList[' + currentRowCount + '].grade"></td>' +
            '</tr>';
    } else if (listName === 'careerList') {
        newRowHtml = '<tr>' +
                '<td><input type="checkbox" name="car-check"></td>' +
                '<td><div class="period-inputs">' +
                    '<input type="month" class="start-date" name="careerList[' + currentRowCount + '].startPeriod">' +
                    '<span>~</span>' +
                    '<input type="month" class="end-date" name="careerList[' + currentRowCount + '].endPeriod">' +
                '</div></td>' +
                '<td><input type="text" name="careerList[' + currentRowCount + '].compName"></td>' +
                '<td><input type="text" name="careerList[' + currentRowCount + '].task"></td>' +
                '<td><select name="careerList[' + currentRowCount + '].location">' + locationOptions + '</select></td>' +
            '</tr>';
    } else if (listName === 'certificateList') {
        newRowHtml = '<tr>' +
                '<td><input type="checkbox" name="cert-check"></td>' +
                '<td><input type="text" name="certificateList[' + currentRowCount + '].qualifiedName"></td>' +
                '<td><input type="month" name="certificateList[' + currentRowCount + '].acquDate"></td>' +
                '<td><input type="text" name="certificateList[' + currentRowCount + '].organizeName"></td>' +
            '</tr>';
    }
    tbody.insertAdjacentHTML('beforeend', newRowHtml);
}

function deleteRow(tbodyId) {
    var tbody = document.getElementById(tbodyId);
    var checkboxes = tbody.querySelectorAll('input[type="checkbox"]:checked');
    
    if (checkboxes.length === 0) {
        alert('삭제할 항목을 선택해주세요.');
        return;
    }
    
    // 학력 테이블의 경우 최소 1개는 남겨야 함
    if (tbodyId === 'edu-tbody' || tbodyId === 'edu-additional-tbody') {
        var totalRows = tbody.getElementsByTagName('tr').length;
        if (totalRows - checkboxes.length < 1) {
            alert('학력은 최소 1개 이상 있어야 합니다.');
            return;
        }
    }
    
    if (confirm('선택한 항목을 삭제하시겠습니까?')) {
        for (var i = 0; i < checkboxes.length; i++) {
            var row = checkboxes[i];
            while (row && row.tagName !== 'TR') {
                row = row.parentNode;
            }
            if (row) {
                row.parentNode.removeChild(row);
            }
        }
        reindexRows(tbodyId);
        
        // 경력이나 자격증을 전부 삭제한 경우 빈 행 1개 추가
        var remainingRows = tbody.getElementsByTagName('tr').length;
        if (remainingRows === 0) {
            if (tbodyId === 'career-tbody') {
                addRow('career-tbody', 'careerList');
            } else if (tbodyId === 'cert-tbody') {
                addRow('cert-tbody', 'certificateList');
            } else if (tbodyId === 'career-additional-tbody') {
                addRow('career-additional-tbody', 'careerList');
            } else if (tbodyId === 'cert-additional-tbody') {
                addRow('cert-additional-tbody', 'certificateList');
            }
        }
    }
}

function checkAll(source, tbodyId) {
    var tbody = document.getElementById(tbodyId);
    var checkboxes = tbody.querySelectorAll('input[type="checkbox"]');
    for (var i = 0; i < checkboxes.length; i++) {
        checkboxes[i].checked = source.checked;
    }
}

function validateForm() {
    const emailRegex = /^[\w-\.]+@([\w-]+\.)+[\w-]{2,4}$/;
    const phoneRegex = /^0\d{1,2}-?\d{3,4}-?\d{4}$/;
    
    var nameInput = document.querySelector('input[name="name"]');
    if (!nameInput.value || nameInput.value.trim() === '') {
        alert('이름은 필수 입력 항목입니다.');
        nameInput.focus();
        return false;
    }
    
    var birthInput = document.getElementById('birth-date');
    if (!birthInput.value) {
        alert('생년월일은 필수 입력 항목입니다.');
        birthInput.focus();
        return false;
    }
    
    var phoneInput = document.querySelector('input[name="phone"]');
    if (!phoneInput.value || phoneInput.value.trim() === '') {
        alert('연락처는 필수 입력 항목입니다.');
        phoneInput.focus();
        return false;
    }
    if (!phoneRegex.test(phoneInput.value.trim())) {
        alert('올바른 전화번호 형식이 아닙니다. (예: 010-1234-5678)');
        phoneInput.focus();
        return false;
    }
    
    var emailInput = document.querySelector('input[name="email"]');
    if (!emailInput.value || emailInput.value.trim() === '') {
        alert('이메일은 필수 입력 항목입니다.');
        emailInput.focus();
        return false;
    }
    if (!emailRegex.test(emailInput.value.trim())) {
        alert('올바른 이메일 형식이 아닙니다. (예: example@example.com)');
        emailInput.focus();
        return false;
    }
    
    var addrInput = document.querySelector('input[name="addr"]');
    if (!addrInput.value || addrInput.value.trim() === '') {
        alert('주소는 필수 입력 항목입니다.');
        addrInput.focus();
        return false;
    }
    
    if (!validateEducation()) {
        return false;
    }
    
    if (!checkBirthDate()) { 
        return false;
    }
    
    if (hasDateOverlap()) {
        return false;
    }
    
    if (!validateCareer()) {
        return false;
    }
    
    if (!validateCertificate()) {
        return false;
    }
    
    return true;
}

function validateEducation() {
    const gradeRegex = /^\d\.\d{1,2}$/;
    
    var tbody = document.getElementById('edu-tbody');
    var rows = tbody.getElementsByTagName('tr');
    
    if (rows.length === 0) {
        alert('학력은 최소 1개 이상 입력해야 합니다.');
        return false;
    }
    
    for (var i = 0; i < rows.length; i++) {
        var startDate = rows[i].querySelector('.start-date');
        var endDate = rows[i].querySelector('.end-date');
        var schoolName = rows[i].querySelector('input[name*="schoolName"]');
        var major = rows[i].querySelector('input[name*="major"]');
        var grade = rows[i].querySelector('input[name*="grade"]');
        
        if (!startDate.value) {
            alert('학력 ' + (i + 1) + '번째: 시작일은 필수입니다.');
            startDate.focus();
            return false;
        }
        if (!endDate.value) {
            alert('학력 ' + (i + 1) + '번째: 종료일은 필수입니다.');
            endDate.focus();
            return false;
        }
        if (!schoolName.value || schoolName.value.trim() === '') {
            alert('학력 ' + (i + 1) + '번째: 학교명은 필수입니다.');
            schoolName.focus();
            return false;
        }
        if (!major.value || major.value.trim() === '') {
            alert('학력 ' + (i + 1) + '번째: 전공은 필수입니다.');
            major.focus();
            return false;
        }
        
        var gradeValue = grade.value.trim();
        if (!gradeValue) {
            alert('학력 ' + (i + 1) + '번째: 학점은 필수입니다.');
            grade.focus();
            return false;
        }
        if (!gradeRegex.test(gradeValue)) {
            alert('학력 ' + (i + 1) + '번째: 학점은 숫자 형식으로 입력해주세요. (예: 4.5, 3.75)');
            grade.focus();
            return false;
        }
        var gradeFloat = parseFloat(gradeValue);
        if (gradeFloat < 0 || gradeFloat > 4.5) {
            alert('학력 ' + (i + 1) + '번째: 학점은 0.0에서 4.5 사이의 값이어야 합니다.');
            grade.focus();
            return false;
        }
    }
    
    return true;
}

function validateCareer() {
    var tbody = document.getElementById('career-tbody');
    var rows = tbody.getElementsByTagName('tr');
    const taskPattern = /^[^/]+\/[^/]+\/[^/]+$/;

    for (var i = 0; i < rows.length; i++) {
        var row = rows[i];
        var startDate = row.querySelector('input[name*="startPeriod"]');
        var endDate = row.querySelector('input[name*="endPeriod"]');
        var compName = row.querySelector('input[name*="compName"]');
        var task = row.querySelector('input[name*="task"]');

        const isRowEmpty = (!startDate.value || startDate.value.trim() === '') &&
                           (!endDate.value || endDate.value.trim() === '') &&
                           (!compName.value || compName.value.trim() === '') &&
                           (!task.value || task.value.trim() === '');

        if (isRowEmpty) {
            continue;
        }

        if (!startDate.value) {
            alert('경력 ' + (i + 1) + '번째: 시작일은 필수입니다.');
            startDate.focus();
            return false;
        }
        if (!endDate.value) {
            alert('경력 ' + (i + 1) + '번째: 종료일은 필수입니다.');
            endDate.focus();
            return false;
        }
        if (!compName.value || compName.value.trim() === '') {
            alert('경력 ' + (i + 1) + '번째: 회사명은 필수입니다.');
            compName.focus();
            return false;
        }
        if (!task.value || task.value.trim() === '') {
            alert('경력 ' + (i + 1) + '번째: 부서/직급/직책은 필수입니다.');
            task.focus();
            return false;
        }
        if (!taskPattern.test(task.value.trim())) {
            alert('경력 ' + (i + 1) + '번째: "부서/직급/직책" 형식에 맞춰 입력해주세요. (예: 개발팀/대리/팀원)');
            task.focus();
            return false;
        }
    }
    
    return true;
}

function validateCertificate() {
    var tbody = document.getElementById('cert-tbody');
    var rows = tbody.getElementsByTagName('tr');
    
    for (var i = 0; i < rows.length; i++) {
        var qualifiedName = rows[i].querySelector('input[name*="qualifiedName"]');
        var acquDate = rows[i].querySelector('input[name*="acquDate"]');
        var organizeName = rows[i].querySelector('input[name*="organizeName"]');
        
        const isRowEmpty = (!qualifiedName.value || qualifiedName.value.trim() === '') &&
                           (!acquDate.value || acquDate.value.trim() === '') &&
                           (!organizeName.value || organizeName.value.trim() === '');

        if (isRowEmpty) {
            continue;
        }
        
        if (!qualifiedName.value || qualifiedName.value.trim() === '') {
            alert('자격증 ' + (i + 1) + '번째: 자격증명은 필수입니다.');
            qualifiedName.focus();
            return false;
        }
        if (!acquDate.value) {
            alert('자격증 ' + (i + 1) + '번째: 취득일은 필수입니다.');
            acquDate.focus();
            return false;
        }
        if (!organizeName.value || organizeName.value.trim() === '') {
            alert('자격증 ' + (i + 1) + '번째: 발행처는 필수입니다.');
            organizeName.focus();
            return false;
        }
    }
    
    return true;
}

function checkBirthDate() {
    var birthDateInput = document.getElementById('birth-date');
    if (!birthDateInput.value) {
        alert('생년월일을 먼저 입력해주세요.');
        birthDateInput.focus();
        return false;
    }
    var birthDate = new Date(birthDateInput.value + '-01');
    var allDateInputs = document.querySelectorAll('.start-date, .end-date, input[name*="acquDate"]');
    for (var i = 0; i < allDateInputs.length; i++) {
        var dateInput = allDateInputs[i];
        if (dateInput.value) {
            var targetDate = new Date(dateInput.value + '-01');
            if (targetDate < birthDate) {
                alert('생년월일보다 이전 날짜는 입력할 수 없습니다.');
                dateInput.focus();
                return false;
            }
        }
    }
    return true;
}

function hasDateOverlap() {
	const allPeriods = [];
    const tableIds = ['edu-tbody', 'career-tbody'];
    const tableNames = {
        'edu-tbody': '학력',
        'career-tbody': '경력'
    };

    for (const tbodyId of tableIds) {
        const tbody = document.getElementById(tbodyId);
        if (!tbody) continue;

        const rows = tbody.getElementsByTagName('tr');
        for (let i = 0; i < rows.length; i++) {
            const startDateInput = rows[i].querySelector('.start-date');
            const endDateInput = rows[i].querySelector('.end-date');

            if (startDateInput && endDateInput && startDateInput.value && endDateInput.value) {
                const start = new Date(startDateInput.value + '-01');
                const end = new Date(endDateInput.value + '-01');

                if (start > end) {
                    alert(tableNames[tbodyId] + ' ' + (i + 1) + '번째 항목의 시작일은 종료일보다 이전이어야 합니다.');
                    startDateInput.focus();
                    return true;
                }
                allPeriods.push({ start: start, end: end, element: startDateInput });
            }
        }
    }

    if (allPeriods.length < 2) {
        return false;
    }

    allPeriods.sort((a, b) => a.start - b.start);

    for (let i = 1; i < allPeriods.length; i++) {
        if (allPeriods[i - 1].end > allPeriods[i].start) {
            alert('학력과 경력 기간을 포함한 전체 기간 중에 서로 겹치는 부분이 있습니다. 다시 확인해주세요.');
            
            const problematicElement = allPeriods[i].element;
            problematicElement.focus();
            
            return true;
        }
    }

    return false;
}
</script>
</body>
</html>