<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>MBTI 검사 결과</title>
</head>
<body>
    <h2>MBTI 결과</h2>
    <h1>${mbtiResult}</h1>
    <a href="/mbti/mbtiTest.do">다시 검사하기</a>
</body>
</html>