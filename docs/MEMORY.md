# MEMORY — 1 trang (≈ @ file thay AGENTS+DECISIONS+rule dài)

> Rule luôn bật: `.cursor/rules/00-memory.mdc` (~25 dòng). File này khi cần chi tiết thêm.

## Sản phẩm

| | |
|---|---|
| Làm | Camera/gallery → AI dinh dưỡng |
| Không (v1) | Nước, Room intake, Unlock, AdMob, rehydration UI |
| Port từ | Drink Water → đổi package, bỏ water deps |

## Kiến trúc (MVVM + UDF)

```
Intent ↑  ViewModel.onIntent()  StateFlow<UiState> ↓  Composable
Effect? ← Channel/Flow (Snackbar one-shot)
```

`docs/ARCHITECTURE.md` · packages: `presentation/{state,intent,effect}`, `domain`, `data`

```
feature/foodscanner/{presentation,domain,data}
feature/ai/  core/{presentation,di,device,locale}
```

## Phases

`Picker` → `Camera` → `Preview` (quota local) → `Analyzing` → `Result`

## Domain (tóm tắt)

- `FoodAnalysis`: name, kcal, P/C/F, summary, increase/reduce tips
- `FoodScanError`: NoInternet, MissingApiKey, ServerNotReady, Unauthorized, RateLimited, DailyScanQuotaExceeded, ApiFailure, InvalidResponse

## API (tóm tắt)

Scan body: `language, imageBase64, mimeType, promptVersion=food_nutrition_v1, clientId, deviceFingerprint, timezone`  
Lỗi map: `daily_scan_quota_exceeded`→Daily…, `rate_limit_exceeded`→RateLimited, `invalid_ai_response`→InvalidResponse

## Trạng thái implement

`[x]` Supabase migration + Edge `rapid-function` · `[x]` Android core (domain/data/DI) · `[x]` Unit tests · `[ ]` UI presentation

Chi tiết checkbox: `docs/FILE_MAP.md` · slice vibe: `docs/VIBE.md`

## Lệnh

`./gradlew :app:assembleDebug` · `./gradlew :app:testDebugUnitTest`

## Sau slice

Cập nhật `FILE_MAP` · test · không commit trừ khi user yêu cầu
