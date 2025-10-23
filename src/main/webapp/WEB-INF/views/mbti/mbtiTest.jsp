<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@include file="/WEB-INF/views/common/common.jsp"%>
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<title>mbtiList</title>
</head>
<script type="text/javascript">

	$j(document).ready(function(){
        $('#mbtiForm').submit(function(e){
            var totalQuestions = ${mbtiList.size()};
            var answeredCount = 0;
        
        var names = {};
        $('input[type="radio"]').each(function() {
            names[$(this).attr('name')] = true;
        });
        
        for (var name in names) {
            if ($('input[name="' + name + '"]:checked').length > 0) {
                answeredCount++;
            }
        }

        if(answeredCount < totalQuestions) {
            alert('모든 문항에 답변해주세요.');
            e.preventDefault();
        }
    });
});

</script>
<body>
    <h2 align="center">${pageNo} / 4</h2>
    <form id="mbtiForm" action="/mbti/mbtiSubmit.do" method="post">
        <input type="hidden" name="pageNo" value="${pageNo}">

        <c:forEach var="item" items="${mbtiList}" varStatus="status">
        <div>
        	<h4>Q${item.boardNum}. ${item.boardComment}</h4>
    		 <div>
                <label>매우 동의 <input type="radio" name="Q_${item.boardNum}_${item.boardType}" value="7" required></label>
				<label>동의 <input type="radio" name="Q_${item.boardNum}_${item.boardType}" value="6"></label>
                <label>약간 동의 <input type="radio" name="Q_${item.boardNum}_${item.boardType}" value="5"></label>
                <label>보통 <input type="radio" name="Q_${item.boardNum}_${item.boardType}" value="4"></label>
                <label>약간 비동의 <input type="radio" name="Q_${item.boardNum}_${item.boardType}" value="3"></label>
                <label>비동의 <input type="radio" name="Q_${item.boardNum}_${item.boardType}" value="2"></label>
                <label>매우 비동의 <input type="radio" name="Q_${item.boardNum}_${item.boardType}" value="1"></label>
            </div>
        </div>
        </c:forEach>
        <br>
        <button type="submit">
            <c:if test="${pageNo < 4}">다음 페이지</c:if>
            <c:if test="${pageNo == 4}">결과 보기</c:if>
        </button>
    </form>
</body>
</html>