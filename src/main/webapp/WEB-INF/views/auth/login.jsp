<%@ page contentType="text/html; charset=UTF-8" %>
<%@ include file="/WEB-INF/views/layout/header.jsp" %>

<h2 class="mb-3">로그인</h2>
<div class="card p-3" style="max-width:420px;">
    <form id="loginForm">
        <div class="mb-3">
            <label class="form-label">아이디</label>
            <input class="form-control" name="username" required/>
        </div>
        <div class="mb-3">
            <label class="form-label">비밀번호</label>
            <input class="form-control" type="password" name="password" required/>
        </div>
        <button class="btn btn-primary w-100" type="submit">로그인 (JWT)</button>
    </form>

    <hr/>
    <a class="btn btn-outline-danger w-100" href="/oauth2/authorization/google">Google 로그인</a>
</div>


<script>
    document.getElementById('loginForm').addEventListener('submit', async (e)=>{
        e.preventDefault();
        const form = e.target;
        const payload = {
            username: form.username.value,
            password: form.password.value
        };
        const res = await fetch('/api/auth/login', {
            method:'POST',
            headers:{'Content-Type':'application/json'},
            body: JSON.stringify(payload)
        });
        if(res.ok){
            const data = await res.json();
            // 토큰을 쿠키로 저장하거나 로컬스토리지 저장 (여기선 쿠키로 저장)
            document.cookie = `ACCESS_TOKEN=${data.accessToken}; path=/`;
            alert('로그인 성공');
            location.href = '/users/mypage';
        }else{
            alert('로그인 실패');
        }
    });
</script>

<%@ include file="/WEB-INF/views/layout/footer.jsp" %>