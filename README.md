<p align="center">
  <img src="docs/cover.svg" alt="Attribute Diff icon" width="160">
</p>

<h1 align="center">Attribute Diff</h1>

<p align="center">Floating, rolling-number pop-ups whenever your attributes change.</p>

> **AI notice / AI 声明：** This mod was made with AI assistance, using the **DeepSeek** model as a helper. 本模组使用 AI 辅助制作，并使用了 **DeepSeek** 模型辅助。

---

## English

### What is this?

**Attribute Diff** is a tiny, client-side NeoForge mod. Whenever one of your attributes changes (max health, armor, attack damage, movement speed, …), a pop-up floats in a corner of the screen:

- the number **rolls** from the old value to the new value (0.5 s ease-out),
- an arrow icon (↑ / ↓) appears before the attribute name,
- gains are green, losses are red, and the line fades out when it expires.

It is **purely visual**: it registers no blocks, items or attributes and changes no game logic. Install it on the client only — it works on vanilla servers and servers without the mod.

### Requirements

| | |
|---|---|
| Minecraft | 26.1.2 |
| NeoForge | 26.1.2.94 or newer |
| Java | 25 |
| Side | Client only |

### Installation

1. Install NeoForge for Minecraft 26.1.2.
2. Drop `attrdiff-1.0.0.jar` into your `mods` folder.
3. Launch the game. Done.

### Configuration

The mod generates `config/attrdiff-client.toml` on first launch. You can edit it by hand, or open **Mods → Attribute Diff → Config** in game for a full settings screen (all options with sliders, toggles and tooltips; English and Simplified Chinese).

| Key | Default | Description |
|---|---|---|
| `position` | `BOTTOM_CENTER` | Anchor point: `TOP_LEFT` / `TOP_CENTER` / `TOP_RIGHT` / `CENTER` / `BOTTOM_LEFT` / `BOTTOM_CENTER` / `BOTTOM_RIGHT` |
| `offsetX` / `offsetY` | `0` / `0` | Fine-tune position from the anchor (GUI pixels, -400..400) |
| `maxLines` | `6` | Lines shown at once (1..11); **11 = unlimited** |
| `layout` | `VERTICAL` | `VERTICAL` (one per line) or `HORIZONTAL` (side by side, wraps automatically) |
| `opacity` | `100` | Opacity of the whole pop-up (0..100) |
| `showComparison` | `false` | Append `(old⇨new)` after the value, e.g. `Attack Damage 10 (10⇨12)` |
| `fadeTicks` | `78` | Total lifetime of one pop-up in ticks (20 ticks = 1 s; 10..1200) |
| `queueMode` | `false` | Show one at a time; next appears after the previous one fully fades. Up to 32 queued, overflow replaces the current one |
| `hiddenAttributes` | `["minecraft:movement_speed"]` | Attribute ids that never show. Short ids without namespace also work |
| `gainColor` | `#7BD08C` | Color of the value when it increases |
| `lossColor` | `#E0695C` | Color of the value when it decreases |
| `animateChange` | `true` | Off = jump straight to the final value, no rolling animation |
| `showIcon` | `true` | Draw the hand-drawn ↑ / ↓ arrow before the attribute name |
| `iconGainColor` | `#7BD08C` | Color of the ↑ icon (blank = follow `gainColor`) |
| `iconLossColor` | `#E0695C` | Color of the ↓ icon (blank = follow `lossColor`) |
| `iconGainSize` | `8` | Size of the ↑ icon in pixels, scaled proportionally from 16×16 (1..64) |
| `iconLossSize` | `8` | Size of the ↓ icon in pixels (1..64) |
| `iconGainX` / `iconGainY` | `0` / `0` | Pixel offset of the ↑ icon relative to its default slot (-64..64) |
| `iconLossX` / `iconLossY` | `0` / `0` | Pixel offset of the ↓ icon relative to its default slot (-64..64) |

### Building from source

```bash
./gradlew build
```

The jar is written to `build/libs/attrdiff-1.0.0.jar`.

