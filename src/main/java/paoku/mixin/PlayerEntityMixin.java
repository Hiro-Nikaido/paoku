package paoku.mixin;

import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.GameMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import paoku.stamina.StaminaManager;

@Mixin(ServerPlayerEntity.class)
public abstract class PlayerEntityMixin {

    /**
     * 拦截 ServerPlayerEntity.setSprinting()
     * 当玩家试图开启疾跑（sprinting == true）时：
     * - 疲劳期 或 耐力为0，直接取消本次调用 → 疾跑根本不会启动
     */
    @Inject(method = "setSprinting", at = @At("HEAD"), cancellable = true)
    private void onSetSprinting(boolean sprinting, CallbackInfo ci) {
        ServerPlayerEntity player = (ServerPlayerEntity) (Object) this;

        GameMode gm = player.interactionManager.getGameMode();
        if (gm == GameMode.CREATIVE || gm == GameMode.SPECTATOR) return;

        if (sprinting) {
            if (StaminaManager.isExhausted(player) || StaminaManager.getStamina(player) < 1) {
                ci.cancel(); // 取消这次 setSprinting 调用，疾跑不会开启
            }
        }
    }
}