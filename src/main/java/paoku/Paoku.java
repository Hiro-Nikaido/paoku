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
		// ★ 关键修复：注册服务端→客户端的 Payload 类型
		PayloadTypeRegistry.playS2C().register(StaminaSyncS2CPacket.ID, StaminaSyncS2CPacket.CODEC);

		// 服务端 Tick 事件
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
				GameMode gameMode = player.interactionManager.getGameMode();
				if (gameMode == GameMode.CREATIVE || gameMode == GameMode.SPECTATOR) {
					continue;
				}

				if (player.isSprinting()) {
					if (StaminaManager.isExhausted(player) && StaminaManager.getStamina(player) < StaminaManager.MAX_STAMINA) {
						player.setSprinting(false);
					}
				}

				StaminaManager.tick(player);

				if (player.isSprinting()) {
					StaminaManager.drainStamina(player, 50.0f / 20.0f);
				}

				float current = StaminaManager.getStamina(player);
				float max = StaminaManager.MAX_STAMINA;
				boolean exhausted = StaminaManager.isExhausted(player);
				ServerPlayNetworking.send(player, new StaminaSyncS2CPacket(current, max, exhausted));
			}
		});

		System.out.println("[" + MOD_ID + "] 初始化完成！耐力系统已启动。");
	}
}