package jackiecrazy.footwork.move.argument.resourcelocation;

import jackiecrazy.footwork.move.argument.Argument;
import jackiecrazy.footwork.move.utils.ArgumentContext;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class RegistryNameArgument extends ResourceLocationArgument {
    Argument<?> of;

    @Override
    public ResourceLocation resolve(ArgumentContext argumentContext) {
        Object obj = of.resolve(argumentContext);
        if (obj instanceof Item i) return BuiltInRegistries.ITEM.getKey(i);
        if (obj instanceof ItemStack i) return BuiltInRegistries.ITEM.getKey(i.getItem());
        if (obj instanceof EntityType<?> i) return BuiltInRegistries.ENTITY_TYPE.getKey(i);
        if (obj instanceof Entity i) return BuiltInRegistries.ENTITY_TYPE.getKey(i.getType());
        if (obj instanceof MobEffect i) return BuiltInRegistries.MOB_EFFECT.getKey(i);
        if (obj instanceof MobEffectInstance i) return BuiltInRegistries.MOB_EFFECT.getKey(i.getEffect().value());
        if (obj instanceof Block i) return BuiltInRegistries.BLOCK.getKey(i);
        if (obj instanceof BlockState i) return BuiltInRegistries.BLOCK.getKey(i.getBlock());
        if (obj instanceof SoundEvent i) return BuiltInRegistries.SOUND_EVENT.getKey(i);
        return null;
    }
}
