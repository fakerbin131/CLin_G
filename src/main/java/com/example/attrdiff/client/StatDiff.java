package com.example.attrdiff.client;

import com.example.attrdiff.AttrDiff;
import com.example.attrdiff.AttrDiffConfig;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.Attribute;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 属性变化的飘字：屏幕锚点位置处的一列（或一行），一条属性一条记录。
 *
 * <p>所有观感都由 {@link AttrDiffConfig} 决定：位置、行数、方向、透明度、对比、淡化时间、
 * 排队制、隐藏属性、涨跌颜色、是否滚动。</p>
 *
 * <p>非排队模式下，同一条属性滚动中又变了不重新起跳，把目标值换掉继续滚；
 * 排队模式下每条变化都是一条独立记录，一次只显示一条，上一条彻底消失才轮到下一条。</p>
 */
public final class StatDiff {

    public static final StatDiff INSTANCE = new StatDiff();

    /** 排队制最多攒多少条记录 */
    public static final int QUEUE_LIMIT = 32;

    private static final int LINE_H = 11;
    private static final int ROW_GAP = 2;
    private static final int COL_GAP = 10;
    /** 顶部锚点时离屏幕上沿的距离 */
    private static final int TOP_MARGIN = 24;
    /** 底部锚点时离屏幕下沿的距离（让开快捷栏） */
    private static final int BOTTOM_MARGIN = 44;
    /** 左右锚点时离屏幕侧边的距离 */
    private static final int EDGE_MARGIN = 8;

    /** 属性名字前面那个箭头：16×16 的手绘像素图，按 8×8 画在字高里 */
    private static final int ICON_SIZE = 8;
    /** 源图边长：贴图是 16×16，必须用带源尺寸的 blit 重载整张采样，否则只取到左上角 8×8 一块 */
    private static final int ICON_SOURCE = 16;
    private static final int ICON_GAP = 2;
    private static final Identifier ICON_UP = Identifier.fromNamespaceAndPath(AttrDiff.MODID, "textures/gui/arrow_up.png");
    private static final Identifier ICON_DOWN = Identifier.fromNamespaceAndPath(AttrDiff.MODID, "textures/gui/arrow_down.png");

    private static final int NAME_RGB = 0xDCE5E1;
    private static final int COMPARE_RGB = 0x9AA9A3;

    /** 一条变化：从哪个值变到哪个值 */
    public record Change(String id, double before, double after) {}

    /** 一条记录；start == 0 表示还在排队、没轮到 */
    private static final class Entry {
        final String id;
        double before;
        double after;
        long start;

        Entry(String id, double before, double after, long start) {
            this.id = id;
            this.before = before;
            this.after = after;
            this.start = start;
        }
    }

    /**
     * 一条要画的内容，拆成三段（名字 / 数值 / 对比括号）。
     * icon 为 null 表示不画箭头；iconRgb 是给黑底贴图乘的颜色，alpha 里已经含淡出与透明度。
     * iconSize 是正方形边长（源图 16×16 等比缩放），iconDx/iconDy 是相对默认位置的像素偏移。
     */
    private record Piece(String name, String value, String compare, int valueRgb, int alpha,
                         Identifier icon, int iconRgb, int iconSize, int iconDx, int iconDy) {
        int width(Font font) {
            int w = font.width(name) + font.width(value);
            if (!compare.isEmpty()) {
                w += font.width(compare);
            }
            if (icon != null) {
                w += iconSize + ICON_GAP;
            }
            return w;
        }
    }

    private final List<Entry> entries = new ArrayList<>();
    private boolean queueModeLast = AttrDiffConfig.QUEUE_MODE.get();

    private StatDiff() {}

