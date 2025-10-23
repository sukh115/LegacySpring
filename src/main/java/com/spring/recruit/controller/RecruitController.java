package com.spring.recruit.controller;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.propertyeditors.CustomDateEditor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.spring.recruit.service.RecruitService;
import com.spring.recruit.vo.CareerVo;
import com.spring.recruit.vo.CertificateVo;
import com.spring.recruit.vo.EducationVo;
import com.spring.recruit.vo.RecruitVo;

@Controller
public class RecruitController {
	
	private static final Logger logger = LoggerFactory.getLogger(RecruitController.class);

	@Autowired
	private RecruitService recruitService;
	
	// Date 포맷 설정
	@InitBinder
	protected void initBinder(WebDataBinder binder) {
		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM");
		binder.registerCustomEditor(Date.class, new CustomDateEditor(dateFormat, true));
		binder.setDisallowedFields("educationList*", "careerList*", "certificateList*");
	}
	
	// 로그인 창
	@RequestMapping(value = "/recruit/login.do", method = RequestMethod.GET)
	public String loginForm() {
		return "recruit/login";
	}
	
	// 로그인 유무 확인
	@RequestMapping(value = "/recruit/checkLogin.do", method = RequestMethod.POST)
	public String checkLogin(@ModelAttribute RecruitVo loginVo, RedirectAttributes rttr) throws Exception {
	    RecruitVo resultVo = recruitService.validateLoginOnly(loginVo);

	    if (resultVo != null) {
	        rttr.addAttribute("seq", resultVo.getSeq());
	    } else {
	        rttr.addAttribute("name", loginVo.getName());
	        rttr.addAttribute("phone", loginVo.getPhone());
	    }
	    return "redirect:/recruit/main.do";
	}
	
	@RequestMapping(value = "/recruit/main.do", method = RequestMethod.GET)
	public String main(@RequestParam(required=false) Long seq, 
            @RequestParam(required=false) String name, 
            @RequestParam(required=false) String phone, 
            Model model) throws Exception {

		RecruitVo recruitForm = new RecruitVo();
		
		if (seq != null) {
			recruitForm = recruitService.getFullRecruitFormBySeq(seq);
			model.addAttribute("isNew", false);
		} else {
			recruitForm.setName(name);
			recruitForm.setPhone(phone);
			model.addAttribute("isNew", true);
		}
		
		model.addAttribute("recruitForm", recruitForm);
		
		return "recruit/main"; 
	}
	
	@RequestMapping(value = "/recruit/save.do", method = RequestMethod.POST)
	@ResponseBody
	public Map<String, Object> saveRecruit(@ModelAttribute RecruitVo recruitVo, HttpServletRequest request) {
		return handleRecruitRequest(recruitVo, request, new RecruitAction() {
			public void execute(RecruitVo vo) throws Exception {
				if (vo.getSeq() == null) {
					recruitService.saveRecruitForm(vo);
				} else {
					recruitService.updateRecruitForm(vo);
				}
			}
		});
	}
	
	@RequestMapping(value = "/recruit/submit.do", method = RequestMethod.POST)
	@ResponseBody
	public Map<String, Object> submitRecruit(@ModelAttribute RecruitVo recruitVo, HttpServletRequest request){
		return handleRecruitRequest(recruitVo, request, new RecruitAction() {
			public void execute(RecruitVo vo) throws Exception {
				recruitService.submitRecruitForm(vo);
			}
		});
	}
	
	@RequestMapping(value = "/recruit/saveAdditional.do", method = RequestMethod.POST)
	@ResponseBody
	public Map<String, Object> saveAdditionalInfo(@ModelAttribute RecruitVo recruitVo, HttpServletRequest request) {
		return handleRecruitRequest(recruitVo, request, new RecruitAction() {
			public void execute(RecruitVo vo) throws Exception {
				recruitService.saveAdditionalInfo(vo);
			}
		});
	}
	
