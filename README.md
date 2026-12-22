# CSV 정산 데이터 검증 플랫폼

사업장·판매·정산·추가 정산 CSV를 행 단위로 검증해 저장하고, 월별·사업장별 미정산 금액을 보여주는 웹 서비스입니다.

![대시보드 화면](docs/images/dashboard.png)

## 기술 스택

| 구분 | 사용 기술 |
|---|---|
| Backend | Java 17, Spring Boot 4, JdbcTemplate, OpenCSV |
| Database | Oracle 11g |
| Frontend | React (Create React App) |
| 배포 | WSL(Ubuntu), Spring Boot jar 단독 실행 (React 빌드 포함) |

## 주요 기능

- **CSV 4종 업로드**: 사업장·판매·정산·추가 정산 파일을 행 단위로 검증해 통과 행은 저장하고, 실패 행은 줄 번호와 사유를 반환
- **반려 사유 분류**: 누락 / 형식 / 참조 없음 / 중복 / 규칙 위반으로 나눠 화면에 표시
- **미정산 조회**: 월·사업장을 골라 판매·정산·추가 정산·남은 금액 확인
- **일괄 업로드**: `POST /api/upload`로 4개 파일을 한 번에 처리, 하나라도 실패하면 전체 롤백

![업로드 결과 화면](docs/images/upload-result.png)

## 핵심 설계 결정

### 1. 검증 순서 통일: 누락 → 형식 → 존재 → 규칙
- **문제**: 파일마다 검사 순서가 달라 같은 오류에도 다른 사유가 나옴
- **선택**: 모든 업로드에 같은 순서를 적용하고, 처음 걸린 사유 하나만 반환
- **구현**: 검증은 `CSVValidationService`, 형식 검사는 미리 컴파일한 정규식을 쓰는 `FormatValidator`로 분리

### 2. 재업로드 중복 방지
- **문제**: 판매·정산 ID를 DB 시퀀스가 발급하므로, 같은 파일을 다시 올리면 새 ID로 중복 저장됨
- **선택**
  - 판매: CSV 원본 거래 ID(`TX-0001`)를 `SOURCE_TXID`에 저장하고 유니크 인덱스로 보호
  - 정산·추가 정산: 행 ID가 없으므로 (판매 ID, 정산일, 금액)을 중복 키로 사용
- **결과**: 같은 파일 재업로드 시 저장 0건

![재업로드 결과](docs/images/reupload.png)

### 3. 정산 금액 한도
- 판매 1건 기준: 기존 정산 + 기존 추가 정산 + 같은 파일에서 앞서 통과한 금액 + 이번 행 ≤ 판매 금액
- 한 판매를 여러 행으로 나눠 정산(분할 정산) 가능

### 4. 트랜잭션 경계
- 업로드 1건의 저장은 하나의 트랜잭션
- 일괄 업로드는 `@Transactional(rollbackFor = Exception.class)`로 묶어, 4개 파일 중 하나라도 예외가 나면 전부 롤백

## 트러블슈팅

### 배포 서버에서만 나던 날짜 저장 오류 (ORA-01861)
- **원인**: 로컬에선 정상이던 사업장 저장이 Linux 서버에서만 실패. JVM locale에 따라 Oracle 세션의 `NLS_DATE_FORMAT`이 달라져, 문자열→날짜 암묵적 변환이 실패
- **해결**: INSERT에 `TO_DATE(?, 'YYYY-MM-DD')`를 명시해 환경과 무관하게 변환

### CSV 첫 컬럼 값이 모두 null로 들어오던 문제
- **원인**: 헤더 첫 글자에 보이지 않는 UTF-8 BOM이 붙어 컬럼 이름이 일치하지 않음
- **해결**: 입력 스트림에서 BOM을 제거(`BOMInputStream`)한 뒤 파싱

### 정산이 없는 월·사업장이 조회에서 빠지던 문제
- **원인**: 월·사업장 목록 쿼리에 정산 존재 조건이 걸려 있었음
- **해결**: 판매 기준으로 목록을 만들고, 정산 금액은 `LEFT JOIN` + `NVL`로 0 처리

## 테스트 결과

`test_file/`의 테스트 CSV 기준 (검증 오류를 일부러 섞은 파일, 데이터·시퀀스 초기화 후)

| 업로드 | 전체 행 | 통과 | 같은 파일 재업로드 시 통과 |
|---|---|---|---|
| 사업장 | 301 | 270 | 0 |
| 판매 | 1,000 | 758 | 0 |
| 정산 | 1,000 | 400 | 0 |
| 추가 정산 | 1,000 | 225 | 0 |

## 실행 방법

> ⚠️ `docs/schema.sql`은 기존 테이블을 **삭제하고 다시 만듭니다.** 이미 데이터가 있는 DB에서 실행하면 데이터가 모두 지워집니다.

```bash
# 1. DB 준비: docs/schema.sql 을 "스크립트 전체 실행"
#    SQL Developer: F5 / DBeaver: Alt+X  (한 문장 실행 Ctrl+Enter 는 일부만 실행됨)
#    테이블·시퀀스·판매 ID 트리거·유니크 인덱스가 생성됩니다.

# 2. 접속 정보: boot/src/main/resources/application.properties.example 을
#    application.properties 로 복사한 뒤 URL·계정·비밀번호 입력 (이 파일은 커밋하지 않음)

# 3. React 빌드 → Spring static 폴더로 복사
cd react/erp && npm install && npm run build
# build/ 내용을 boot/src/main/resources/static 에 복사

# 4. jar 빌드 및 실행
cd boot && ./gradlew bootJar
java -jar build/libs/boot-0.0.1-SNAPSHOT.jar --server.port=8081
```

## 문서

- [API 명세서](docs/API_명세서.pdf)
- [작업 내역](docs/작업_내역.md)
- [DB 스키마](docs/schema.sql)

## 남은 과제

- 판매와 사업장 소속 일치 검증 (테스트 데이터 정비 후 적용)
- 4개 파일 일괄 업로드 화면 (API는 구현됨)
- 판매·정산·추가 정산 테이블 PK·FK 추가
- 확장: 사용자 권한, 추가 정산 결재, 감사 로그, 월 마감
