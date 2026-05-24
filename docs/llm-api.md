# ZeroWaiting LLM API 명세서

자연어 기반 예약 어시스턴트 + 페르소나 식당 추천 기능.
Google Gemini API(무료 tier) 기반.

---
프런트엔드에서 필요한 API
  
  ```POST /api/llm/chat```
  
   — 이거 하나만

---

- **모델**: `gemini-2.5-flash-lite` (chat), `gemini-embedding-001` (임베딩)
- **세션 메모리**: Redis (TTL 1시간, 최대 20턴)
- **벡터 스토어**: 인메모리 + 파일 영속화 (재시작 시 자동 로드)

---

## 인증

| 엔드포인트 | JWT 필요 여부 |
|---|---|
| `POST /api/llm/chat` (예약 의도) | ✅ **필요** — 내부에서 `StoreInfoService.getAvailableTableTime`이 사용자 인증 검사 |
| `POST /api/llm/chat` (추천 의도) | ⚪ 불필요 — 벡터 검색은 사용자 컨텍스트 없이 동작 |
| `POST /api/admin/llm/reindex` | ⚪ 불필요 (현재) — 운영 시 관리자 권한 추가 권장 |
| `GET /api/admin/llm/index/status` | ⚪ 불필요 |

JWT 전송:
```
Authorization: Bearer <token>
```

---

## 엔드포인트

### 1. `POST /api/llm/chat` — 챗봇 대화

예약과 추천을 모두 처리하는 단일 엔드포인트. LLM이 사용자 메시지를 보고 의도(예약 vs 추천)를 판단해 적절한 내부 도구를 호출.

#### Request

```http
POST /api/llm/chat
Content-Type: application/json
Authorization: Bearer <JWT>   # 예약 의도 시 필수
```

```json
{
  "sessionId": "string | null",
  "message": "string"
}
```

| 필드 | 타입 | 필수 | 설명 |
|---|---|---|---|
| `sessionId` | string | optional | 대화 세션 ID. 첫 호출 시 생략하면 서버가 UUID 생성해서 응답에 포함. 이후 같은 대화 이어가려면 받은 ID를 그대로 다시 전달. |
| `message` | string | required | 사용자 메시지 (자연어, 한국어) |

#### Response

```json
{
  "sessionId": "uuid",
  "reply": "string"
}
```

| 필드 | 타입 | 설명 |
|---|---|---|
| `sessionId` | string | 이번 대화의 세션 ID. 후속 요청에 이 값을 그대로 보내면 멀티턴 유지 |
| `reply` | string | LLM 응답 텍스트 |

#### 의도별 예시

##### A. 예약 의도

요청:
```json
{ "message": "IT대학에 5월 25일 저녁 7시 4명 예약 가능한지 확인해줘" }
```

응답 (가능한 시간이 있을 때):
```json
{
  "sessionId": "6f35f563-007f-44d8-aeed-a100d32d39c4",
  "reply": "IT대학 5월 25일 19시 4명 예약 가능합니다. 진행할까요?"
}
```

응답 (요청 시간 불가):
```json
{
  "reply": "5월 25일 19시는 어렵습니다. 18:30 또는 20:00은 어떠세요?"
}
```

응답 (가게 검색 모호):
```json
{
  "reply": "'대학'과 일치하는 가게가 여러 개 있습니다: IT대학(대구 북구), ○○대학(...). 어느 가게인가요?"
}
```

응답 (정보 누락):
```json
{
  "reply": "몇 분이 가실 예정인가요?"
}
```

확정 요청:
```json
{
  "sessionId": "<위에서 받은 sessionId>",
  "message": "그걸로 예약해줘"
}
```
응답:
```json
{
  "reply": "예약 정보가 준비되었습니다. 메뉴 선택 및 제로페이 결제는 앱 화면에서 완료해 주세요."
}
```

⚠️ **중요**: 챗봇에서 실제 예약 확정은 불가. 메뉴 선택 + 결제가 필요해서 앱 UI로 안내만 함.

##### B. 추천 의도

요청:
```json
{ "message": "혼자 조용히 식사하기 좋은 곳 추천해줘" }
```

응답 (인덱스 OK):
```json
{
  "sessionId": "...",
  "reply": "1. IT대학 — 한식, 차분한 분위기로 혼밥하기 좋습니다.\n2. ..."
}
```

응답 (인덱스 비어있음):
```json
{
  "reply": "추천 인덱스가 비어있습니다. 관리자가 /api/admin/llm/reindex로 인덱싱을 실행해야 합니다."
}
```

##### C. 멀티턴

