<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>

<!DOCTYPE html>
<html lang="ko">
<head>
  <meta charset="UTF-8"/>
  <title>MyProject</title>
  <link rel="stylesheet" href="/css/style.css"/>
  <link rel="stylesheet"
        href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css"/>
</head>
<body>
<header>
  <nav class="navbar navbar-expand-lg navbar-light bg-light px-3">
    <a class="navbar-brand" href="/">MyProject</a>
    <div class="ms-auto">
      <a class="btn btn-outline-primary me-2" href="/auth/login">로그인</a>
      <a class="btn btn-primary" href="/auth/register">회원가입</a>
      <a class="btn btn-danger ms-2" href="/logout">로그아웃</a>
      <a class="btn btn-secondary ms-2" href="/oauth2/authorization/google">Google 로그인</a>
    </div>
  </nav>
</header>