package paoku.client;

/**
 * 客户端耐力数据缓存
 * 由网络包更新，由 HUD 渲染读取
 */
public class ClientStaminaData {
    private static float currentStamina = 1000.0f;
    private static float maxStamina = 1000.0f;
    private static boolean exhausted = false;

    public static float getCurrentStamina() {
        return currentStamina;
    }

    public static float getMaxStamina() {
        return maxStamina;
    }

    public static boolean isExhausted() {
        return exhausted;
    }

    public static void sync(float stamina, float max, boolean ex) {
        currentStamina = stamina;
        maxStamina = max;
        exhausted = ex;
    }
}