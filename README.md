# KUIT 8기 서버 파트 12주차 · JWT 인증·인가와 3티어 docker compose

11주차에 만든 배달 앱 API를 이어서 사용합니다. 1단계에서는 로그인하면 JWT를 발급하고, 로그인한 회원만, 그리고 본인만 쓸 수 있는 API를 만듭니다. 2단계에서는 Web 서버(Nginx), WAS(내 Spring 앱), DB(MySQL)를 docker compose로 한 번에 띄우고, push할 때마다 테스트가 자동으로 돌아가는 CI를 만듭니다.

- [12주차 워크북](https://app.notion.com/p/4340adbca4ca81baafd3f48c5fbb4d1d)
- [12주차 미션 상세 요구사항](https://app.notion.com/p/4340adbca4ca81f4b3bcfffcd977d8c0) (요구사항, 힌트, 예시 코드는 여기에 있습니다)
- 강의 영상과 마감일은 디스코드 공지를 확인해 주세요.

## 0. 시작하기 — 11주차 코드 옮기기

이번 주는 시작 코드가 없습니다. **각자 11주차에 구현한 코드**에서 출발합니다.

1. 이 저장소를 본인 계정으로 Fork하고 clone한 뒤, 이름 또는 닉네임으로 브랜치를 만듭니다.
   ```sh
   git clone https://github.com/YOUR_GITHUB_ID/KUIT8_Server_week12.git
   cd KUIT8_Server_week12
   git switch -c YOUR_NICKNAME
   ```
2. 본인의 **11주차 브랜치**에서 아래 파일을 이 저장소의 **최상위 폴더**로 복사합니다. 이 저장소에 있는 `README.md`, `.coderabbit.yaml`, `.github/`, `.gitignore`는 덮어쓰지 않습니다.
   ```text
   src/  build.gradle  settings.gradle  gradle/  gradlew  gradlew.bat
   ```
3. 복사한 상태 그대로, **아무것도 고치지 않고** 첫 커밋을 합니다. 이 커밋을 분리해야 PR에서 12주차에 바꾼 부분만 리뷰할 수 있습니다. PR 본문에 이 커밋의 해시를 적어 주세요.
   ```sh
   git add .
   git commit -m "chore: 11주차 코드 이전"
   ```
4. `./gradlew test`, `./gradlew bootRun`으로 11주차 기능이 그대로 동작하는지 확인합니다.
5. 2단계에는 Docker가 필요합니다. [Docker Desktop](https://www.docker.com/products/docker-desktop/)을 설치하고 `docker --version`, `docker compose version`이 나오는지 확인해 주세요.

### 실행 환경

- JDK 21, MySQL (11주차와 동일). DB 계정은 11주차처럼 `DATASOURCE_USERNAME`, `DATASOURCE_PASSWORD`, `DATASOURCE_URL_LOCAL` 환경 변수로 넘깁니다.
- 이번 주에는 `JWT_SECRET` 환경 변수가 추가됩니다. **32바이트 이상**의 값을 쓰고, 코드나 설정 파일에 적어서 커밋하지 않습니다.
- Windows PowerShell에서는 `.\gradlew.bat`을 사용합니다.
- `./gradlew: Permission denied`가 나오면 `git update-index --chmod=+x gradlew`로 실행 권한을 커밋합니다.

## 1단계 — 인증·인가

| 요구사항 | 내용 |
|---|---|
| 1 | `POST /members/login` 성공 시 Access Token(JWT) 응답. 생성·검증은 `JwtProvider` 한 곳에서. Payload에는 `sub`, `iat`, `exp`만 |
| 2 | Secret Key는 `JWT_SECRET` 환경 변수로 받기. 테스트 설정에는 테스트 전용 값 |
| 3 | 로그인이 필요한 API 2개 이상 고르고 PR에 표로 정리. `GET /members/{memberId}`는 **필수로** `GET /members/me`로 변경 |
| 4 | `AuthInterceptor`로 `Authorization: Bearer {토큰}` 검사. 없음·형식 오류·위조·만료는 **401** |
| 5 | `@LoginMember` + `HandlerMethodArgumentResolver`로 컨트롤러에 회원 ID 넣기 |
| 6 | 본인만 수정·삭제할 수 있는 API에서 다른 회원이 요청하면 **403** |
| 7 | 테스트: 토큰 없이 → 401, 다른 회원 토큰 → 403, 본인 토큰 → 성공 |

- JJWT `0.13.0`을 사용합니다. 예제를 찾을 때는 0.12 이상 버전인지 확인하세요.
- 401·403은 새 예외 클래스 없이 11주차 `ErrorStatus`의 `UNAUTHORIZED`, `FORBIDDEN`으로 던집니다.
- Spring Security는 사용하지 않습니다.

## 2단계 — 3티어를 docker compose로 띄우기

```text
내 브라우저/curl ──:80──▶ [nginx] ──app:8080──▶ [app] ──mysql:3306──▶ [mysql]
                         Web 서버            WAS (내 코드)          DB
```

| 요구사항 | 내용 |
|---|---|
| 8 | 최상위 폴더에 `Dockerfile` 작성 (`eclipse-temurin:21-jre`) |
| 9 | `docker-compose.yml`에 `app`(`build: .`), `mysql`(`mysql:8.4`) 정의. 비밀 값은 `.env`, volume으로 데이터 유지 |
| 10 | `nginx`(`nginx:1.28`) 추가, `nginx/default.conf`로 리버스 프록시. 80번 포트만 공개 |
| 11 | `.github/workflows/ci.yml`로 push·PR마다 JDK 21 `./gradlew test`. Fork의 Actions 탭에서 성공 확인 |

```sh
./gradlew bootJar
docker compose up -d --build
docker compose ps
docker compose down        # 데이터는 남김
docker compose down -v     # volume까지 삭제
```

- `.env`는 커밋하지 않고, 값을 비운 `.env.example`만 커밋합니다. (`.gitignore`에 `.env`가 들어 있습니다)
- `http://localhost`로는 동작하고, `http://localhost:8080`으로는 접속되지 않아야 합니다.
- Fork한 저장소는 Actions가 꺼져 있을 수 있습니다. Actions 탭에서 켜 주세요.

### 완성 후 저장소 구조

```text
KUIT8_Server_week12/
├── .github/
│   ├── pull_request_template.md   # 제공
│   └── workflows/ci.yml           # 요구사항 11
├── nginx/default.conf             # 요구사항 10
├── src/                           # 11주차 코드 + 12주차 변경
├── Dockerfile                     # 요구사항 8
├── docker-compose.yml             # 요구사항 9·10
├── .env.example                   # 값은 비워서 커밋
├── build.gradle ...
└── README.md
```

## 선택

1. Actions로 이미지를 Docker Hub에 올리기 (`linux/amd64,linux/arm64`)
2. EC2에 배포하기 — 이번 주가 서버 과정의 마지막 강의이고, 실제 배포는 팀 프로젝트에서 각 팀이 직접 진행합니다. **과금에 주의**하세요. 퍼블릭 IPv4는 사용 중에도 시간당 요금이 붙고, 끝나면 인스턴스를 종료(terminate)합니다.
3. Refresh Token
4. 로그인 실패 응답(404 vs 401) 생각해 보기

## 제출 방법

1. 본인 Fork 저장소의 이름·닉네임 브랜치에서 진행합니다. 별도의 이름 폴더는 만들지 않습니다.
2. commit하고 본인 브랜치에 push합니다. **`.env`가 커밋되지 않았는지** 꼭 확인하세요.
3. **base 저장소 `Konkuk-KUIT/KUIT8_Server_week12`, base 브랜치 `main`**으로 PR을 생성합니다.
4. PR 본문은 제공된 PR 템플릿을 따라 작성합니다.
