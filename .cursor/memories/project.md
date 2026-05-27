# Cursor Memories — copy vào Settings → Memories (tuỳ chọn)

Mỗi dòng = 1 memory ngắn trong Cursor (giảm nhắc lại trong chat).

```
scan_food repo: Android food scan only, package com.weappsinc.scanfood.
scan_food v1: no Unlock phase, no AdMob, no rehydration fields in model/UI.
scan_food arch: UI→ViewModel→UseCase→Repository→Remote; VM has no Context.
scan_food phases: Picker→Camera→Preview→Analyzing→Result; back via onBackStep().
scan_food API: Supabase Edge rapid-function, prompt food_nutrition_v1, anon auth only.
scan_food quota: 3 scans per device per day; use AnalyzeFoodImage + SyncFoodScanQuota.
scan_food docs: details in docs/MEMORY.md and docs/FILE_MAP.md, not in chat.
```

Cập nhật memories trên khi đổi `docs/DECISIONS.md`.