    /** 扔进一批变化（同一 tick 里所有变化的属性算一批） */
    public void push(List<Change> changes) {
        if (changes.isEmpty()) {
            return;
        }
        long now = System.nanoTime();
        boolean queue = AttrDiffConfig.QUEUE_MODE.get();
        if (queue != queueModeLast) {
            entries.clear();
            queueModeLast = queue;
        }
        double life = AttrDiffConfig.lifetimeMs();
        if (!queue) {
            entries.removeIf(e -> elapsedMs(e, now) > life);
            double roll = AttrDiffConfig.rollMs();
            for (Change change : changes) {
                int index = indexOf(change.id());
                if (index < 0) {
                    entries.add(new Entry(change.id(), change.before(), change.after(), now));
                } else {
                    Entry old = entries.get(index);
                    if (elapsedMs(old, now) < roll) {
                        // 还在滚：保留起点，只换目标
                        old.after = change.after();
                    } else {
                        old.before = old.after;
                        old.after = change.after();
                        old.start = now;
                    }
                }
            }
            int max = AttrDiffConfig.maxLinesEffective();
            while (entries.size() > max) {
                entries.remove(0);
            }
        } else {
            advance(now, true);
            for (Change change : changes) {
                entries.add(new Entry(change.id(), change.before(), change.after(), 0L));
            }
            // 超过排队上限：顶掉正在显示的那条（队首），后面的顶上
            while (entries.size() > QUEUE_LIMIT) {
                entries.remove(0);
                if (!entries.isEmpty() && entries.get(0).start == 0L) {
                    entries.get(0).start = now;
                }
            }
        }
    }

    public boolean active() {
        return !entries.isEmpty();
    }

    /** 什么时候读都行：渲染入口先调它清理过期的、推进队列 */
    public void tick() {
        long now = System.nanoTime();
        boolean queue = AttrDiffConfig.QUEUE_MODE.get();
        if (queue != queueModeLast) {
            entries.clear();
            queueModeLast = queue;
        }
        advance(now, queue);
    }

    private void advance(long now, boolean queue) {
        double life = AttrDiffConfig.lifetimeMs();
        if (queue) {
            while (!entries.isEmpty()) {
                Entry head = entries.get(0);
                if (head.start == 0L) {
                    head.start = now;
                    return;
                }
                if (elapsedMs(head, now) > life) {
                    entries.remove(0);
                    continue;
                }
                return;
            }
        } else {
            entries.removeIf(e -> elapsedMs(e, now) > life);
        }
    }

