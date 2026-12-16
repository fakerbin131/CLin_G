package com.example.attrdiff;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

/**
 * 客户端配置（{@code config/attrdiff-client.toml}），全部集中在 {@code [display]} 一个分区里。
 *
 * <p>改完存盘即生效（FML 热重载），不用重启游戏。</p>
 */
public final class AttrDiffConfig {

    /** 排列方向 */
    public enum Layout {
        /** 竖直：一条一行，从上往下排 */
        VERTICAL,
        /** 横向：一条挨一条排成一行，放不下自动换行 */
        HORIZONTAL
    }

    /** 飘字整块的锚点位置（可以再用 offsetX / offsetY 微调） */
    public enum Position {
        TOP_LEFT, TOP_CENTER, TOP_RIGHT,
        CENTER,
        BOTTOM_LEFT, BOTTOM_CENTER, BOTTOM_RIGHT
    }

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.EnumValue<Position> POSITION;
    public static final ModConfigSpec.IntValue OFFSET_X;
    public static final ModConfigSpec.IntValue OFFSET_Y;
    public static final ModConfigSpec.IntValue MAX_LINES;
    public static final ModConfigSpec.EnumValue<Layout> LAYOUT;
    public static final ModConfigSpec.IntValue OPACITY;
    public static final ModConfigSpec.BooleanValue SHOW_COMPARISON;
    public static final ModConfigSpec.IntValue FADE_TICKS;
    public static final ModConfigSpec.BooleanValue QUEUE_MODE;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> HIDDEN_ATTRIBUTES;
    public static final ModConfigSpec.ConfigValue<String> GAIN_COLOR;
    public static final ModConfigSpec.ConfigValue<String> LOSS_COLOR;
    public static final ModConfigSpec.BooleanValue ANIMATE_CHANGE;
    public static final ModConfigSpec.BooleanValue SHOW_ICON;
    public static final ModConfigSpec.ConfigValue<String> ICON_GAIN_COLOR;
    public static final ModConfigSpec.ConfigValue<String> ICON_LOSS_COLOR;
    public static final ModConfigSpec.IntValue ICON_GAIN_SIZE;
    public static final ModConfigSpec.IntValue ICON_LOSS_SIZE;
    public static final ModConfigSpec.IntValue ICON_GAIN_X;
    public static final ModConfigSpec.IntValue ICON_GAIN_Y;
    public static final ModConfigSpec.IntValue ICON_LOSS_X;
    public static final ModConfigSpec.IntValue ICON_LOSS_Y;

    static {
        BUILDER.comment("属性变化飘字的显示设置").push("display");

        POSITION = BUILDER
            .comment("整块飘字的位置：TOP_LEFT / TOP_CENTER / TOP_RIGHT / CENTER / BOTTOM_LEFT / BOTTOM_CENTER / BOTTOM_RIGHT")
            .defineEnum("position", Position.BOTTOM_CENTER);

        OFFSET_X = BUILDER
            .comment("位置微调：水平偏移（界面缩放后的像素，正数往右）")
            .defineInRange("offsetX", 0, -400, 400);

        OFFSET_Y = BUILDER
            .comment("位置微调：垂直偏移（界面缩放后的像素，正数往下）")
            .defineInRange("offsetY", 0, -400, 400);

        MAX_LINES = BUILDER
            .comment("同时显示的行数，范围 1~11；11 表示无上限（来多少条显示多少条）")
            .defineInRange("maxLines", 6, 1, 11);

        LAYOUT = BUILDER
            .comment("显示方向：VERTICAL = 竖直（一条一行）；HORIZONTAL = 横向（一条挨一条排成一行）")
            .defineEnum("layout", Layout.VERTICAL);

        OPACITY = BUILDER
            .comment("不透明度（0~100）：100 = 完全不透明，50 = 半透明")
            .defineInRange("opacity", 100, 0, 100);

        SHOW_COMPARISON = BUILDER
            .comment("是否显示改变前与改变后的对比：开启后在数值后面写 (旧值⇨新值)，例如 攻击伤害 10 (10⇨12)")
            .define("showComparison", false);

        FADE_TICKS = BUILDER
            .comment("淡化时间（Tick）：一条飘字从出现到彻底消失的总时长，20 Tick = 1 秒")
            .defineInRange("fadeTicks", 78, 10, 1200);

        QUEUE_MODE = BUILDER
            .comment("排队制：开启后一次只显示一条，等上一条彻底消失再显示下一条；最多排队 32 条记录，超过就把正在显示的那条顶掉")
            .define("queueMode", false);

        HIDDEN_ATTRIBUTES = BUILDER
            .comment("不显示的属性：填属性 id（例如 minecraft:movement_speed），这里列出的属性变了也不会显示")
            .defineList("hiddenAttributes", List.of("minecraft:movement_speed"),
                s -> s instanceof String);

        GAIN_COLOR = BUILDER
            .comment("属性增加时的颜色，十六进制 #RRGGBB")
            .define("gainColor", "#7BD08C");

        LOSS_COLOR = BUILDER
            .comment("属性减少时的颜色，十六进制 #RRGGBB")
            .define("lossColor", "#E0695C");

        ANIMATE_CHANGE = BUILDER
            .comment("是否显示数值开始滚动的动画：关闭后直接显示改变后的数值，不会有数字转动")
            .define("animateChange", true);

        SHOW_ICON = BUILDER
            .comment("是否显示属性标志：在属性名字前面画一个箭头（增加 ↑ / 减少 ↓）")
            .define("showIcon", true);

        ICON_GAIN_COLOR = BUILDER
            .comment("属性增加时箭头（↑）的颜色，十六进制 #RRGGBB；留空 = 跟随 increase 颜色（gainColor）")
            .define("iconGainColor", "#7BD08C");

        ICON_LOSS_COLOR = BUILDER
            .comment("属性减少时箭头（↓）的颜色，十六进制 #RRGGBB；留空 = 跟随 decrease 颜色（lossColor）")
            .define("iconLossColor", "#E0695C");

        ICON_GAIN_SIZE = BUILDER
            .comment("增加箭头（↑）的大小（像素，正方形等比缩放，源图 16×16）")
            .defineInRange("iconGainSize", 8, 1, 64);

        ICON_LOSS_SIZE = BUILDER
            .comment("减少箭头（↓）的大小（像素，正方形等比缩放，源图 16×16）")
            .defineInRange("iconLossSize", 8, 1, 64);

        ICON_GAIN_X = BUILDER
            .comment("增加箭头（↑）的水平偏移（像素，正数往右；相对它原本在名字左边的位置）")
            .defineInRange("iconGainX", 0, -64, 64);

        ICON_GAIN_Y = BUILDER
            .comment("增加箭头（↑）的垂直偏移（像素，正数往下）")
            .defineInRange("iconGainY", 0, -64, 64);

        ICON_LOSS_X = BUILDER
            .comment("减少箭头（↓）的水平偏移（像素，正数往右；相对它原本在名字左边的位置）")
            .defineInRange("iconLossX", 0, -64, 64);

        ICON_LOSS_Y = BUILDER
            .comment("减少箭头（↓）的垂直偏移（像素，正数往下）")
            .defineInRange("iconLossY", 0, -64, 64);

        BUILDER.pop();
    }

