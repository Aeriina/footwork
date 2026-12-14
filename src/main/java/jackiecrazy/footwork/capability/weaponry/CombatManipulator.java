package jackiecrazy.footwork.capability.weaponry;

import jackiecrazy.footwork.Footwork;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.ItemCapability;

import java.util.Optional;

public class CombatManipulator {

    public static final ItemCapability<ICombatItemCapability, Void> CAP = ItemCapability.createVoid(
            ResourceLocation.fromNamespaceAndPath(Footwork.MODID, "combat_item"),
            ICombatItemCapability.class
    );

    public static Optional<ICombatItemCapability> getCap(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return Optional.empty();
        return Optional.ofNullable(stack.getCapability(CAP));
    }
}
