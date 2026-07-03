# 📸 SnapLedger (AI 영수증 인식 스마트 가계부)

> **백엔드 서버 없이 안드로이드 로컬 기술과 AI를 활용해 영수증을 자동 분류해 주는 스마트 소비 비서**

## 📖 프로젝트 개요
손으로 일일이 입력하기 귀찮은 가계부 작성을 자동화하는 안드로이드 네이티브 앱입니다. 
스마트폰 카메라로 영수증을 촬영하면 기기 내부의 **온디바이스 OCR(Google ML Kit)**을 통해 텍스트를 추출하고, **Gemini AI API**가 품목과 금액을 분석해 식비, 교통비, 생활용품 등의 카테고리로 자동 분류하여 로컬 데이터베이스(Room)에 저장합니다. 
모든 데이터는 서버로 전송되지 않고 기기 내부에 안전하게 보관됩니다.

## 🎯 기획 의도 및 핵심 특징
* **Serverless & Privacy First:** 별도의 회원가입이나 백엔드 서버 없이 오프라인(로컬 DB) 기반으로 동작하여 개인 금융 데이터 유출 방지.
* **CameraX & On-device OCR:** 빠른 카메라 구동과 무료/무제한 텍스트 인식을 위해 Google ML Kit Vision 활용.
* **AI 자동화 (Gemini API):** 단순 텍스트를 넘어 "스타벅스 아이스 아메리카노 4500원" 이라는 텍스트를 분석해 `카페/간식` 카테고리와 `4500`이라는 숫자 데이터로 정규화(Parsing)하는 프롬프트 엔지니어링 적용.
* **Data Visualization:** 복잡한 SQL 집계 쿼리를 활용한 일/주/월별 소비 통계 대시보드 제공.

## 🛠️ 기술 스택 (Tech Stack)

### Architecture & Design
* **Language:** Kotlin 100%
* **UI Toolkit:** Jetpack Compose, Material Design 3
* **Architecture:** MVVM (Model-View-ViewModel) + Repository Pattern
* **DI (Dependency Injection):** Dagger Hilt

### Device Components & Local Storage
* **Camera / Image:** CameraX (사진 촬영), Coil (이미지 비동기 로딩)
* **Vision / OCR:** Google ML Kit Text Recognition v2 (온디바이스 텍스트 추출)
* **Local DB:** Room Database (복잡한 통계 쿼리 및 데이터 관리)
* **Storage:** 내부 저장소(Internal Storage)를 활용한 영수증 이미지 파일(URI) 관리

### Network & AI
* **Async:** Kotlin Coroutines & Flow (비동기 데이터 스트림)
* **AI:** Google Gemini SDK for Android (OCR로 추출한 텍스트의 카테고리화 및 요약)
* **Network:** Retrofit2, OkHttp3 (Gemini API 통신 전용)

## 📌 핵심 기능 명세 (Feature List)

- [ ] **영수증 스캔 및 텍스트 추출:** 
  - CameraX를 활용한 영수증 촬영 화면 구현
  - 찍힌 이미지에서 ML Kit를 통해 텍스트(String) 추출
- [ ] **AI 분석 및 카테고리 자동 분류:**
  - 추출된 텍스트를 Gemini에 전달하여 [가게명, 총액, 카테고리, 결제일자]를 JSON 형태로 응답받도록 프롬프트 작성
- [ ] **가계부 내역 관리 (CRUD):**
  - AI가 분류한 결과를 확인/수정 후 Room DB에 저장
  - 수기 입력 및 내역 수정/삭제 기능
- [ ] **통계 대시보드 (SQL 활용):**
  - Room DB의 `GROUP BY`, `SUM()`, `strftime()` 등의 SQL 함수를 활용하여 월별 총 지출, 카테고리별 지출 비율 통계 추출
  - Compose용 Chart 라이브러리(또는 Canvas)를 활용한 시각화
- [ ] **보안 및 설정:**
  - Gemini API Key를 입력받아 `EncryptedSharedPreferences`로 안전하게 로컬 암호화 저장

## 🗄️ 데이터베이스 스키마 설계 (Room DB)

**1. `ExpenseEntity` (지출 내역 테이블)**
| Field | Type | Description |
| :--- | :--- | :--- |
| `id` | Int (PK) | 자동 생성 ID |
| `date` | Long | 결제 일시 (Timestamp) |
| `merchantName` | String | 가게명 / 결제처 (예: 스타벅스) |
| `amount` | Int | 총 결제 금액 |
| `category` | String | 카테고리 (식비, 교통비, 쇼핑 등) |
| `receiptImageUri`| String?| 촬영한 영수증 이미지의 로컬 디바이스 경로 (URI) |
| `memo` | String? | 사용자 추가 메모 |

*💡 Tip: 통계를 낼 때 월별/일별 조회를 빠르게 하기 위해 `date` 컬럼에 인덱스(Index)를 걸어두는 것을 추천합니다.*

## 🚀 향후 로드맵 (Milestones)
- **Phase 1:** CameraX 연동 및 ML Kit 텍스트 추출 (핵심 기능 PoC)
- **Phase 2:** Gemini API 연동 및 프롬프트 튜닝 (텍스트 -> JSON 파싱)
- **Phase 3:** Room DB 설계 및 지출 내역 CRUD UI (Compose) 구현
- **Phase 4:** 복잡한 SQL을 활용한 월별 통계 대시보드 / 차트 구현
- **Phase 5:** 로컬 이미지 저장소 관리 및 앱 마감/최적화

---
*개발 기간: 202X.XX.XX ~ 진행 중*
