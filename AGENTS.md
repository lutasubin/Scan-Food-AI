# Agent — tiết kiệm token

## Luôn có sẵn (không cần đọc lại)

`.cursor/rules/00-memory.mdc` — ~25 dòng, `alwaysApply: true`

## Chỉ đọc khi task cần

| Task | File |
|------|------|
| Implement / port | `docs/ARCHITECTURE.md` + `docs/MEMORY.md` + `docs/FILE_MAP.md` |
| HTTP / Edge / lỗi API | `docs/API.md` hoặc rule `food-scan-api.mdc` |
| UI / ViewModel / test Kotlin | rule `food-scan-kotlin.mdc` |
| Build / secrets | `docs/SETUP.md` |
| Chia buổi vibe | `docs/VIBE.md` |
| Spec đầy đủ (hiếm) | `.cursor/rules/food-scanner-app.mdc` |

## Không đọc mặc định

`README.md` (cho người) · `docs/DECISIONS.md` (đã gộp vào MEMORY) · chat history

## Cursor user memories

Copy từ `.cursor/memories/project.md` → Settings → Memories (tùy chọn).

## Sau slice

`FILE_MAP` checkbox · `./gradlew :app:testDebugUnitTest` · commit chỉ khi user yêu cầu
