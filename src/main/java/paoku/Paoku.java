package paoku;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.GameMode;
import paoku.network.StaminaSyncS2CPacket;
import paoku.stamina.StaminaManager;

public class Paoku implements ModInitializer {
	public static final String MOD_ID = "paoku";

	@Override
	public void onInitialize() {
		PayloadTypeRegistry.playS2C().register(StaminaSyncS2CPacket.ID, StaminaSyncS2CPacket.CODEC);

		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
				GameMode gameMode = player.interactionManager.getGameMode();
				if (gameMode == GameMode.CREATIVE || gameMode == GameMode.SPECTATOR) {
					continue;
				}

				// ★ 核心拦截：在每 tick 开始时检查，如果处于疲劳期且正在疾跑，强制关闭
				if (StaminaManager.isExhausted(player) && player.isSprinting()) {
					player.setSprinting(false);
				}

				// 耐力恢复
				StaminaManager.tick(player);

				// 疾跑消耗（只有真正疾跑时才扣）
				if (player.isSprinting()) {
					StaminaManager.drainStamina(player, 50.0f / 20.0f);
				}

				// 同步耐力数据给客户端
				float current = StaminaManager.getStamina(player);
				float max = StaminaManager.MAX_STAMINA;
				boolean exhausted = StaminaManager.isExhausted(player);
				ServerPlayNetworking.send(player, new StaminaSyncS2CPacket(current, max, exhausted));
			}
		});

		System.out.println("[" + MOD_ID + "] 初始化完成！耐力系统已启动。");
	}
}