<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<jsp:include page="/WEB-INF/views/layout/header.jsp" />

<div class="container" style="text-align:center; margin-top:50px;">
    <h2>🎉 회원가입이 완료되었습니다 🎉</h2>
    <p>가입해 주셔서 감사합니다.<br> 이제 로그인하실 수 있습니다.</p>

    <div style="margin-top:20px;">
        <a href="/auth/login" class="btn btn-primary">로그인 하러 가기</a>
    </div>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp" />