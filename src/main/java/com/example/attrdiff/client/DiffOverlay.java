package com.example.attrdiff.client;

import com.example.attrdiff.AttrDiff;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.GuiLayer;

/**
 * 没有界面时（正常在游戏里跑）的绘制入口：挂在原版 HUD 最上层。
 *
 * <p>有界面时这里直接跳过——那种情况交给 {@link ScreenDiffHook}，
 * 否则同一行字会在 HUD 画一遍、再被界面盖掉一层，看着发虚。</p>
 *
 * <p>注册走模组总线（{@code AttrDiff} 构造里按客户端侧判断后挂上），
 * 这个类本身只在客户端被加载。</p>
 */
public final class DiffOverlay implements GuiLayer {

    private static final Identifier LAYER_ID = Identifier.fromNamespaceAndPath(AttrDiff.MODID, "stat_diff");

    /** 模组总线上注册 HUD 层 */
    public static void register(RegisterGuiLayersEvent event) {
        event.registerAboveAll(LAYER_ID, new DiffOverlay());
    }

    @Override
    public void render(GuiGraphicsExtractor graphics, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen != null || !StatDiff.INSTANCE.active()) {
            return;
        }
        StatDiff.INSTANCE.render(graphics, mc.font, graphics.guiWidth(), graphics.guiHeight());
    }
}