    public void render(GuiGraphicsExtractor g, Font font, int width, int height) {
        tick();
        if (entries.isEmpty()) {
            return;
        }
        boolean queue = AttrDiffConfig.QUEUE_MODE.get();
        double life = AttrDiffConfig.lifetimeMs();
        double fade = AttrDiffConfig.fadeMs();
        double roll = AttrDiffConfig.rollMs();
        boolean showCompare = AttrDiffConfig.SHOW_COMPARISON.get();
        int opacity = AttrDiffConfig.opacityAlpha();
        int gain = AttrDiffConfig.gainRgb();
        int loss = AttrDiffConfig.lossRgb();
        boolean showIcon = AttrDiffConfig.SHOW_ICON.get();
        int iconGain = AttrDiffConfig.gainIconRgb();
        int iconLoss = AttrDiffConfig.lossIconRgb();
        long now = System.nanoTime();

        // 1) 把要显示的记录变成可画的 Piece
        List<Piece> pieces = new ArrayList<>();
        int limit = queue ? 1 : Math.max(1, AttrDiffConfig.maxLinesEffective());
        for (Entry entry : entries) {
            if (pieces.size() >= limit) {
                break;
            }
            if (entry.start == 0L) {
                continue;
            }
            double elapsed = elapsedMs(entry, now);
            if (elapsed > life) {
                continue;
            }
            String name = nameOf(entry.id);
            if (name == null) {
                continue;
            }
            boolean rolling = roll > 0.0D && elapsed < roll;
            double p = rolling ? easeOut(elapsed / roll) : 1.0D;
            int alpha = fadeAlpha(elapsed, life, fade);
            alpha = alpha * opacity / 255;
            if (alpha <= 2) {
                continue;
            }
            double live = entry.before + (entry.after - entry.before) * p;
            String value = " " + format(live, rolling);
            int rgb = entry.after >= entry.before ? gain : loss;
            String compare = "";
            if (showCompare) {
                compare = " (" + format(entry.before, false) + "⇨" + format(entry.after, false) + ")";
            }
            boolean up = entry.after >= entry.before;
            Identifier icon = showIcon ? (up ? ICON_UP : ICON_DOWN) : null;
            int iconRgb = up ? iconGain : iconLoss;
            int iconSize = showIcon ? (up ? Math.max(1, AttrDiffConfig.ICON_GAIN_SIZE.get()) : Math.max(1, AttrDiffConfig.ICON_LOSS_SIZE.get())) : 0;
            int iconDx = showIcon ? (up ? AttrDiffConfig.ICON_GAIN_X.get() : AttrDiffConfig.ICON_LOSS_X.get()) : 0;
            int iconDy = showIcon ? (up ? AttrDiffConfig.ICON_GAIN_Y.get() : AttrDiffConfig.ICON_LOSS_Y.get()) : 0;
            pieces.add(new Piece(name, value, compare, rgb, alpha, icon, iconRgb, iconSize, iconDx, iconDy));
        }
        if (pieces.isEmpty()) {
            return;
        }

        // 2) 排版：竖直一条一行；横向挤一行，放不下换行
        boolean horizontal = AttrDiffConfig.LAYOUT.get() == AttrDiffConfig.Layout.HORIZONTAL;
        List<List<Piece>> rows = new ArrayList<>();
        int maxRowW = Math.max(40, width - EDGE_MARGIN * 2);
        if (!horizontal) {
            for (Piece piece : pieces) {
                rows.add(List.of(piece));
            }
        } else {
            List<Piece> row = new ArrayList<>();
            int rowW = 0;
            for (Piece piece : pieces) {
                int w = piece.width(font);
                if (!row.isEmpty() && rowW + COL_GAP + w > maxRowW) {
                    rows.add(row);
                    row = new ArrayList<>();
                    rowW = 0;
                }
                if (!row.isEmpty()) {
                    rowW += COL_GAP;
                }
                row.add(piece);
                rowW += w;
            }
            if (!row.isEmpty()) {
                rows.add(row);
            }
        }
        int blockW = 0;
        for (List<Piece> row : rows) {
            blockW = Math.max(blockW, rowWidth(row, font));
        }
        int blockH = rows.size() * LINE_H + (rows.size() - 1) * ROW_GAP;

        // 3) 锚点定位
        AttrDiffConfig.Position position = AttrDiffConfig.POSITION.get();
        int ox = AttrDiffConfig.OFFSET_X.get();
        int oy = AttrDiffConfig.OFFSET_Y.get();
        int x;
        switch (position) {
            case TOP_LEFT, BOTTOM_LEFT -> x = EDGE_MARGIN + ox;
            case TOP_RIGHT, BOTTOM_RIGHT -> x = width - EDGE_MARGIN - blockW + ox;
            default -> x = (width - blockW) / 2 + ox;
        }
        int y;
        switch (position) {
            case TOP_LEFT, TOP_CENTER, TOP_RIGHT -> y = TOP_MARGIN + oy;
            case CENTER -> y = (height - blockH) / 2 + oy;
            default -> y = height - BOTTOM_MARGIN - blockH + oy;
        }

        // 4) 画
        for (int r = 0; r < rows.size(); r++) {
            List<Piece> row = rows.get(r);
            int cursorX = x + (blockW - rowWidth(row, font)) / 2;
            int cursorY = y + r * (LINE_H + ROW_GAP);
            for (int i = 0; i < row.size(); i++) {
                Piece piece = row.get(i);
                int alpha = piece.alpha();
                if (piece.icon() != null) {
                    // 13 参重载：目标 size×size，采样整张 16×16 源图（第 9/10 个参数是采样区域，11/12 是贴图总尺寸）
                    // 贴图是黑/灰的手绘像素图：乘上图标颜色（带同样的淡出透明度）就是彩色箭头
                    int iconSize = piece.iconSize();
                    int iconY = cursorY + (LINE_H - 1 - iconSize) / 2;
                    g.blit(RenderPipelines.GUI_TEXTURED, piece.icon(),
                        cursorX + piece.iconDx(), iconY + piece.iconDy(),
                        0.0F, 0.0F, iconSize, iconSize, ICON_SOURCE, ICON_SOURCE,
                        ICON_SOURCE, ICON_SOURCE, withAlpha(piece.iconRgb(), alpha));
                    cursorX += iconSize + ICON_GAP;
                }
                g.text(font, piece.name(), cursorX, cursorY, withAlpha(NAME_RGB, alpha * 4 / 5), true);
                cursorX += font.width(piece.name());
                g.text(font, piece.value(), cursorX, cursorY, withAlpha(piece.valueRgb(), alpha), true);
                cursorX += font.width(piece.value());
                if (!piece.compare().isEmpty()) {
                    g.text(font, piece.compare(), cursorX, cursorY, withAlpha(COMPARE_RGB, alpha * 4 / 5), true);
                    cursorX += font.width(piece.compare());
                }
                cursorX += COL_GAP;
            }
        }
    }

