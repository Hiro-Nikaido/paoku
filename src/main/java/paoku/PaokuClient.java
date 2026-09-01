package paoku;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import paoku.client.ClientStaminaData;
import paoku.network.StaminaSyncS2CPacket;

public class PaokuClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // 注册接收器（接收服务端发来的耐力数据）
        ClientPlayNetworking.registerGlobalReceiver(StaminaSyncS2CPacket.ID, (payload, context) -> {
            ClientStaminaData.sync(payload.stamina(), payload.maxStamina(), payload.exhausted());
        });

        // 注册 HUD 渲染回调
        HudRenderCallback.EVENT.register((drawContext, tickDelta) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null) return;

            float current = ClientStaminaData.getCurrentStamina();
            float max = ClientStaminaData.getMaxStamina();
            boolean exhausted = ClientStaminaData.isExhausted();

            int screenWidth = client.getWindow().getScaledWidth();
            int screenHeight = client.getWindow().getScaledHeight();

            int barWidth = 182;
            int barHeight = 6;
            int x = (screenWidth - barWidth) / 2;
            int y = screenHeight - 55;

            float ratio = Math.min(current / max, 1.0f);
            int fillWidth = (int) (ratio * (barWidth - 2));

            drawContext.fill(x, y, x + barWidth, y + barHeight, 0x88000000);

            int color;
            if (exhausted) {
                color = 0xFF666666;
            } else if (ratio > 0.6) {
                color = 0xFF00FFAA;
            } else if (ratio > 0.3) {
                color = 0xFFFFFF00;
            } else {
                color = 0xFFFF4444;
            }

            if (fillWidth > 0) {
                drawContext.fill(x + 1, y + 1, x + 1 + fillWidth, y + barHeight - 1, color);
            }

            drawContext.drawBorder(x, y, barWidth, barHeight, 0xFFAAAAAA);

            TextRenderer textRenderer = client.textRenderer;
            String text = String.format("%.0f / %.0f", current, max);
            if (exhausted) {
                text = "⛔ " + text;
            }
            int textWidth = textRenderer.getWidth(text);
            drawContext.drawText(textRenderer, text, x + (barWidth - textWidth) / 2, y - 10, 0xFFFFFFFF, true);
        });

        System.out.println("[" + Paoku.MOD_ID + "] 客户端初始化完成！耐力同步接收器与 HUD 已注册。");
    }
}