# Setup — dev & deploy

## Project Supabase

| | |
|---|---|
| Name | **scan_food** |
| Ref | `yivmawwsrwemscgrkgcw` |
| Function URL | `https://yivmawwsrwemscgrkgcw.supabase.co/functions/v1/rapid-function` |

## Android `local.properties`

Copy từ [`local.properties.example`](../local.properties.example):

```properties
SUPABASE_FUNCTION_URL=https://yivmawwsrwemscgrkgcw.supabase.co/functions/v1/rapid-function
SUPABASE_ANON_KEY=<anon_key_scan_food>
```

`BuildConfig` đã wire trong [`app/build.gradle.kts`](../app/build.gradle.kts).

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
```

## Edge secrets (Dashboard hoặc CLI)

| Secret | Bắt buộc |
|--------|----------|
| `GEMINI_API_KEY` | Có |
| `SUPABASE_SERVICE_ROLE_KEY` | Có (RPC quota) |
| `FOOD_SCAN_DAILY_PER_DEVICE` | Optional, default `5` |

`SUPABASE_URL` và `SUPABASE_SERVICE_ROLE_KEY` thường được inject tự động khi deploy function.

## Deploy (CLI)

```bash
cd /Users/ducthanh/scan_food
supabase link --project-ref yivmawwsrwemscgrkgcw
supabase db push
supabase secrets set SUPABASE_SERVICE_ROLE_KEY="<service_role_from_dashboard>"
supabase secrets set FOOD_SCAN_DAILY_PER_DEVICE=5
supabase functions deploy rapid-function
```

## Kiểm tra peek

```bash
curl -s -X POST "https://yivmawwsrwemscgrkgcw.supabase.co/functions/v1/rapid-function" \
  -H "Authorization: Bearer $SUPABASE_ANON_KEY" \
  -H "apikey: $SUPABASE_ANON_KEY" \
  -H "Content-Type: application/json" \
  -d '{
    "promptVersion": "food_quota_peek_v1",
    "clientId": "0123456789abcdef0123456789abcdef",
    "deviceFingerprint": "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
    "timezone": "Asia/Ho_Chi_Minh"
  }'
```

## Dùng core trong app (chưa UI)

```kotlin
val module = (applicationContext as ScanFoodApplication).aiFoodModule
module.syncFoodScanQuotaUseCase()
module.analyzeFoodImageUseCase(bitmap)
```
