package jackiecrazy.footwork.networking;

import jackiecrazy.footwork.Footwork;
import jackiecrazy.footwork.items.AnimationTesterItem;
import jackiecrazy.footwork.move.argument.misc.RenderItemArgument;
import jackiecrazy.footwork.move.motionframe.render.RenderItemGroup;
import jackiecrazy.footwork.move.motionframe.render.RenderNode;
import jackiecrazy.footwork.move.utils.ArgumentContext;
import jackiecrazy.footwork.utils.ActionJsonAdapters;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

import static jackiecrazy.footwork.items.AnimationTesterItem.*;

public record AnimationTesterSavePacket(InteractionHand hand, String renderData, String motionJson, boolean isManager) implements CustomPacketPayload {
    public static final Type<AnimationTesterSavePacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Footwork.MODID, "animation_tester_save"));

    public static final StreamCodec<FriendlyByteBuf, AnimationTesterSavePacket> STREAM_CODEC = StreamCodec.of(
            (buf, msg) -> {
                buf.writeBoolean(msg.hand == InteractionHand.MAIN_HAND);
                buf.writeUtf(msg.renderData, 8192);
                buf.writeUtf(msg.motionJson, 16384);
                buf.writeBoolean(msg.isManager);
            },
            buf -> new AnimationTesterSavePacket(
                    buf.readBoolean() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND,
                    buf.readUtf(8192),
                    buf.readUtf(16384),
                    buf.readBoolean()
            )
    );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(AnimationTesterSavePacket msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer player)) return;

            ItemStack held = player.getItemInHand(msg.hand);
            if (held.getItem() instanceof AnimationTesterItem) {
                CustomData existing = held.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
                CompoundTag tag = existing.copyTag();

                // Parse upper box
                try {
                    try {
                        ItemStack itemStack = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(msg.renderData)));
                        // Wrap as single-node group
                        RenderItemGroup group = new RenderItemGroup(new RenderNode.ItemNode(itemStack, Vec3.ZERO, Vec3.ZERO));
                        tag.put(NBT_RENDER_GROUP, group.toTag(player.registryAccess()));
                        tag.put("stack", itemStack.saveOptional(player.registryAccess()));
                    } catch (Exception e) {
                        tag.remove("stack");
                        // List of objects -> your deserializer
                        RenderItemArgument group = ActionJsonAdapters.gson.fromJson(msg.renderData, RenderItemArgument.class);
                        tag.put(NBT_RENDER_GROUP, group.resolve(new ArgumentContext(player, player)).toTag(player.registryAccess()));
                    }
                } catch (Exception e) {
                    player.sendSystemMessage(Component.literal("Failed to parse RenderGroup: " + e.getMessage()));
                    e.printStackTrace();
                }

                tag.putString("inputted_item", msg.renderData);
                tag.putString(NBT_MOTION_DATA, msg.motionJson);
                tag.putBoolean(NBT_IS_MANAGER, msg.isManager);
                held.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
            }
        });
    }
}
