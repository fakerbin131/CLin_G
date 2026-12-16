package com.example.attrdiff.client;

import com.example.attrdiff.AttrDiff;
import com.example.attrdiff.AttrDiffConfig;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 每 tick 给玩家的属性值拍一张快照，和上一张比，差出来的就是「属性变化」。
 *
 * <p>为什么用轮询而不是事件：原版没有「属性值被改写」这种回调，装备、药水、模组、指令
 * 各有各的入口，只有读快照才知道最终生效值。20Hz 读几十个数，开销可以忽略。</p>
 *
 * <p>两处防止误报：进世界 / 换维度后的 2 秒只建立基线不显示（那会儿属性正一包一包同步下来）；
 * 同一条属性的变化小于千分之一视为没变（浮点噪声）。</p>
 */
@EventBusSubscriber(modid = AttrDiff.MODID, value = Dist.CLIENT)
public final class AttributeWatcher {

    /** 基线快照 */
    private static Map<String, Double> last = Map.of();
    /** 当前盯着的玩家与维度；换了就重建基线 */
    private static Object trackedPlayer;
    private static Object trackedLevel;
    /** 这段 nanotime 之前只建立基线、不显示 */
    private static long quietUntil;

    private AttributeWatcher() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) {
            reset();
            return;
        }
        if (player.isDeadOrDying()) {
            reset();
            return;
        }
        if (player != trackedPlayer || mc.level != trackedLevel) {
            trackedPlayer = player;
            trackedLevel = mc.level;
            last = snapshot(player);
            quietUntil = System.nanoTime() + 2_000_000_000L;   // 2 秒
            return;
        }
        if (mc.isPaused()) {
            return;
        }

        Map<String, Double> now = snapshot(player);
        boolean quiet = System.nanoTime() < quietUntil;
        if (!quiet) {
            List<StatDiff.Change> changes = new ArrayList<>();
            for (Map.Entry<String, Double> entry : now.entrySet()) {
                Double before = last.get(entry.getKey());
                double after = entry.getValue();
                if (before == null) {
                    changes.add(new StatDiff.Change(entry.getKey(), 0.0D, after));
                } else if (Math.abs(after - before) > tolerance(before, after)) {
                    changes.add(new StatDiff.Change(entry.getKey(), before, after));
                }
            }
            // 整条属性消失（修饰符被摘干净后实例会没掉）= 掉到 0
            for (Map.Entry<String, Double> entry : last.entrySet()) {
                if (!now.containsKey(entry.getKey())) {
                    changes.add(new StatDiff.Change(entry.getKey(), entry.getValue(), 0.0D));
                }
            }
            // 配置里列出的「不显示属性」在这里滤掉
            if (!changes.isEmpty()) {
                List<? extends String> hidden = AttrDiffConfig.HIDDEN_ATTRIBUTES.get();
                changes.removeIf(change -> isHidden(change.id(), hidden));
            }
            if (!changes.isEmpty()) {
                StatDiff.INSTANCE.push(changes);
            }
        }
        last = now;
    }

    /** 隐藏名单里的属性 id 不显示；名单里写不带命名空间的短 id（如 movement_speed）也认 */
    private static boolean isHidden(String id, List<? extends String> hidden) {
        if (hidden == null || hidden.isEmpty()) {
            return false;
        }
        String lower = id.toLowerCase(java.util.Locale.ROOT);
        for (String raw : hidden) {
            if (raw == null) {
                continue;
            }
            String h = raw.trim().toLowerCase(java.util.Locale.ROOT);
            if (h.isEmpty()) {
                continue;
            }
            if (h.equals(lower)) {
                return true;
            }
            if (!h.contains(":") && lower.endsWith(":" + h)) {
                return true;
            }
        }
        return false;
    }

    private static void reset() {
        last = Map.of();
        trackedPlayer = null;
        trackedLevel = null;
        quietUntil = 0L;
    }

    private static Map<String, Double> snapshot(LocalPlayer player) {
        Map<String, Double> map = new LinkedHashMap<>();
        // 不能用 getSyncableAttributes()：它只返回 isClientSyncable() 的属性，
        // 而 1.21.2+ 里 attack_damage 这类属性不再同步给客户端，会被直接漏掉。
        // 改成遍历注册表里玩家实际拥有的全部属性实例（客户端本地的装备修饰符照样会算进去）。
        AttributeMap attributes = player.getAttributes();
        for (Holder<Attribute> holder : BuiltInRegistries.ATTRIBUTE.listElements().toList()) {
            if (!attributes.hasAttribute(holder)) {
                continue;
            }
            Identifier id = BuiltInRegistries.ATTRIBUTE.getKey(holder.value());
            if (id != null) {
                map.put(id.toString(), attributes.getValue(holder));
            }
        }
        return map;
    }

    /** 千分之一相对容差：浮点加减出来的 1e-16 噪声不该弹字 */
    private static double tolerance(double before, double after) {
        return 1.0E-3D * Math.max(1.0D, Math.max(Math.abs(before), Math.abs(after)));
    }
}
