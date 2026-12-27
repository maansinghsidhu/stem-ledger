# 개인정보 처리방침 — StemLedger

**시행일:** 2026년 12월 27일  
**개발사:** Northfield Software LTD (Maani Singh)  
**주소:** 89 Queens Head Road, Birmingham, UK  
**문의 이메일:** maanindersinghsidhu@gmail.com  
**패키지 ID:** `com.northfield.stemledger`

## 1. 로컬 퍼스트 데이터 저장소
StemLedger는 Android Room 및 DataStore를 사용하여 웨딩 이벤트, 플로리스트 레시피, 스템 품종, 쿨러 체크리스트를 기기에 로컬로 저장합니다. 핵심 오프라인 사용 시 계정이나 로그인이 필요하지 않으며 개인 데이터를 수집하지 않습니다.

## 2. 선택적 Google 로그인 및 클라우드 백업
스튜디오 도구에서 선택적으로 Google 로그인을 선택하는 경우, StemLedger는 Google Credential Manager 및 Firebase Authentication(테넌트 격리)을 사용하여 사용자의 스튜디오 레코드를 개인용 Cloud Firestore 경로(`/users/{uid}/...`)에 동기화합니다. 어떠한 데이터도 제3자 광고주나 데이터 브로커와 공유되지 않습니다.

## 3. 선택적 AI 문서 및 사진 파싱
Pro 구독자가 안드로이드 사진 선택기를 통해 인보이스 PDF 또는 영감 사진을 선택하면, 선택된 파일은 스템 이름, 번들 크기, 가격을 추출하기 위한 사용자의 명시적인 요청에 따라 Firebase AI Logic(`gemini-2.5-flash`)을 통해서만 전송됩니다. StemLedger는 광범위한 스토리지 또는 미디어 라이브러리 권한을 요구하지 않습니다.

## 4. 구독 및 결제
인앱 구독 및 평생 업그레이드는 Google Play Billing을 통해 안전하게 처리됩니다. Northfield Software LTD는 사용자의 결제 카드 세부 정보를 수신하거나 저장하지 않습니다.

## 5. 데이터 삭제 및 지원
언제든지 로그아웃하거나, 로컬 앱 저장소를 지우거나, `maanindersinghsidhu@gmail.com`으로 이메일을 보내 동기화된 클라우드 레코드의 삭제를 요청할 수 있습니다.
