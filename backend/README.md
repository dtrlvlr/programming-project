# 포포링크 백엔드

Java 17과 Spring Boot 3.5로 만든 시작 프로젝트입니다. 국가동물보호정보시스템 구조동물 조회 API에서 개 정보를 페이지 단위로 받아오고, 공통 개체 스키마로 정리한 뒤 종료/만료 공고를 제외합니다.

## 지금 들어 있는 흐름

`AnimalPublicApiClient`가 원본 JSON을 요청하고, `AnimalDataCleaner`가 날짜·체중·성별·중성화 여부를 정리합니다. `ActivityTagMapper`는 품종명 기반으로 활동량 태그를 붙이며, `AnimalImportService.previewDogs()`가 페이지를 모아 변환 결과를 미리보기로 돌려줍니다. PostgreSQL 연결과 JPA 저장소도 추가했습니다. `(source, sourceId)`가 이미 있으면 덮어 갱신합니다.

조회 API는 `GET /api/animals?page=0&size=20`으로 목록을 페이지 단위로, `GET /api/animals/{sourceId}`로 상세 정보를 제공합니다. 회원 API는 `POST /api/auth/signup`, `POST /api/auth/login`, `GET /api/auth/me`입니다. 입양 신청 API는 입양자 전용 `POST /api/applications`, `GET /api/applications/mine`, `PATCH /api/applications/{id}/withdraw`입니다. 관리자는 `GET /api/admin/applications`, `PATCH /api/admin/applications/{id}/decision`으로 신청을 처리할 수 있습니다. 견주는 `/api/owner/animals` 아래에서 본인 등록 개체를 관리하고, 회원은 `POST /api/reports`, `GET /api/reports/mine`으로 신고를 제출·조회합니다. 관리자는 `GET /api/admin/reports`, `PATCH /api/admin/reports/{id}`로 신고를 처리하고 `POST /api/admin/animals/sync`로 공공 API를 다시 동기화합니다. 로그인 응답의 `accessToken`을 프론트엔드가 보관하고 인증이 필요한 요청에 `Authorization: Bearer <accessToken>` 헤더로 보내면 됩니다.

## 로컬 실행 준비

