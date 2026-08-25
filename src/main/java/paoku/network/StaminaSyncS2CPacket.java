package paoku.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import paoku.Paoku;

public record StaminaSyncS2CPacket(float stamina, float maxStamina, boolean exhausted) implements CustomPayload {
    public static final Id<StaminaSyncS2CPacket> ID = new Id<>(Identifier.of(Paoku.MOD_ID, "stamina_sync"));
    public static final PacketCodec<RegistryByteBuf, StaminaSyncS2CPacket> CODEC = PacketCodec.of(
            (value, buf) -> {
                buf.writeFloat(value.stamina);
                buf.writeFloat(value.maxStamina);
                buf.writeBoolean(value.exhausted);
            },
            buf -> new StaminaSyncS2CPacket(buf.readFloat(), buf.readFloat(), buf.readBoolean())
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}