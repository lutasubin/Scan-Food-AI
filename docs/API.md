# Supabase Edge API — `rapid-function`

Base URL (app): `BuildConfig.SUPABASE_FUNCTION_URL`  
Project **scan_food**: `https://yivmawwsrwemscgrkgcw.supabase.co/functions/v1/rapid-function`

**Quota:** `daily_limit` = **5** (env `FOOD_SCAN_DAILY_PER_DEVICE` trên Edge).

## Headers (mọi request)

```
Authorization: Bearer <SUPABASE_ANON_KEY>
apikey: <SUPABASE_ANON_KEY>
Content-Type: application/json
```

Client **không** gửi `GEMINI_API_KEY`. Edge đọc secret server-side.

---

## 1. Scan món — `food_nutrition_v1`

**Khi:** User bấm "Start AI" sau preview, quota OK.

**Body:**

```json
{
  "language": "vi",
  "imageBase64": "<jpeg base64, no data: prefix>",
  "mimeType": "image/jpeg",
  "promptVersion": "food_nutrition_v1",
  "clientId": "<uuid, 32-64 hex chars>",
  "deviceFingerprint": "<sha256 hex, 64 chars>",
  "timezone": "Asia/Ho_Chi_Minh"
}
```

| Field | Bắt buộc | Ghi chú |
|-------|----------|---------|
| `language` | ✓ | `vi`, `en`, … — chuỗi output theo ngôn ngữ |
| `imageBase64` | ✓ | JPEG ~quality 80, ≤ ~2M chars base64 |
| `mimeType` | ✓ | `image/jpeg` |
| `promptVersion` | ✓ | Cố định `food_nutrition_v1` |
| `clientId` | ✓ | Lưu local, stable per install |
| `deviceFingerprint` | ✓ | SHA-256 device-derived |
| `timezone` | ✓ | IANA, ví dụ `Asia/Ho_Chi_Minh` |

**Model (Edge):** `gemini-2.5-flash-lite`, `responseMimeType: application/json`.

**JSON trong `candidates[0].content.parts[0].text`:**

| Key | Type | Map Kotlin |
|-----|------|------------|
| `food_name` | string | `foodName` |
| `calories` | number | `calories` |
| `protein` | number | `protein` |
| `carbs` | number | `carbs` |
| `fat` | number | `fat` |
| `summary` | string | `summary` |
| `increase_tips` | string[] | `increaseTips` |
| `reduce_tips` | string[] | `reduceTips` |

**Repo v1 (DECISIONS):** không parse / không hiển thị `rehydration_ml`, `rehydration_note` — Edge có thể vẫn trả, client bỏ qua.

**Quota:** Edge gọi `consume_food_scan_device_quota` **chỉ sau** JSON hợp lệ.

**Parser app:** `FoodAnalysisJsonParser` — chấp nhận markdown fence, alias key (`foodName` vs `food_name`).

---

## 2. Peek quota — `food_quota_peek_v1`

**Khi:** App cold start / resume — `SyncFoodScanQuotaUseCase`.

**Body:**

```json
{
  "promptVersion": "food_quota_peek_v1",
  "clientId": "...",
  "deviceFingerprint": "...",
  "timezone": "Asia/Ho_Chi_Minh"
}
```

**Không** gọi Gemini. Response `{ ok: true, scans_today, remaining, daily_limit, scan_date }`.

---

## 3. Reward unlock — `food_reward_unlock_v1`

**v1:** không dùng (đã bỏ ads). Giữ doc để port sau.

```json
{
  "promptVersion": "food_reward_unlock_v1",
  "clientId": "...",
  "deviceFingerprint": "...",
  "timezone": "Asia/Ho_Chi_Minh"
}
```

RPC: `mark_food_scan_reward_unlock`.

---

## Lỗi HTTP / JSON body

Map sang `FoodScanError` (UI qua `FoodScannerErrorMapper`):

| `error` (string) | `FoodScanError` |
|------------------|-----------------|
| `daily_scan_quota_exceeded` | `DailyScanQuotaExceeded` |
| `rate_limit_exceeded` | `RateLimited` |
| `missing_client_id` | `ServerNotReady` |
| `missing_device_fingerprint` | `MissingApiKey` |
| `invalid_ai_response` | `InvalidResponse` |
| (không mạng) | `NoInternet` |
| 401 / unauthorized | `Unauthorized` |
| khác | `ApiFailure` |

---

## Ví dụ response Gemini (rút gọn)

```json
{
  "food_name": "Phở bò",
  "calories": 450,
  "protein": 28,
  "carbs": 55,
  "fat": 12,
  "summary": "Bữa giàu carb và protein...",
  "increase_tips": ["Thêm rau xanh"],
  "reduce_tips": ["Hạn chế nước dùng mặn"]
}
```

---

## App wiring

| Thành phần | Trách nhiệm |
|------------|-------------|
| `AIService` | POST JSON, đọc status + body |
| `FoodScanRemoteDataSource` | Build body, map errors |
| `AIRepository` / `FoodScanRepositoryImpl` | Orchestrate + parser |
| `AnalyzeFoodImageUseCase` | Scale bitmap → repo |
