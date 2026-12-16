# WSL에서 React와 Spring Boot 함께 실행하기

## 빌드

Node.js/npm과 프로젝트의 Java 17이 설치된 Windows에서 실행한다.
먼저 작업 중인 변경사항을 커밋하거나 보관하고 배포 브랜치로 전환한다.
`boot`와 `react` 폴더가 함께 있는 저장소 최상위에서 시작한다.

```powershell
git fetch origin
git switch deploy/react-in-spring-boot
cd boot
node --version
npm --version
.\gradlew.bat clean bootJar -PwithFrontend
```

`-PwithFrontend`가 있으면 npm ci → npm run build → React build 내용을
build/generated/frontend/static으로 복사 → processResources → bootJar 순서로 실행한다.
생성된 프론트 파일을 src/main/resources로 복사하거나 Git에 커밋할 필요는 없다.
프론트 API는 상대 경로 /api/...를 사용하므로 같은 서버 주소로 요청한다.
package.json의 proxy는 개발 서버 설정이며 배포 JAR에서 사용하지 않는다.
기존 로컬 application.properties와 DB 환경 설정은 유지한다.
일반 bootJar에는 이 선택적 프론트 빌드를 적용하지 않는다.
설정을 바꾸어 빌드할 때는 clean을 함께 실행해 이전 리소스를 지운다.

JAR에 화면이 포함되었는지 확인:

```powershell
jar tf .\build\libs\boot-0.0.1-SNAPSHOT.jar | Select-String "BOOT-INF/classes/static/index.html"
```

## WSL에 반영

기존 WSL 서버를 Ctrl+C로 종료한 뒤 새 JAR를 복사하고 다시 실행한다.
아래 경로는 이 프로젝트의 현재 로컬 경로를 기준으로 한다.

```bash
cp "/mnt/c/Users/palad/OneDrive/Documents/작업/boot/boot/build/libs/boot-0.0.1-SNAPSHOT.jar" ~/apps/readnumber/app.jar
cd ~/apps/readnumber
java -jar app.jar --server.port=8081 --server.address=0.0.0.0
```

실행 중인 JAR 파일을 덮어쓰지 않는다.
DB 환경 변수가 필요한 경우 기존에 Oracle 조회가 성공했던 설정을 적용한다.
백그라운드 앱을 실행 중이라면 해당 프로세스를 먼저 정상 종료한다.

## 확인

1. Windows에서 http://localhost:8081/ 로 React 첫 화면 확인
2. http://localhost:8081/api/months 로 DB 조회 확인
3. 기존 portproxy/공유기 설정 유지 시 LTE/5G에서 http://공인IP:18081/ 확인
4. 처음 공개 시험에는 가상 데이터만 사용하고, 업로드는 공유 DB에 실제로 반영됨을 확인

이번 변경은 React 포함 빌드 설정이다.
이 환경에서 npm/Gradle 실제 빌드 및 사용자 WSL 실행은 아직 검증하지 않았다.

## 접속 주소 유지

- TP-Link DHCP 주소 예약에서 Windows 이더넷 MAC을 192.168.0.104에 예약한다.
  공유기나 WSL 가상 어댑터의 MAC을 사용하지 않는다.
- WSL IP는 별도로 바뀔 수 있다. 바뀌면 Windows portproxy 대상도 갱신한다.
- 공인 IP 고정은 통신사 제공 옵션을 확인한다. WAN에 임의 고정 IP를 입력하지 않는다.
- 무료 고정 이름은 공유기 동적 DNS 메뉴에서 No-IP 호스트명을 연동한다.
  DDNS는 공인 IP 변경을 추적하며 포트포워딩을 대체하지 않는다.
- No-IP 무료 호스트는 현재 정책상 30일마다 확인이 필요하다.
- 예시 공유 주소: http://선택한호스트.ddns.net:18081/
- PC/WSL/앱/Oracle이 실행 중이어야 한다. DDNS는 자동 시작이나 HTTPS를 제공하지 않는다.
