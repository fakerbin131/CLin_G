package com.example.attrdiff;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Attribute Diff —— 玩家属性一有变化，屏幕下方就飘一条「说清楚变了多少」。
 *
 * <p>纯客户端：只读取客户端同步下来的属性值，不需要服务端装、也不会碰任何游戏逻辑，
 * 所以原版服务器、别人的整合包都能直接用。</p>
 */
@Mod(AttrDiff.MODID)
public final class AttrDiff {

    public static final String MODID = "attrdiff";
    public static final Logger LOGGER = LoggerFactory.getLogger("AttributeDiff");

    public AttrDiff(IEventBus modBus, ModContainer container) {
        // 客户端配置：config/attrdiff-client.toml
        container.registerConfig(ModConfig.Type.CLIENT, AttrDiffConfig.SPEC, "attrdiff-client.toml");

        // 只有客户端才需要 HUD 层和配置界面；服务端跑这个模组时什么都不挂
        if (FMLEnvironment.getDist() == Dist.CLIENT) {
            modBus.addListener(com.example.attrdiff.client.DiffOverlay::register);
            // 模组列表里的「配置」按钮 → NeoForge 自动生成的配置界面（滑条 + 开关）
            container.registerExtensionPoint(
                net.neoforged.neoforge.client.gui.IConfigScreenFactory.class,
                net.neoforged.neoforge.client.gui.ConfigurationScreen::new);
        }
    }
}
