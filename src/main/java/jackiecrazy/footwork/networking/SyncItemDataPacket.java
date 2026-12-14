package jackiecrazy.footwork.networking;

import jackiecrazy.footwork.Footwork;
import jackiecrazy.footwork.move.motionframe.render.ItemPreTransforms;
import jackiecrazy.footwork.move.motionframe.render.RenderNode;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public record SyncItemDataPacket(Map<Item, RenderNode> map) implements CustomPacketPayload {
    public static final Type<SyncItemDataPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Footwork.MODID, "sync_item_data"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncItemDataPacket> STREAM_CODEC = StreamCodec.of(
            (buf, packet) -> buf.writeMap(
                    packet.map,
                    (f, item) -> f.writeResourceLocation(BuiltInRegistries.ITEM.getKey(item)),
                    (f, node) -> RenderNode.STREAM_CODEC.encode((RegistryFriendlyByteBuf) f, node)
            ),
            buf -> new SyncItemDataPacket(buf.readMap(
                    f -> BuiltInRegistries.ITEM.get(f.readResourceLocation()),
                    f -> RenderNode.STREAM_CODEC.decode((RegistryFriendlyByteBuf) f)
            ))
    );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncItemDataPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> ItemPreTransforms.clientWeaponOverride(packet.map));
    }
}