    public static final ModConfigSpec SPEC = BUILDER.build();

    private AttrDiffConfig() {}

    // ============================================================
    // 读取端的小工具：把配置值转成渲染/逻辑要用的最终形态
    // ============================================================

    /** 行数上限；11 表示无上限，返回 Integer.MAX_VALUE */
    public static int maxLinesEffective() {
        int value = MAX_LINES.get();
        return value >= 11 ? Integer.MAX_VALUE : Math.max(1, value);
    }

    public static int opacityAlpha() {
        int percent = Math.max(0, Math.min(100, OPACITY.get()));
        return Math.round(255.0F * percent / 100.0F);
    }

    /** 总时长（毫秒） */
    public static double lifetimeMs() {
        return FADE_TICKS.get() * 50.0D;
    }

    /** 淡出段时长（毫秒）：最多 520ms，且不超过总时长的 40% */
    public static double fadeMs() {
        double life = lifetimeMs();
        return Math.min(520.0D, life * 0.4D);
    }

    /** 数字滚动时长（毫秒）：关掉动画为 0；开启动画时 500ms，但不超过总时长去掉淡出剩下的部分 */
    public static double rollMs() {
        if (!ANIMATE_CHANGE.get()) {
            return 0.0D;
        }
        double life = lifetimeMs();
        return Math.min(500.0D, Math.max(0.0D, life - fadeMs()));
    }

    private static volatile String gainSrc = null;
    private static volatile int gainRgb = 0x7BD08C;
    private static volatile String lossSrc = null;
    private static volatile int lossRgb = 0xE0695C;

    public static int gainRgb() {
        String text = GAIN_COLOR.get();
        if (!text.equals(gainSrc)) {
            gainRgb = parseColor(text, 0x7BD08C);
            gainSrc = text;
        }
        return gainRgb;
    }

    public static int lossRgb() {
        String text = LOSS_COLOR.get();
        if (!text.equals(lossSrc)) {
            lossRgb = parseColor(text, 0xE0695C);
            lossSrc = text;
        }
        return lossRgb;
    }

    private static volatile String iconGainSrc = null;
    private static volatile int iconGainRgb = 0x7BD08C;
    private static volatile String iconLossSrc = null;
    private static volatile int iconLossRgb = 0xE0695C;

    /** 增加的箭头颜色：留空则跟随 gainColor */
    public static int gainIconRgb() {
        String text = ICON_GAIN_COLOR.get();
        if (text == null || text.isBlank()) {
            return gainRgb();
        }
        if (!text.equals(iconGainSrc)) {
            iconGainRgb = parseColor(text, 0x7BD08C);
            iconGainSrc = text;
        }
        return iconGainRgb;
    }

    /** 减少的箭头颜色：留空则跟随 lossColor */
    public static int lossIconRgb() {
        String text = ICON_LOSS_COLOR.get();
        if (text == null || text.isBlank()) {
            return lossRgb();
        }
        if (!text.equals(iconLossSrc)) {
            iconLossRgb = parseColor(text, 0xE0695C);
            iconLossSrc = text;
        }
        return iconLossRgb;
    }

    /** 支持 "#RRGGBB"、"RRGGBB"、"0xRRGGBB"，写错就用默认色 */
    static int parseColor(String text, int fallback) {
        if (text == null) {
            return fallback;
        }
        String s = text.trim();
        if (s.startsWith("#")) {
            s = s.substring(1);
        } else if (s.startsWith("0x") || s.startsWith("0X")) {
            s = s.substring(2);
        }
        if (s.length() != 6) {
            return fallback;
        }
        try {
            return Integer.parseInt(s, 16) & 0xFFFFFF;
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
