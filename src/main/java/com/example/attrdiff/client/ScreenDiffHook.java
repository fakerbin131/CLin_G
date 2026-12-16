package com.example.attrdiff.client;

import com.example.attrdiff.AttrDiff;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

/**
 * 有界面时的绘制入口：画在任意界面的最上层（锻造页、背包、聊天之类的都一样）。
 *
 * <p>用屏幕坐标定位（水平居中、下方），不从任何面板的 leftPos/topPos 推导，
 * 所以界面怎么摆、缩放多大都不影响它。</p>
 */
@EventBusSubscriber(modid = AttrDiff.MODID, value = Dist.CLIENT)
public final class ScreenDiffHook {

    private ScreenDiffHook() {}

    @SubscribeEvent
    public static void onScreenRender(ScreenEvent.Render.Post event) {
        if (!StatDiff.INSTANCE.active()) {
            return;
        }
        var graphics = event.getGuiGraphics();
        StatDiff.INSTANCE.render(graphics, Minecraft.getInstance().font,
            graphics.guiWidth(), graphics.guiHeight());
    }
}
