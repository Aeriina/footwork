package jackiecrazy.footwork.move.motionframe.render;

import jackiecrazy.footwork.utils.NBTUtils;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public sealed interface RenderNode
        permits RenderNode.BaseItemNode, RenderNode.BlockNode, RenderNode.ItemNode {

    Vec3 rotation();
    Vec3 translation();

    // ====================== SERIALIZER ======================
    StreamCodec<RegistryFriendlyByteBuf, RenderNode> STREAM_CODEC = StreamCodec.of(
            (buf, node) -> {
                NodeType type = node.getType();
                buf.writeEnum(type);

                switch (type) {
                    case BASE -> {
                    }
                    case BLOCK -> {
                        BlockNode n = (BlockNode) node;
                        buf.writeVarInt(Block.getId(n.state()));
                    }
                    case ITEM -> {
                        ItemNode n = (ItemNode) node;
                        ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, n.stack());
                    }
                }
                buf.writeVector3f(node.rotation().toVector3f());
                buf.writeVector3f(node.translation().toVector3f());
            },
            buf -> {
                NodeType type = buf.readEnum(NodeType.class);

                return switch (type) {
                    case BASE -> new BaseItemNode(
                            new Vec3(buf.readVector3f()),
                            new Vec3(buf.readVector3f())
                    );
                    case BLOCK -> new BlockNode(
                            Block.stateById(buf.readVarInt()),
                            new Vec3(buf.readVector3f()),
                            new Vec3(buf.readVector3f())
                    );
                    case ITEM -> new ItemNode(
                            ItemStack.OPTIONAL_STREAM_CODEC.decode(buf),
                            new Vec3(buf.readVector3f()),
                            new Vec3(buf.readVector3f())
                    );
                };
            }
    );

    EntityDataSerializer<RenderNode> SERIALIZER = new EntityDataSerializer<>() {
        @Override
        public @NotNull StreamCodec<? super RegistryFriendlyByteBuf, RenderNode> codec() {
            return STREAM_CODEC;
        }

        @Override
        public @NotNull RenderNode copy(@NotNull RenderNode node) {
            return switch (node.getType()) {
                case BASE -> {
                    BaseItemNode n = (BaseItemNode) node;
                    yield new BaseItemNode(n.rotation().scale(1), n.translation().scale(1));
                }
                case BLOCK -> {
                    BlockNode n = (BlockNode) node;
                    yield new BlockNode(n.state(), n.rotation().scale(1), n.translation().scale(1));
                }
                case ITEM -> {
                    ItemNode n = (ItemNode) node;
                    yield new ItemNode(n.stack().copy(), n.rotation().scale(1), n.translation().scale(1));
                }
            };
        }
    };

    // ====================== NBT ======================
    default CompoundTag toTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putString("type", getType().name());

        switch (getType()) {
            case BASE -> {
            }
            case BLOCK -> {
                BlockNode n = (BlockNode) this;
                Tag stateTag = BlockState.CODEC.encodeStart(NbtOps.INSTANCE, n.state()).getOrThrow();
                tag.put("state", stateTag);
            }
            case ITEM -> {
                ItemNode n = (ItemNode) this;
                tag.put("stack", n.stack().saveOptional(registries));
            }
        }
        tag.put("rotation", NBTUtils.toTag(rotation()));
        tag.put("translation", NBTUtils.toTag(translation()));
        return tag;
    }

    static RenderNode fromTag(CompoundTag tag, HolderLookup.Provider registries) {
        if (tag == null) return null;

        String typeStr = tag.getString("type");
        NodeType type = NodeType.valueOf(typeStr);

        return switch (type) {
            case BASE -> BaseItemNode.fromBasicTag(tag);
            case BLOCK -> BlockNode.fromBasicTag(tag);
            case ITEM -> ItemNode.fromBasicTag(tag, registries);
        };
    }

    // ====================== Helper ======================
    default NodeType getType() {
        if (this instanceof BaseItemNode) return NodeType.BASE;
        if (this instanceof BlockNode) return NodeType.BLOCK;
        if (this instanceof ItemNode) return NodeType.ITEM;
        throw new IllegalStateException("Unknown RenderNode type: " + this.getClass());
    }

    enum NodeType {
        BASE, BLOCK, ITEM
    }

    // ====================== Records ======================
    record BaseItemNode(Vec3 rotation, Vec3 translation) implements RenderNode {
        static BaseItemNode fromBasicTag(CompoundTag tag) {
            return new BaseItemNode(
                    NBTUtils.fromTag(tag.getCompound("rotation")),
                    NBTUtils.fromTag(tag.getCompound("translation"))
            );
        }
    }

    record BlockNode(BlockState state, Vec3 rotation, Vec3 translation) implements RenderNode {
        static BlockNode fromBasicTag(CompoundTag tag) {
            BlockState state = BlockState.CODEC.parse(NbtOps.INSTANCE, tag.get("state")).getOrThrow();

            return new BlockNode(
                    state,
                    NBTUtils.fromTag(tag.getCompound("rotation")),
                    NBTUtils.fromTag(tag.getCompound("translation"))
            );
        }
    }

    record ItemNode(ItemStack stack, Vec3 rotation, Vec3 translation) implements RenderNode {
        static ItemNode fromBasicTag(CompoundTag tag, HolderLookup.Provider registries) {
            ItemStack stack = ItemStack.parseOptional(registries, tag.getCompound("stack"));

            return new ItemNode(
                    stack,
                    NBTUtils.fromTag(tag.getCompound("rotation")),
                    NBTUtils.fromTag(tag.getCompound("translation"))
            );
        }
    }
}
