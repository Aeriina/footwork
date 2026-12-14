package jackiecrazy.footwork.move.argument.number;

import jackiecrazy.footwork.move.argument.Argument;
import jackiecrazy.footwork.move.utils.ArgumentContext;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;

public class AttributeValueArgument implements Argument<Double> {
    private Argument<Entity> reference_point;
    private Argument<ResourceLocation> attribute;
    private transient Holder<Attribute> attr;

    @Override
    public Double resolve(ArgumentContext argumentContext) {
        if (attr == null) {
            ResourceLocation id = attribute.resolve(argumentContext);
            if (id != null) {
                attr = BuiltInRegistries.ATTRIBUTE.getHolder(id).orElse(null);
            }
        }
        if (attr != null && reference_point.resolve(argumentContext) instanceof LivingEntity le)
            return le.getAttributeValue(attr);
        return attr != null ? attr.value().getDefaultValue() : 0.0;
    }
}
