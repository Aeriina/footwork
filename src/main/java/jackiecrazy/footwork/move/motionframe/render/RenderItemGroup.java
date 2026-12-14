package jackiecrazy.footwork.move.motionframe.render;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.syncher.EntityDataSerializer;
import org.jetbrains.annotations.NotNull;

public record RenderItemGroup(RenderNode... nodes) {
    public static final StreamCodec<RegistryFriendlyByteBuf, RenderItemGroup> STREAM_CODEC = StreamCodec.of(
            (buf, mm) -> {
                buf.writeInt(mm.nodes.length);
                for (RenderNode i : mm.nodes) {
                    RenderNode.STREAM_CODEC.encode(buf, i);
                }
            },
            buf -> {
                int length = buf.readInt();
                RenderNode[] mf = new RenderNode[length];
                for (int x = 0; x < length; x++) {
                    mf[x] = RenderNode.STREAM_CODEC.decode(buf);
                }
                return new RenderItemGroup(mf);
            }
    );

    public static final EntityDataSerializer<RenderItemGroup> SERIALIZER = new EntityDataSerializer<>() {
        @Override
        public @NotNull StreamCodec<? super RegistryFriendlyByteBuf, RenderItemGroup> codec() {
            return STREAM_CODEC;
        }

        @Override
        public @NotNull RenderItemGroup copy(@NotNull RenderItemGroup mm) {
            RenderNode[] ret = new RenderNode[mm.nodes.length];
            for (int x = 0; x < ret.length; x++) {
                ret[x] = RenderNode.SERIALIZER.copy(mm.nodes[x]);
            }
            return new RenderItemGroup(ret);
        }
    };

    public CompoundTag toTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();

        for (RenderNode node : nodes()) {
            if (node != null) {
                list.add(node.toTag(registries));
            }
        }

        tag.put("nodes", list);
        return tag;
    }

    public static RenderItemGroup fromTag(CompoundTag tag, HolderLookup.Provider registries) {
        if (tag == null || !tag.contains("nodes", Tag.TAG_LIST)) {
            return new RenderItemGroup(); // empty group
        }

        ListTag list = tag.getList("nodes", Tag.TAG_COMPOUND);
        RenderNode[] nodes = new RenderNode[list.size()];

        for (int i = 0; i < list.size(); i++) {
            nodes[i] = RenderNode.fromTag(list.getCompound(i), registries);
        }

        return new RenderItemGroup(nodes);
    }
}