	// 공통 요청 처리
	private Map<String, Object> handleRecruitRequest(RecruitVo recruitVo, HttpServletRequest request, RecruitAction action) {
		Map<String, Object> resultMap = new HashMap<String, Object>();
		try {
			recruitVo.setCareerList(bindList(request, "careerList", CareerVo.class));
			recruitVo.setEducationList(bindList(request, "educationList", EducationVo.class));
			recruitVo.setCertificateList(bindList(request, "certificateList", CertificateVo.class));
			
			action.execute(recruitVo);
			
			resultMap.put("result", "success");
		} catch (IllegalArgumentException e) {
			logger.error("입력 검증 오류", e);
			resultMap.put("result", "fail");
			resultMap.put("message", e.getMessage());
		} catch (Exception e) {
			logger.error("시스템 오류", e);
			resultMap.put("result", "fail");
			resultMap.put("message", "시스템 오류가 발생했습니다. 잠시 후 다시 시도해주세요.");
		}
		return resultMap;
	}
	
	// 콜백 인터페이스
	private interface RecruitAction {
		void execute(RecruitVo vo) throws Exception;
	}
	
	// 리스트 데이터 바인딩
	private <T> List<T> bindList(HttpServletRequest request, String listName, Class<T> clazz) throws Exception {
	    Map<Integer, Map<String, String>> indexedData = new HashMap<Integer, Map<String, String>>();
	    
	    java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(listName + "\\[(\\d*)\\]\\.(\\w+)");
	    
	    java.util.Enumeration<String> paramNames = request.getParameterNames();
	    while (paramNames.hasMoreElements()) {
	        String paramName = (String) paramNames.nextElement();
	        java.util.regex.Matcher matcher = pattern.matcher(paramName);
	        
	        if (matcher.find()) {
	            String indexStr = matcher.group(1);
	            String fieldName = matcher.group(2);
	            String value = request.getParameter(paramName);
	            
	            int index = 0;
	            if (indexStr != null && !indexStr.isEmpty()) {
	                index = Integer.parseInt(indexStr);
	            }
	            
	            if (!indexedData.containsKey(index)) {
	                indexedData.put(index, new HashMap<String, String>());
	            }
	            indexedData.get(index).put(fieldName, value);
	        }
	    }
	    
	    List<Integer> sortedKeys = new ArrayList<Integer>(indexedData.keySet());
	    Collections.sort(sortedKeys);
	    
	    List<T> list = new ArrayList<T>();
	    for (Integer key : sortedKeys) {
	        Map<String, String> paramMap = indexedData.get(key);
	        
	        try {
	            java.lang.reflect.Constructor<T> constructor = clazz.getConstructor();
	            T vo = constructor.newInstance();
	            
	            for (Map.Entry<String, String> entry : paramMap.entrySet()) {
	                String fieldName = entry.getKey();
	                String value = entry.getValue();
	                
	                try {
	                    java.lang.reflect.Field field = clazz.getDeclaredField(fieldName);
	                    field.setAccessible(true);
	                    
	                    Object convertedValue = null;
	                    if (value != null && !value.isEmpty()) {
	                        if (field.getType().equals(Date.class)) {
	                            convertedValue = new SimpleDateFormat("yyyy-MM").parse(value);
	                        } else if (field.getType().equals(java.math.BigDecimal.class)) {
	                            convertedValue = new java.math.BigDecimal(value);
	                        } else if (field.getType().equals(Long.class)) {
	                            convertedValue = Long.parseLong(value);
	                        } else {
	                            convertedValue = value;
	                        }
	                    }
	                    field.set(vo, convertedValue);
	                    
	                } catch (NoSuchFieldException e) {
	                    // 필드 없으면 무시
	                }
	            }
	            list.add(vo);
	            
	        } catch (NoSuchMethodException e) {
	            throw new RuntimeException("Class " + clazz.getName() + " must have a default constructor", e);
	        }
	    }
	    
	    return list;
	}
}