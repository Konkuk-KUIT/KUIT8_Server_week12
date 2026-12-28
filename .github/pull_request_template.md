## 11주차 코드 이전 커밋

- `chore: 11주차 코드 이전` 커밋 해시:

## 1단계: 인증·인가

### 로그인이 필요한 API

| 메서드 | URI | 로그인 필요 | 이유 |
| --- | --- | --- | --- |
| GET | `/members/me` | O | 토큰 주인의 정보만 보여 줘야 함 (필수) |
|  |  |  |  |
|  |  |  |  |

- 같은 URI에서 HTTP 메서드별로 로그인 필요 여부를 구분한 방식:

### 응답 확인 (curl 또는 Postman 캡처)

- [ ] 로그인 → Access Token 응답
- [ ] `GET /members/me` 응답
- [ ] 토큰 없이 호출 → 401
- [ ] 다른 회원 토큰으로 수정·삭제 → 403
- [ ] 본인 토큰으로 같은 요청 → 성공

### 추가한 테스트

-

## 2단계: 3티어 docker compose와 CI

- [ ] `docker compose ps` 결과 (nginx, app, mysql)
- [ ] `http://localhost`로 호출한 로그인 응답
- [ ] `http://localhost:8080` 접속이 안 되는 결과
- [ ] GitHub Actions 성공 화면
- [ ] `.env`가 커밋되지 않았고 `.env.example`만 있음

## 선택 미션 (한 것만)

-

## 트러블 슈팅

-
