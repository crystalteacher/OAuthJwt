<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="/WEB-INF/views/layout/header.jsp" %>

<html>
<head>
    <title>마이페이지</title>
</head>
<body>
<h2>마이페이지</h2>
<p><strong>아이디:</strong> ${user.username}</p>
<p><strong>이름:</strong> ${user.name}</p>
<p><strong>이메일:</strong> ${user.email}</p>
<p><strong>가입일:</strong> ${user.createdAt}</p>
</body>
</html>

<%@ include file="/WEB-INF/views/layout/footer.jsp" %>