    private static int rowWidth(List<Piece> row, Font font) {
        int w = 0;
        for (int i = 0; i < row.size(); i++) {
            if (i > 0) {
                w += COL_GAP;
            }
            w += row.get(i).width(font);
        }
        return w;
    }

    private static int fadeAlpha(double elapsed, double life, double fade) {
        double fadeStart = life - fade;
        if (elapsed <= fadeStart) {
            return 255;
        }
        double k = Math.max(0.0D, 1.0D - (elapsed - fadeStart) / fade);
        return (int) Math.round(255.0D * k);
    }

    private int indexOf(String id) {
        for (int i = 0; i < entries.size(); i++) {
            if (entries.get(i).id.equals(id)) {
                return i;
            }
        }
        return -1;
    }

    private static double elapsedMs(Entry entry, long now) {
        return (now - entry.start) / 1.0E6D;
    }

    /** 属性 id → 名字；没有翻译的（只回键名）返回 null，宁可不显示也不糊一串英文键上去 */
    private static String nameOf(String attributeId) {
        Identifier id = Identifier.tryParse(attributeId);
        if (id == null) {
            return null;
        }
        Attribute attribute = BuiltInRegistries.ATTRIBUTE.getValue(id);
        if (attribute == null) {
            return null;
        }
        String key = attribute.getDescriptionId();
        String text = Component.translatable(key).getString();
        if (text.equals(key) || text.isBlank()) {
            return null;
        }
        return text;
    }

    /**
     * 按量级决定小数位：100 以上整数、10 以上 1 位、1 以上 2 位、更小的 3 位。
     * 滚动中至少留 1 位，不然 12 → 12 看不出在动。
     */
    private static String format(double value, boolean rolling) {
        double abs = Math.abs(value);
        int decimals = abs >= 100.0D ? 0 : abs >= 10.0D ? 1 : abs >= 1.0D ? 2 : 3;
        if (rolling) {
            return String.format(Locale.ROOT, "%." + Math.max(1, decimals) + "f", value);
        }
        String text = String.format(Locale.ROOT, "%." + decimals + "f", value);
        if (text.contains(".")) {
            text = text.replaceAll("0+$", "");
            if (text.endsWith(".")) {
                text = text.substring(0, text.length() - 1);
            }
        }
        return "0".equals(text) ? "0" : text;
    }

    private static double easeOut(double t) {
        double k = Math.max(0.0D, Math.min(1.0D, t));
        return 1.0D - Math.pow(1.0D - k, 3.0D);
    }

    private static int withAlpha(int rgb, int alpha) {
        int a = Math.max(0, Math.min(255, alpha));
        return (a << 24) | (rgb & 0xFFFFFF);
    }
}
