package jackiecrazy.footwork.move.argument.stack;

import jackiecrazy.footwork.move.argument.Argument;
import jackiecrazy.footwork.move.argument.number.FixedNumberArgument;
import jackiecrazy.footwork.move.argument.resourcelocation.ResourceLocationArgument;
import jackiecrazy.footwork.move.utils.ArgumentContext;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public class RawItemStackArgument implements Argument<ItemStack> {
    private Argument<ResourceLocation> item;
    private Argument<Double> count = FixedNumberArgument.ZERO;
    private CompoundTag tag;

    public ItemStack resolve(ArgumentContext argumentContext) {
        ItemStack ret = new ItemStack(BuiltInRegistries.ITEM.get(item.resolve(argumentContext)));
        ret.setCount((int) Math.max(count.resolve(argumentContext), 1));
        if (tag != null)
            ret.set(DataComponents.CUSTOM_DATA, CustomData.of(tag.copy()));
        return ret;
    }

    public RawItemStackArgument setItem(String rl) {
        item = new ResourceLocationArgument.Raw(rl);
        return this;
    }
}
