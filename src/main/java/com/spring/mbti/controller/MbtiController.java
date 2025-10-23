package com.spring.mbti.controller;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpSession;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.spring.board.HomeController;
import com.spring.mbti.service.MbtiService;
import com.spring.mbti.vo.MbtiVo;
import com.spring.mbti.vo.PageVo;

@Controller
public class MbtiController {

	@Autowired
	private MbtiService mbtiService;
	
	private static final Logger logger = LoggerFactory.getLogger(HomeController.class);
	
	// 불변 2차원 배열로 MBTI 유형 그룹 생성
	private static final String[][] MBTI_TYPE_GROUPS = {
		{"EI", "IE"},
		{"NS", "SN"},
		{"FT", "TF"},
		{"JP", "PJ"},
	};
	
	// MBTI 질문 페이지
	@RequestMapping(value = "/mbti/mbtiTest.do", method = RequestMethod.GET)
	public String mbtiList(Model model, HttpSession session,
			@RequestParam(value = "pageNo",required = false, defaultValue = "1") int pageNo) throws Exception{
		
		// 세션에 저장소가 없으면 생성
        if (session.getAttribute("mbtiScores") == null) {
            session.setAttribute("mbtiScores", new HashMap<String, Integer>());
        }
		
        PageVo pageVo = new PageVo();
		pageVo.setPageNo(pageNo);
        
		// 페이지 번호에 맞춰서 유형 그룹 설정
		pageVo.setBoardTypes(MBTI_TYPE_GROUPS[pageNo - 1]);
		
		// 페이지 질문 목록 서비스 호출
		List<MbtiVo> mbtiList = mbtiService.selectMbtiList(pageVo);
		
		model.addAttribute("mbtiList", mbtiList);
		model.addAttribute("pageNo", pageNo);
		
		return "mbti/mbtiTest";
	}
	
	// MBTI 답변 제출하고 처리, 점수 계산, 다음페이지 이동(RESTFUL하지 못하다고 생각핮)
	@RequestMapping(value = "/mbti/mbtiSubmit.do", method = RequestMethod.POST)
	public String mbtiSubmit(@RequestParam Map<String, String> params, HttpSession session, RedirectAttributes redirectAttributes) throws Exception {
	    @SuppressWarnings("unchecked")
	    Map<String, Integer> mbtiScores = (Map<String, Integer>) session.getAttribute("mbtiScores");
	    if (mbtiScores == null) {
	        mbtiScores = new HashMap<String, Integer>();
	    }

	    // 점수 계산 서비스 호출
	    Map<String, Integer> updatedScores = mbtiService.updateScores(mbtiScores, params);

	    logger.info("세션에 값 들어가는지 확인: " + updatedScores.toString());
	    session.setAttribute("mbtiScores", updatedScores);

	    int pageNo = 1;
	    try {
	        pageNo = Integer.parseInt(params.get("pageNo"));
	    } catch (Exception e) {
	        // 기본값 유지
	    }

	    if (pageNo < 4) {
	        // 다음 질문 페이지로 리다이렉트
	        return "redirect:/mbti/mbtiTest.do?pageNo=" + (pageNo + 1);
	    } else {
	        // 최종 결과 계산

	        @SuppressWarnings("unchecked")
	        List<String> mbtiOrder = (List<String>) session.getAttribute("mbtiOrder");
	        if (mbtiOrder == null) {
	            mbtiOrder = Arrays.asList(new String[] {"E", "I", "N", "S", "F", "T", "J", "P"});
	        }

	        String finalMbtiType = mbtiService.calculateMbtiType(updatedScores, mbtiOrder);

	        redirectAttributes.addFlashAttribute("mbtiResult", finalMbtiType);

	        // 세션 정리
	        session.removeAttribute("mbtiScores");
	        session.removeAttribute("mbtiOrder");

	        // 결과 페이지로 리다이렉트
	        return "redirect:/mbti/mbtiResult.do";
	    }
	}
	
	// MBTI 결과 페이지
	@RequestMapping(value = "/mbti/mbtiResult.do", method = RequestMethod.GET)
	public String mbtiResult() {
		return "mbti/mbtiResult";
	}
}
