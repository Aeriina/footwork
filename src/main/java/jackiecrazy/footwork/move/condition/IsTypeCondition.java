package jackiecrazy.footwork.move.condition;

import jackiecrazy.footwork.move.argument.Argument;
import jackiecrazy.footwork.move.argument.entity.TargetEntityArgument;
import jackiecrazy.footwork.move.utils.ArgumentContext;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

public class IsTypeCondition extends Condition {
    private Argument<Entity> reference = TargetEntityArgument.INSTANCE;
    private ResourceLocation type;
    private transient TagKey<EntityType<?>> typeTag;

    @Override
    public Boolean resolve(ArgumentContext argumentContext) {
        Entity ref = reference.resolve(argumentContext);
        if (ref == null || type == null) return false;
        if (typeTag == null) {
            typeTag = TagKey.create(Registries.ENTITY_TYPE, type);
        }
        return ref.getType().is(typeTag);
    }
}
