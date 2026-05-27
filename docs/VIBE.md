# Vibe code — cách làm việc với AI

Tài liệu này trả lời: *"Khi code nhanh bằng agent, cần attach gì và chia task thế nào?"*

## Context tối thiểu (ít token)

**Đã auto:** `.cursor/rules/00-memory.mdc` (~25 dòng)

**Chỉ @ khi cần:**

| @ file | Khi |
|--------|-----|
| `docs/MEMORY.md` | Port / slice mới |
| `docs/FILE_MAP.md` | Biết file nào tạo tiếp |
| `docs/API.md` | Sửa Edge/HTTP |
| `docs/SETUP.md` | BuildConfig / Gradle lỗi |

**Không @ mặc định:** `food-scanner-app.mdc` (dài) · `DECISIONS.md` (đã gộp MEMORY)

## Prompt mẫu (copy)

### Port cả feature từ Drink Water

```
Port feature/foodscanner + feature/ai + core/device + core/locale + core/di
từ [đường dẫn repo Drink Water] sang com.weappsinc.scanfood.
Theo docs/DECISIONS.md: bỏ Unlock, ads, rehydration.
Cập nhật FILE_MAP checkbox sau khi xong.
```

### Một slice nhỏ

```
Implement slice N trong docs/FILE_MAP.md:
- Domain models + FoodScanError
- Chỉ file liệt kê, không ads/unlock
- Thêm unit test parser
- Chạy ./gradlew :app:testDebugUnitTest
```

### Chỉ UI một phase

```
Thêm màn Preview + Analyzing cho FoodAnalysisViewModel.
Tuân thủ UI → ViewModel → UseCase. Strings food_scanner_*.
Dùng FoodScannerTokens (tạo nếu chưa có).
```

### Supabase

```
Copy supabase/functions/rapid-function và migrations food_scan
từ [repo cũ]. Bỏ rehydration khỏi prompt food_nutrition_v1.
```

## 7 slice đề xuất (mỗi PR / mỗi buổi vibe)

| # | Slice | Done khi |
|---|--------|----------|
| 1 | Domain + parser + tests | Parser test pass |
| 2 | AIService + BuildConfig + remote | Peek/scan call được (mock OK) |
| 3 | Repository + AnalyzeUseCase + test | Use case test pass |
| 4 | Quota local + SyncUseCase | Peek sync vào store |
| 5 | ViewModel phases (no Unlock) | Unit test phase/back |
| 6 | Compose Route/Host + Preview/Result | Chạy emulator tới result giả |
| 7 | CameraX + gallery + scale bitmap | Chụp/chọn ảnh → analyze E2E |

## Checklist trước khi merge tay

- [ ] Không `Context` trong ViewModel
- [ ] Không HTTP trong `@Composable`
- [ ] Bitmap recycled (`onCleared`, back)
- [ ] `strings.xml` không hardcode tiếng Việt trong Kotlin UI
- [ ] FILE_MAP checkbox cập nhật
- [ ] Unit test slice chạy pass

## Những gì **không** cần attach mỗi lần

- Toàn bộ repo Drink Water (chỉ path hoặc file cụ thể)
- `local.properties` thật (chỉ mô tả key thiếu)
- Lịch sử chat cũ — dùng DECISIONS + FILE_MAP thay thế

## Khi agent lệch hướng

Nhắc ngắn:

> Đọc AGENTS.md + DECISIONS.md. Bỏ Unlock/ads. Layer ViewModel → UseCase only.

## Cập nhật doc

Sau khi đổi sản phẩm (ví dụ bật lại ads): sửa `DECISIONS.md` trước, rồi code.
