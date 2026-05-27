# File map

Package: `com.weappsinc.scanfood`

## Supabase `[x]`

- `supabase/migrations/20260527100000_food_scan_device_quota.sql`
- `supabase/functions/rapid-function/index.ts`
- `supabase/config.toml` → project `yivmawwsrwemscgrkgcw`

## Android core `[x]`

```
core/device/       AiClientIdProvider, DeviceFingerprintProvider
core/locale/       AppLanguageProvider
core/di/           AiFoodModule
feature/ai/data/remote/  AIService
feature/foodscanner/
  domain/model|repository|usecase/
  data/  RepositoryImpl, Remote, Parser, QuotaStore, util
ScanFoodApplication.kt
```

## Presentation `[ ]` — UI sau

```
presentation/state|intent|effect|mapper|camera|picker|preview|result/
```

## Tests `[x]`

- `FoodAnalysisJsonParserTest`
- `AnalyzeFoodImageUseCaseTest`
- `SyncFoodScanQuotaUseCaseTest`
