package paoku.stamina;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.MathHelper;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 耐力管理器（服务端权威）
 * 负责存储、恢复、消耗所有玩家的耐力值
 * 并实现“耗尽后必须回满才能再跑”的锁定机制
 */
public class StaminaManager {

    // ----- 常量配置 -----
    public static final float MAX_STAMINA = 1000.0f;          // 耐力上限
    private static final float REGEN_PER_SECOND = 100.0f;     // 每秒恢复 100
    private static final float REGEN_PER_TICK = REGEN_PER_SECOND / 20.0f; // 每 tick 恢复 5
    private static final int ACTION_COOLDOWN_TICKS = 10;      // 动作结束后 0.5 秒不恢复（10 ticks）

    // ----- 数据存储 -----
    private static final Map<UUID, Float> STAMINA_MAP = new HashMap<>();
    private static final Map<UUID, Integer> COOLDOWN_MAP = new HashMap<>();

    // ----- 新增：记录每个玩家是否处于“已耗尽”状态 -----
    private static final Map<UUID, Boolean> EXHAUSTED_MAP = new HashMap<>();

    // ----- 读取与写入 -----

    public static float getStamina(PlayerEntity player) {
        return STAMINA_MAP.getOrDefault(player.getUuid(), MAX_STAMINA);
    }

    public static void setStamina(PlayerEntity player, float value) {
        float clamped = MathHelper.clamp(value, 0.0f, MAX_STAMINA);
        STAMINA_MAP.put(player.getUuid(), clamped);

        // 更新耗尽状态
        UUID uuid = player.getUuid();
        if (clamped <= 0) {
            EXHAUSTED_MAP.put(uuid, true);
        } else if (clamped >= MAX_STAMINA) {
            EXHAUSTED_MAP.put(uuid, false);
        }
        // 其他情况（0 < clamped < MAX）保持原有状态不变
    }

    // ----- 查询耗尽状态 -----
    public static boolean isExhausted(PlayerEntity player) {
        return EXHAUSTED_MAP.getOrDefault(player.getUuid(), false);
    }

    // ----- 动作与冷却控制 -----

    public static boolean startAction(ServerPlayerEntity player, float cost) {
        float current = getStamina(player);
        if (current < cost) {
            return false;
        }
        setStamina(player, current - cost);
        COOLDOWN_MAP.put(player.getUuid(), ACTION_COOLDOWN_TICKS);
        return true;
    }

    public static void clearCooldown(ServerPlayerEntity player) {
        COOLDOWN_MAP.remove(player.getUuid());
    }

    // ----- 持续消耗（用于疾跑等） -----
    public static void drainStamina(ServerPlayerEntity player, float amount) {
        if (amount <= 0) return;

        float current = getStamina(player);
        float newValue = Math.max(0, current - amount);
        setStamina(player, newValue); // 内部会更新 EXHAUSTED_MAP

        // 只要有消耗动作，就重置冷却为 10 ticks（0.5 秒）
        COOLDOWN_MAP.put(player.getUuid(), ACTION_COOLDOWN_TICKS);

        // 如果耐力归零，强制取消疾跑
        if (newValue <= 0) {
            player.setSprinting(false);
        }
    }

    // ----- 服务端每 Tick 更新 -----
    public static void tick(ServerPlayerEntity player) {
        UUID uuid = player.getUuid();

        // 1. 检查恢复冷却
        int cooldown = COOLDOWN_MAP.getOrDefault(uuid, 0);
        if (cooldown > 0) {
            COOLDOWN_MAP.put(uuid, cooldown - 1);
            return;
        }

        // 2. 冷却结束，开始恢复耐力
        float current = getStamina(player);
        if (current < MAX_STAMINA) {
            float newStamina = Math.min(current + REGEN_PER_TICK, MAX_STAMINA);
            setStamina(player, newStamina); // 如果回满，内部会清除 exhausted 状态
        }
    }
}