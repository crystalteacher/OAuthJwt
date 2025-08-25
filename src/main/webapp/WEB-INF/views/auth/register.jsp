<%@ page contentType="text/html; charset=UTF-8" %>
<%@ include file="/WEB-INF/views/layout/header.jsp" %>

<h2 class="mb-3">회원가입</h2>

<div class="card p-3" style="max-width:520px;">
    <form id="registerForm">
        <div class="mb-3">
            <label class="form-label">아이디</label>
            <input class="form-control" name="username" required/>
        </div>
        <div class="mb-3">
            <label class="form-label">비밀번호</label>
            <input class="form-control" type="password" name="password" required/>
        </div>
        <div class="mb-3">
            <label class="form-label">이름</label>
            <input class="form-control" name="name" required/>
        </div>
        <div class="mb-3">
            <label class="form-label">이메일</label>
            <input class="form-control" type="email" name="email"/>
        </div>
        <button class="btn btn-success w-100" type="submit">가입하기</button>
    </form>
</div>


<script>
    document.getElementById('registerForm').addEventListener('submit', async (e)=>{
        e.preventDefault();
        const f = e.target;
        const payload = {
            username: f.username.value,
            password: f.password.value,
            name: f.name.value,
            email: f.email.value
        };
        const res = await fetch('/api/auth/register', {
            method:'POST',
            headers:{'Content-Type':'application/json'},
            body: JSON.stringify(payload)
        });
        if(res.ok){
            const data = await res.json();
            document.cookie = `ACCESS_TOKEN=${data.accessToken}; path=/`;
            alert('가입 및 로그인 완료');
            location.href = '/users/mypage';
        }else{
            const txt = await res.text();
            alert('회원가입 실패: ' + txt);
        }
    });
</script>

<%@ include file="/WEB-INF/views/layout/footer.jsp" %>