1. Java 17 이상, Maven 3.6.3 이상, PostgreSQL을 설치합니다.
2. PostgreSQL에 `popolink` 데이터베이스를 만들고, 연결 정보가 기본값과 다르면 `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD` 환경 변수를 설정합니다.
3. 공공데이터포털의 [구조동물 조회 서비스](https://www.data.go.kr/data/15098931/openapi.do)를 활용 신청하고 인증키를 발급받습니다.
4. 인증키를 `ANIMAL_API_SERVICE_KEY` 환경 변수에 설정합니다. URL 인코딩 전 일반 인증키를 사용하세요.
5. JWT 서명키를 한 번 생성해 `JWT_SECRET_BASE64` 환경 변수에 설정합니다. PowerShell에서는 아래 명령을 사용할 수 있습니다.

   ```powershell
   $bytes = New-Object byte[] 32
   $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
   $rng.GetBytes($bytes)
   $env:JWT_SECRET_BASE64 = [Convert]::ToBase64String($bytes)
   ```

   같은 개발 환경을 유지할 동안에는 같은 키를 계속 사용하세요. 키는 공개하거나 저장소에 올리지 마세요.

6. 저장 없이 API 결과만 확인할 때 `ANIMAL_API_PREVIEW_ON_START=true`로 설정합니다. DB에 저장·갱신할 때는 대신 `ANIMAL_API_SYNC_ON_START=true`로 설정합니다.
7. `mvn spring-boot:run`으로 실행합니다. 수집은 최대 20페이지까지입니다. 프론트엔드는 `http://localhost:8080`을 백엔드 주소로 사용합니다. 허용 프론트엔드 주소가 다르면 `FRONTEND_ORIGIN`을 설정합니다.

관리자 동기화는 서버를 켠 뒤 `POST /api/admin/animals/sync`로 필요할 때 실행할 수 있습니다. `ANIMAL_API_SYNC_ON_START=true`이면 앱 시작 때도 한 번 동기화합니다. `ANIMAL_API_SCHEDULED_SYNC_ENABLED=true`로 정기 수집을 켜면 첫 실행 1분 뒤부터 기본 24시간 간격으로 갱신합니다. 간격은 `ANIMAL_API_SYNC_INTERVAL_MS`(밀리초)로 조정합니다. 관리자 API는 `ADMIN` 역할의 Bearer 토큰이 필요합니다.

## 회원 API 사용 예

회원가입 요청 예시:

```json
{
  "name": "홍길동",
  "email": "user@example.com",
  "password": "password123",
  "role": "ADOPTER"
}
```

`role`은 `ADOPTER`(입양자) 또는 `OWNER`(견주)로 선택할 수 있고, 생략하면 `ADOPTER`가 됩니다. `ADMIN`은 공개 회원가입으로 만들 수 없습니다. 로그인은 이메일과 비밀번호를 보내며, 성공하면 만료 2시간인 Bearer 토큰을 받습니다. `GET /api/auth/me`는 토큰이 필요합니다. 비밀번호는 원문으로 저장하지 않고 Spring Security의 인코더로 해시해 저장합니다.

## 입양 신청 API 예

입양자 토큰으로 `POST /api/applications`에 아래처럼 보냅니다.

```json
{
  "animalSourceId": "공공API의 유기번호",
  "phoneNumber": "010-1234-5678",
  "message": "생활 환경과 반려 경험을 적어주세요."
}
```

입양자는 본인 신청만 확인하고 대기 중인 신청을 철회할 수 있습니다. 관리자는 신청을 확인한 뒤 `{"status":"ACCEPTED"}` 또는 `{"status":"REJECTED"}`로 결정합니다. 이미 수락된 신청이 있는 개체에는 추가 신청을 받지 않습니다. 신청자의 전화번호와 이메일은 본인에게 보이며, 관리자에게는 신청이 수락된 뒤 공개됩니다. 공개 회원가입으로 관리자를 만들 수 없으므로, 로컬 개발에서 관리자 화면을 확인할 때는 먼저 가입한 뒤 PostgreSQL에서 해당 이메일을 지정해 역할을 변경하고 다시 로그인해 새 토큰을 받습니다.

```sql
UPDATE members SET role = 'ADMIN' WHERE email = 'admin@example.com';
```

견주가 등록한 개체는 지금 공공 API 개체와 별도 테이블에 저장됩니다. 팀에서 `source` 통합 방식을 정한 뒤 입양 신청과 매칭 목록에 연결하면 됩니다.

## 견주 동물 관리

- `POST /api/owner/animals`: 동물 등록, multipart 형식의 `animal` JSON 파트와 선택적 `image` 파일
- `GET /api/owner/animals` 및 `GET /api/owner/animals/{id}`: 본인 등록 개체 조회
- `PUT /api/owner/animals/{id}`: 본인 개체 수정, 새 사진은 선택 사항
- `PATCH /api/owner/animals/{id}/status`: `{"status":"OPEN"}` 또는 `{"status":"CLOSED"}`로 공개·마감

사진은 JPEG 또는 PNG만 받으며 5MB, 1,200만 픽셀로 제한합니다. `uploads/animals`에 저장하고 `/uploads/animals/{파일명}`으로 제공합니다. Docker Compose 실행 시 사진 폴더는 볼륨에 보존됩니다.

## 신고 관리

신고 요청 예시 (`POST /api/reports`):

```json
{
  "targetType": "PUBLIC_API_ANIMAL",
  "targetId": "공공API의 유기번호",
  "reason": "ALREADY_ADOPTED",
  "details": "이미 입양된 것으로 확인했습니다."
}
```

`targetType`은 `PUBLIC_API_ANIMAL` 또는 `OWNER_ANIMAL`입니다. 견주 개체의 `targetId`는 개체 ID를 문자열로 보냅니다. 관리자는 `GET /api/admin/reports?status=PENDING`으로 대기 신고를 확인하고, `PATCH /api/admin/reports/{id}`에 `{"status":"APPROVED","adminNote":"확인 완료"}` 또는 `REJECTED`를 보냅니다. 신고자 이름과 이메일은 관리자 화면에서 마스킹됩니다. 신고가 승인되면 해당 개체를 입양 후보 목록에서 숨깁니다. 관리자 오판 등으로 다시 공개해야 할 때는 `PATCH /api/admin/animals/{sourceId}/visibility` 또는 `PATCH /api/admin/owner-animals/{id}/visibility`에 `{"visible":true}`를 보냅니다.

## Docker Compose 실행

Docker Desktop을 설치한 뒤 프로젝트 폴더에서 아래처럼 시작할 수 있습니다.

1. `.env.example`을 복사해 `.env`를 만들고 DB 비밀번호와 `JWT_SECRET_BASE64`를 설정합니다. JWT 키 생성은 위 PowerShell 예시를 사용하고, 생성된 값을 `.env`에 넣습니다.
2. `docker compose up --build`를 실행합니다.
3. 브라우저나 프론트엔드에서 `http://localhost:8080`을 사용합니다.

PostgreSQL과 사진 저장소는 Docker 볼륨에 보관됩니다. 공공 API 자동 수집은 기본으로 꺼져 있습니다. 로그인한 관리자 토큰으로 `POST /api/admin/animals/sync`를 호출해 동기화하거나, `.env`에서 `ANIMAL_API_SCHEDULED_SYNC_ENABLED=true`로 설정해 하루 간격 수집을 켤 수 있습니다.

공공 API 인증키, JWT 서명키, `.env` 파일은 저장소에 올리지 마세요. `ddl-auto: update`는 과제 개발 편의를 위한 설정입니다. 현재 실행 환경에서 Java와 Maven을 찾지 못해 빌드나 실제 연동은 확인하지 못했습니다.

## 정리 규칙 메모

- `desertionNo`를 외부 원본 식별자로 사용합니다.
- `(source, sourceId)` 조합은 중복 저장하지 않고 기존 레코드를 갱신합니다. 같은 동기화에서 종료 상태가 확인된 개체는 `active=false`로 저장하여 목록 API에서 제외합니다.
- API 응답의 `happenDt`, `noticeEdt`를 날짜로 바꿉니다.
- 체중 문자열에서 숫자를 뽑아 kg 숫자로 저장합니다.
- 입양/반환/종료/만료/안락사/자연사 상태와 공고 종료일이 지난 개체를 제외합니다.
- 활동량은 일부 알려진 품종명으로 붙이는 임시 추정 태그입니다. 실제 개별 활동량을 확정하는 정보가 아니므로, 추후 보호소 설명이나 팀 매칭 규칙에 맞춰 조정해야 합니다.
- 페이지당 최대 1,000건, 최대 20페이지까지 한 번에 가져오도록 제한했습니다.

## 매칭 엔진 통합 추가

통합 폴더 루트의 `native/`에는 B파트의 C 엔진과 CLI 어댑터가 있습니다. Java API는 다음 매칭 요청을 인증된 역할에 한해 받습니다.

- `POST /api/matches/adoption` — ADOPTER 토큰, 보호자 프로필과 후보 개체 배열 필요
- `POST /api/matches/rehoming` — OWNER 토큰, 반려견 프로필을 받고 공개 동의한 입양 희망자 후보는 서버가 DB에서 조회

Java가 각 후보 쌍마다 C CLI를 실행하고 점수순 결과를 반환합니다. 로컬에서는 프로젝트 루트에서 C를 빌드하고 `MATCHER_EXECUTABLE`을 실행 파일 경로로 지정해야 합니다. Compose는 통합 폴더 루트를 build context로 사용하며, Dockerfile이 C와 Java를 함께 빌드합니다. 요청 예시는 루트 `contracts/api-examples.json`을 참고하세요.

C파트 정적 화면은 GET /api/animals에서 실제 동기화 데이터를 불러오며, 입양 상담 신청과 견주 개체 등록도 백엔드 API에 요청합니다. 입양 희망자 생활 프로필과 역방향 매칭은 아래 API를 사용합니다.


## 입양 희망자 생활 프로필과 역방향 매칭

- `GET /api/adopter-profile/me`, `PUT /api/adopter-profile/me`: 로그인한 ADOPTER의 주거, 마당, 부재시간, 동거동물, 활동 선호, 경험, 예산 및 역방향 매칭 공개 동의 상태를 저장/조회합니다.
- 입양 설문을 제출하면 프로필을 갱신합니다. `availableForRehoming=true`에 동의한 회원 프로필만 후보로 검색됩니다.
- `POST /api/matches/rehoming`은 OWNER JWT와 반려견 프로필을 받고, 서버가 공개 동의한 입양자 프로필을 조회한 뒤 B 엔진으로 순위를 계산합니다. 후보의 연락처와 이메일은 결과에 포함되지 않습니다.
- 프로필은 `adopter_matching_profiles` 테이블에 저장되며, Hibernate `ddl-auto: update`로 개발 DB에 추가됩니다.


