package jackiecrazy.footwork.networking;

import jackiecrazy.footwork.Footwork;
import jackiecrazy.footwork.capability.timeslow.TimeSlowData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record UpdateTimeSlowPacket(int e, double spd, int time) implements CustomPacketPayload {
    public static final Type<UpdateTimeSlowPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Footwork.MODID, "update_time_slow"));

    public static final StreamCodec<FriendlyByteBuf, UpdateTimeSlowPacket> STREAM_CODEC = StreamCodec.of(
            (buf, pkt) -> {
                buf.writeInt(pkt.e);
                buf.writeDouble(pkt.spd);
                buf.writeInt(pkt.time);
            },
            buf -> new UpdateTimeSlowPacket(buf.readInt(), buf.readDouble(), buf.readInt())
    );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(UpdateTimeSlowPacket pkt, IPayloadContext context) {
        context.enqueueWork(() -> {
            ClientLevel world = Minecraft.getInstance().level;
            if (world != null) {
                Entity entity = world.getEntity(pkt.e);
                if (entity != null) {
                    TimeSlowData.getCap(entity).alterSpeed(pkt.time, pkt.spd);
                }
            }
        });
    }
}
