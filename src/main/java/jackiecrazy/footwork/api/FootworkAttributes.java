package jackiecrazy.footwork.api;

import jackiecrazy.footwork.Footwork;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class FootworkAttributes {

    public static final ResourceLocation[] MODIFIERS = {
            ResourceLocation.fromNamespaceAndPath(Footwork.MODID, "modifier_0"),
            ResourceLocation.fromNamespaceAndPath(Footwork.MODID, "modifier_1"),
            ResourceLocation.fromNamespaceAndPath(Footwork.MODID, "modifier_2"),
            ResourceLocation.fromNamespaceAndPath(Footwork.MODID, "modifier_3")
    };
    public static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(Registries.ATTRIBUTE, Footwork.MODID);
    public static final DeferredHolder<Attribute, Attribute> STEALTH = ATTRIBUTES.register("stealth", () -> new RangedAttribute(Footwork.MODID + ".stealth", 0d, -1024, 1024).setSyncable(true));
    public static final DeferredHolder<Attribute, Attribute> ENCIRCLEMENT_DISTANCE = ATTRIBUTES.register("encirclement_distance", () -> new RangedAttribute(Footwork.MODID + ".encirclement_distance", 0d, 0, 1024).setSyncable(true));

}
