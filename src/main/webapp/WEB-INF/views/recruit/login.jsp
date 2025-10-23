<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<title>login</title>
<style>
    body { font-family: sans-serif; padding: 20px; }
    .login-container { max-width: 300px; margin: 0 auto; }
    h2 { text-align: center; padding-bottom: 10px; }
    .input-group { margin-bottom: 15px; }
    input[type="text"] { width: 100%; padding: 8px; box-sizing: border-box; }
    button { width: 100%; padding: 10px; cursor: pointer; }
</style>
</head>
<body>
    <div class="login-container">
        <h2>입사지원</h2>
        
        <form id="loginForm" action="<c:url value='/recruit/checkLogin.do'/>" method="post" accept-charset="UTF-8" onsubmit="return validateLogin()">
            <div class="input-group">
                <input type="text" name="name" id="name" placeholder="이름" required>
            </div>
            <div class="input-group">
                <input type="text" name="phone" id="phone" placeholder="휴대폰번호" required>
            </div>
            <button type="submit">입사지원</button>
        </form>
    </div>

<script type="text/javascript">
function validateLogin() {
    const phoneRegex = /^0\d{1,2}-?\d{3,4}-?\d{4}$/;
    
    var nameInput = document.getElementById('name');
    var phoneInput = document.getElementById('phone');
    
    // 이름 검증
    if (!nameInput.value || nameInput.value.trim() === '') {
        alert('이름을 입력해주세요.');
        nameInput.focus();
        return false;
    }
    
    // 휴대폰 번호 검증
    if (!phoneInput.value || phoneInput.value.trim() === '') {
        alert('휴대폰번호를 입력해주세요.');
        phoneInput.focus();
        return false;
    }
    
    if (!phoneRegex.test(phoneInput.value.trim())) {
        alert('올바른 전화번호 형식이 아닙니다. (예: 010-1234-5678)');
        phoneInput.focus();
        return false;
    }
    
    return true;
}
</script>
</body>
</html>