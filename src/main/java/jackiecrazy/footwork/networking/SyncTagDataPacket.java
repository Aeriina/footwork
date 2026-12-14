package jackiecrazy.footwork.networking;

import jackiecrazy.footwork.Footwork;
import jackiecrazy.footwork.move.motionframe.render.ItemPreTransforms;
import jackiecrazy.footwork.move.motionframe.render.RenderNode;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public record SyncTagDataPacket(Map<TagKey<Item>, RenderNode> map) implements CustomPacketPayload {
    public static final Type<SyncTagDataPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Footwork.MODID, "sync_tag_data"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncTagDataPacket> STREAM_CODEC = StreamCodec.of(
            (buf, packet) -> buf.writeMap(
                    packet.map,
                    (f, tag) -> f.writeResourceLocation(tag.location()),
                    (f, node) -> RenderNode.STREAM_CODEC.encode((RegistryFriendlyByteBuf) f, node)
            ),
            buf -> new SyncTagDataPacket(buf.readMap(
                    f -> ItemTags.create(f.readResourceLocation()),
                    f -> RenderNode.STREAM_CODEC.decode((RegistryFriendlyByteBuf) f)
            ))
    );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncTagDataPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> ItemPreTransforms.clientTagOverride(packet.map));
    }
}
