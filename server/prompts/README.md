# Prompts

Be My Lens serves Arabic-speaking users primarily. The backend defaults to Arabic but
can be configured to use English via environment variables.

| Directory | Status |
| --- | --- |
| `ar/` | **In use by default.** Loaded when `ENABLE_ENGLISH=false` (default) or `PROMPT_LOCALE=ar`. |
| `en/` | **Optional.** Loaded when `ENABLE_ENGLISH=true` and `PROMPT_LOCALE=en`. |

Each directory holds the same four files, one per backend task: `describe_image.txt`,
`read_contents.txt`, `ask_question.txt` and `translate_text.txt`.

## Configuration

Two environment variables control the language:

- `ENABLE_ENGLISH` (default: `false`) — When `false`, Arabic is always used regardless of `PROMPT_LOCALE`. When `true`, `PROMPT_LOCALE` is respected.
- `PROMPT_LOCALE` (default: `ar`) — Selects the language when `ENABLE_ENGLISH=true`. Supported values: `ar`, `en`. Invalid values fall back to `ar`.

## Language-dependent behavior

1. **Prompts** — Loaded from `prompts/{locale}/` based on the effective locale.
2. **Fixed questions** — `DESCRIBE_IMAGE_QUESTION` and `READ_CONTENTS_QUESTION` are locale-specific.
3. **Error messages** — 502 error details (`MODEL_TIMEOUT_DETAIL`, etc.) are locale-specific.
4. **Translation target** — `translate_text.txt` translates *into* the target language (Arabic for `ar`, English for `en`).
5. **Android app** — UI strings exist in `app/src/main/res/values/strings.xml` (Arabic) and `app/src/main/res/values-en/strings.xml` (English). TTS voice filtering supports multiple languages.
6. **Jieshuo plugins** — Labels and spoken messages in `dist/jieshuo-lua/` need localization per supported language.
7. **Tests** — `server/tests/test_service_configuration.py` verifies locale behavior.