### License

MIT — see [LICENSE](LICENSE).

---

## 简体中文

### 这是什么

**Attribute Diff** 是一个纯客户端的 NeoForge 小模组：玩家身上的属性（最大生命值、护甲值、攻击伤害、移动速度……）一发生变化，就在屏幕指定位置飘出一条提示——

- 数字在 0.5 秒内从旧值**滚动**到新值；
- 属性名字前面显示手绘箭头（↑ 增加 / ↓ 减少）；
- 涨绿跌红，到时间后淡出消失。

它**只负责显示**，不注册方块、物品、属性，也不改游戏逻辑。装在客户端即可，单机、原版服务器都能用。

### 环境要求

| | |
|---|---|
| Minecraft | 26.1.2 |
| NeoForge | 26.1.2.94 及以上 |
| Java | 25 |
| 端 | 仅客户端 |

### 安装

1. 安装 Minecraft 26.1.2 对应的 NeoForge。
2. 把 `attrdiff-1.0.0.jar` 放进 `mods` 文件夹。
3. 启动游戏即可。

### 配置

首次启动会生成 `config/attrdiff-client.toml`，可以手动改，也可以在游戏内点 **模组 → Attribute Diff → 配置** 打开设置界面（全部选项带滑条 / 开关 / 提示，支持中英文）。

| 键 | 默认值 | 说明 |
|---|---|---|
| `position` | `BOTTOM_CENTER` | 锚点：`TOP_LEFT` / `TOP_CENTER` / `TOP_RIGHT` / `CENTER` / `BOTTOM_LEFT` / `BOTTOM_CENTER` / `BOTTOM_RIGHT` |
| `offsetX` / `offsetY` | `0` / `0` | 在锚点基础上左右 / 上下微调（像素，-400..400） |
| `maxLines` | `6` | 同时显示的行数（1..11）；**11 = 无上限** |
| `layout` | `VERTICAL` | `VERTICAL` 竖直（一条一行）/ `HORIZONTAL` 横向（排成一行，放不下自动换行） |
| `opacity` | `100` | 整条提示的不透明度（0..100） |
| `showComparison` | `false` | 开启后在数值后写 `(旧值⇨新值)`，如 `攻击伤害 10 (10⇨12)` |
| `fadeTicks` | `78` | 一条提示从出现到彻底消失的总时长（Tick，20 Tick = 1 秒；10..1200） |
| `queueMode` | `false` | 排队制：一次只显示一条，上一条彻底消失后再显示下一条；最多排队 32 条，超过会顶掉正在显示的那条 |
| `hiddenAttributes` | `["minecraft:movement_speed"]` | 不显示的属性 id 列表（不写命名空间的短 id 也认） |
| `gainColor` | `#7BD08C` | 属性增加时数字的颜色 |
| `lossColor` | `#E0695C` | 属性减少时数字的颜色 |
| `animateChange` | `true` | 关闭后直接显示改变后的数值，不做滚动 |
| `showIcon` | `true` | 在属性名字前显示手绘 ↑ / ↓ 箭头 |
| `iconGainColor` | `#7BD08C` | ↑ 箭头颜色（留空 = 跟随 `gainColor`） |
| `iconLossColor` | `#E0695C` | ↓ 箭头颜色（留空 = 跟随 `lossColor`） |
| `iconGainSize` | `8` | ↑ 箭头大小（像素，按 16×16 源图等比缩放，1..64） |
| `iconLossSize` | `8` | ↓ 箭头大小（像素，1..64） |
| `iconGainX` / `iconGainY` | `0` / `0` | ↑ 箭头相对默认位置的像素偏移（-64..64） |
| `iconLossX` / `iconLossY` | `0` / `0` | ↓ 箭头相对默认位置的像素偏移（-64..64） |

### 从源码构建

```bash
./gradlew build
```

产物在 `build/libs/attrdiff-1.0.0.jar`。

### 许可证

MIT，见 [LICENSE](LICENSE)。