같은 `sessionId`로 반복 호출하면 이전 대화 이력 유지 (Redis, TTL 1시간):

```json
// 1턴
{ "message": "IT대학 예약하고 싶어" }
// → reply: "언제 가실 예정인가요?"

// 2턴 (같은 sessionId)
{ "sessionId": "...", "message": "내일 저녁 7시" }
// → reply: "몇 분이 가시나요?"

// 3턴
{ "sessionId": "...", "message": "4명" }
// → 내부 도구 호출 → 가용 시간 확인 응답
```

#### 에러

| 상황 | HTTP | 응답 |
|---|---|---|
| 도구 호출 루프 한계 초과 (드뭄) | 200 | `reply: "[에러] 도구 호출 루프 한계 초과"` |
| Gemini API 503 (Google 과부하) | 500 | Spring 기본 에러 응답. 재시도 권장 |
| Gemini API 429 (rate limit) | 500 | Spring 기본 에러 응답 |

---

### 2. `POST /api/admin/llm/reindex` — 가게 인덱싱

전체 가게 데이터를 임베딩해서 벡터 스토어에 재적재. 가게 정보가 변경됐을 때 수동으로 호출.

#### Request

```http
POST /api/admin/llm/reindex
```
Body 없음.

#### Response

```json
{
  "total": 10,
  "success": 10,
  "failed": 0,
  "elapsedMs": 4523
}
```

| 필드 | 설명 |
|---|---|
| `total` | 전체 가게 수 |
| `success` | 임베딩 성공 수 |
| `failed` | 실패 수 (실패 시 서버 로그에 스택 트레이스 기록) |
| `elapsedMs` | 소요 시간 (밀리초) |

#### 동작

각 가게마다 다음 텍스트 생성 → 임베딩 → 저장:
```
가게명: ...
카테고리: ...
소개: ...
설명: ...
편의시설: ...
주소: ...
```

완료 시 `data/vectorstore/store-embeddings.json`에 자동 저장. 다음 앱 재시작 시 자동 로드.

---

### 3. `GET /api/admin/llm/index/status` — 인덱스 상태

#### Response

```json
{ "indexedCount": 10 }
```

| 필드 | 설명 |
|---|---|
| `indexedCount` | 현재 벡터 스토어에 저장된 가게 수 |

---

## 내부 도구 (참고)

`/api/llm/chat`이 내부적으로 호출하는 LLM 도구들. 클라이언트가 직접 호출하지 않음.

| 도구 | 용도 | 의도 |
|---|---|---|
| `findAvailableSlots(restaurantName, date, time, partySize)` | 가게 검색 + 가용 시간 조회 | 예약 |
| `createReservation(restaurantName, date, time, partySize)` | 예약 정보 임시 기록 + 앱 안내 | 예약 |
| `recommendStoresByVibe(query)` | 의미 기반 가게 추천 (벡터 검색) | 추천 |

---

## 운영 노트

### 데이터 변경 시
- 가게 정보(`name`, `intro`, `mainCategory`, `amenities` 등) 변경 후에는 `POST /api/admin/llm/reindex` 호출해야 추천 결과에 반영됨
- 자동 재인덱싱 미구현 (다음 단계 작업)

### 인덱스 영속화
- 위치: `data/vectorstore/store-embeddings.json` (gitignore됨)
- 앱 재시작 시 자동 로드
- 가게 100개 기준 ~3MB

### 무료 tier 제한
- Chat: gemini-2.5-flash-lite RPM 한도 (약 15)
- Embedding: gemini-embedding-001 RPM/RPD 한도
- 503/429 발생 시 자동 재시도 없음 (수동 재호출 필요)

### 인증 차이
- `/api/llm/chat`: SecurityConfig는 `permitAll`이지만, 예약 도구가 내부에서 `checkUser()` 호출 → JWT 없으면 예약 흐름 실패
- 추천 도구는 인증 무관

---

## 사용 흐름 예시 (프런트엔드 가이드)

### 신규 대화 시작
```js
const res = await fetch('/api/llm/chat', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${jwt}` },
  body: JSON.stringify({ message: userInput })
});
const { sessionId, reply } = await res.json();
// sessionId를 로컬에 저장
```

### 같은 대화 이어가기
```js
const res = await fetch('/api/llm/chat', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${jwt}` },
  body: JSON.stringify({ sessionId: savedSessionId, message: userInput })
});
```

### 새 대화 시작
`sessionId` 생략하거나 새 값 보내면 새 세션. 1시간 동안 활동 없으면 Redis에서 자동 만료.