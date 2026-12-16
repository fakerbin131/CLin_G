# Changelog

## 1.0.0

First public release.

- Client-side overlay that shows a pop-up whenever one of your attributes changes: the number rolls from the old value to the new one, green for gain and red for loss, then fades out.
- Hand-drawn ↑ / ↓ arrow icon before the attribute name, tinted to match gain / loss colors (each icon has its own size and X/Y offset).
- Detects every attribute the player owns, including attributes that are no longer synced to the client in 26.1.2 (such as attack damage).
- Full configuration via `config/attrdiff-client.toml` or the in-game config screen:
  - anchor position + X/Y offset, max lines (11 = unlimited), vertical / horizontal layout, opacity
  - before→after comparison display, fade time, queue mode (up to 32 queued)
  - hidden attribute list, gain / loss colors, rolling number animation toggle
  - icon on/off, icon colors, icon size and X/Y offset per icon
- English and Simplified Chinese translations.
- Developed with AI assistance (DeepSeek model). 使用 DeepSeek 模型辅助制作。
