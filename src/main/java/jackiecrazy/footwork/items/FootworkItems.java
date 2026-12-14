package jackiecrazy.footwork.items;

import jackiecrazy.footwork.Footwork;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class FootworkItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Footwork.MODID);

    public static final DeferredHolder<Item, Item> TESTER = ITEMS.register("animation_tester", AnimationTesterItem::new);
}
