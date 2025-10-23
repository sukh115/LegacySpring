package com.spring.mbti.service.impl;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.spring.mbti.dao.MbtiDao;
import com.spring.mbti.service.MbtiService;
import com.spring.mbti.vo.MbtiVo;
import com.spring.mbti.vo.PageVo;

@Service
public class MbtiServiceImpl implements MbtiService {

	   @Autowired
	    private MbtiDao mbtiDao;
	   
	    @Override
	    public List<MbtiVo> selectMbtiList(PageVo pageVo) throws Exception {
	    	return mbtiDao.selectMbtiList(pageVo);
	    }

	    // 라디오 답변을 조건에 맞는 점수로 변환, 질문의 성향에 맞게 점수를 누적
		@Override
		public Map<String, Integer> updateScores(Map<String, Integer> currentScores, Map<String, String> answers) {

		    for (String key : answers.keySet()) {
		    	// Q_ 시작하는 데이터인지 확인
		        if (key.startsWith("Q_")) {
		        		String[] parts = key.split("_");
		        		String boardType = parts[2];
		        	
		            int score = Integer.parseInt(answers.get(key));
		            
		            char firstType = boardType.charAt(0); 
		            char secondType = boardType.charAt(1);
		            
		            String firstTypeStr = String.valueOf(firstType);
		            String secondTypeStr = String.valueOf(secondType);
		            String targetType = (score > 4) ? firstTypeStr : (score < 4) ? secondTypeStr : null;
		            
		            int scoreToAdd = 0;
		            
		            switch (score) {
					case 7:
						targetType = firstTypeStr;
						scoreToAdd = 3;
						break;
					case 6:
						targetType = firstTypeStr;
						scoreToAdd = 2;
						break;
					case 5:
						targetType = firstTypeStr;
						scoreToAdd = 1;
						break;
					case 3:
						targetType = secondTypeStr;
						scoreToAdd = 1;
						break;
					case 2:
						targetType = secondTypeStr;
						scoreToAdd = 2;
						break;
					case 1:
						targetType = secondTypeStr;
						scoreToAdd = 3;
						break;
			        default: scoreToAdd = 0;
		            }

		            if (scoreToAdd > 0) {
		                currentScores.put(targetType, currentScores.getOrDefault(targetType, 0) + scoreToAdd);
		            }
		        }
		    }
		    return currentScores;
		}
		
		// 최종 점수 합산으로 MBTI 유형 판별
		@Override
		public String calculateMbtiType(Map<String, Integer> finalScores, List<String> mbtiOrder) {
		    StringBuilder mbtiBuilder = new StringBuilder();

		    for (int i = 0; i < mbtiOrder.size(); i += 2) {
		        String type1 = mbtiOrder.get(i);
		        String type2 = mbtiOrder.get(i + 1);

		        int score1 = finalScores.getOrDefault(type1, 0);
		        int score2 = finalScores.getOrDefault(type2, 0);

		        if (score1 == score2) {
		            mbtiBuilder.append(type1.compareTo(type2) < 0 ? type1 : type2);
		        } else {
		            mbtiBuilder.append(score1 > score2 ? type1 : type2);
		        }
		    }
		    return mbtiBuilder.toString();
		}


}
