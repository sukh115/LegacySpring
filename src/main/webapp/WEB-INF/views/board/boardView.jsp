<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@include file="/WEB-INF/views/common/common.jsp"%>    
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<title>boardView</title>
</head>
<script type="text/javascript">

	$j(document).ready(function(){
		
		$j("#delete").on("click",function(){
	        var boardNum = $j("input[name='boardNum']").val();
	        var boardType = $j("input[name='boardType']").val();
			var url = "/board/" + boardNum + "/" + boardType + "/boardDelete.do";
			
			$j.ajax({
			    url : url,
			    dataType: "json",
			    type: "POST",
			    success: function(data, textStatus, jqXHR)
			    {
					alert("삭제 성공");
					
					alert("상태"+data.success);
					
					location.href = "/board/boardList.do?pageNo=1";
			    },
			    error: function (jqXHR, textStatus, errorThrown)
			    {
			    	alert("실패");
			    }
			});
		});
	});
	

</script>
<body>
<form class="boardDelete">
    <input type="hidden" name="boardNum" value="${board.boardNum}">
    <input type="hidden" name="boardType" value="${board.boardType}">
</form>
<table align="center">
	<tr>
		<td>
			<table border ="1">
				<tr>
					<td width="120" align="center">
					Title
					</td>
					<td width="400">
					${board.boardTitle}
					</td>
				</tr>
				<tr>
					<td height="300" align="center">
					Comment
					</td>
					<td>
					${board.boardComment}
					</td>
				</tr>
				<tr>
					<td align="center">
					Writer
					</td>
					<td>
					</td>
				</tr>
			</table>
		</td>
	</tr>
	<tr>
		<td align="right">
			<a href="/board/${board.boardNum}/${board.boardType}/boardUpdate.do">수정</a>
			<input id="delete" type="button" value="삭제">
			<a href="/board/boardList.do">List</a>
		</td>
	</tr>
</table>	
</body>
</html>