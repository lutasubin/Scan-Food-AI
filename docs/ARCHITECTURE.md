# Kiến trúc — MVVM + UDF (Compose)

## Tầng

```
presentation (UI + ViewModel)
    ↓ intents / reads state
domain (UseCase, model, Repository interface)
    ↓
data (Repository impl, Remote, Local, Parser)
```

**Không import Android framework vào `domain/`.**

## MVVM hiện đại (một màn hình flow)

| Khái niệm | Vai trò | Ở đâu |
|-----------|---------|--------|
| **UiState** | Snapshot UI (immutable `data class`) | `presentation/state/` |
| **Intent** | User/system action vào VM | `presentation/intent/` |
| **Effect** | Sự kiện một lần (Snackbar) | `presentation/effect/` + `Flow` |
| **ViewModel** | `onIntent()`, reduce state, gọi UseCase | `presentation/` |
| **Route/Host** | `collectAsStateWithLifecycle`, emit Intent | Composable only |

```
Composable --Intent--> ViewModel --UseCase--> Repository
Composable <--StateFlow-- ViewModel
Composable <--Flow Effect-- ViewModel (optional)
```

## Quy tắc state

1. **Một** `StateFlow<FoodAnalysisUiState>` public (`uiState`).
2. Cập nhật bằng `_state.update { it.copy(...) }` — không mutate field trực tiếp.
3. **Không** nhiều `StateFlow` rời (loading/error riêng) — gộp vào `UiState`.
4. Phase điều hướng nội bộ: `FoodScannerPhase` trong `UiState`, back = `onIntent(Back)`.
5. Bitmap/preview: `previewImageUri` hoặc handle ngoài state (không đưa `Bitmap` vào `UiState` nếu tránh leak — dùng URI/path).

## Quy tắc ViewModel

- `viewModelScope` + coroutines; UseCase trả `FoodScanResult` → map sang `UiState` / `Effect`.
- Không `Context`, không `NavController`, không `remember`.
- Side effect navigation: **Host** đọc `phase` từ state (declarative), không VM gọi navigate.

## Quy tắc Composable

- Chỉ đọc `uiState`, gọi `onIntent(...)`.
- Không gọi repository/use case.
- Preview: `@Preview` + fake `UiState`.

## Package

```
core/presentation/     # collectUiState, base patterns
core/di/               # AppContainer
feature/foodscanner/
  domain/model|repository|usecase
  data/...
  presentation/state|intent|effect|FoodAnalysisViewModel|Route|Host|...
```

## Test

- VM: `runTest` + `backgroundScope`, collect `uiState` với Turbine hoặc `stateIn` + assert sau `onIntent`.
- Domain/Parser: unit thuần JVM, không Robolectric nếu không cần.

Chi tiết file: `docs/FILE_MAP.md`.
