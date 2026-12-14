package jackiecrazy.footwork.move.condition;

import jackiecrazy.footwork.move.argument.Argument;
import jackiecrazy.footwork.move.argument.entity.TargetEntityArgument;
import jackiecrazy.footwork.move.utils.ArgumentContext;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class IsTaggedWithCondition {
    public static class Mob extends Condition {
        private Argument<Entity> reference = TargetEntityArgument.INSTANCE;
        private transient TagKey<EntityType<?>> tagg;
        private Argument<ResourceLocation> tag;

        @Override
        public Boolean resolve(ArgumentContext argumentContext) {
            if (tagg == null) tagg = TagKey.create(Registries.ENTITY_TYPE, tag.resolve(argumentContext));
            Entity ref = reference.resolve(argumentContext);
            return ref.getType().is(tagg);
        }
    }

    public static class Damage extends Condition {
        private Argument<DamageSource> reference;
        private transient TagKey<DamageType> tagg;
        private Argument<ResourceLocation> tag;

        @Override
        public Boolean resolve(ArgumentContext argumentContext) {
            if (tagg == null) tagg = TagKey.create(Registries.DAMAGE_TYPE, tag.resolve(argumentContext));
            DamageSource ref = reference.resolve(argumentContext);
            return ref.is(tagg);
        }
    }

    public static class Stack extends Condition {
        private Argument<ItemStack> reference;
        private transient TagKey<Item> tagg;
        private Argument<ResourceLocation> tag;

        @Override
        public Boolean resolve(ArgumentContext argumentContext) {
            if (tagg == null) tagg = TagKey.create(Registries.ITEM, tag.resolve(argumentContext));
            ItemStack ref = reference.resolve(argumentContext);
            return ref.is(tagg);
        }
    }

    public static class Bloc extends Condition {
        private Argument<BlockState> reference;
        private transient TagKey<Block> tagg;
        private Argument<ResourceLocation> tag;

        @Override
        public Boolean resolve(ArgumentContext argumentContext) {
            if (tagg == null) tagg = TagKey.create(Registries.BLOCK, tag.resolve(argumentContext));
            BlockState ref = reference.resolve(argumentContext);
            return ref.is(tagg);
        }
    }
}
