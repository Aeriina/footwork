package jackiecrazy.footwork.move.action;

import jackiecrazy.footwork.Footwork;
import jackiecrazy.footwork.move.argument.Argument;
import jackiecrazy.footwork.move.argument.entity.CasterEntityArgument;
import jackiecrazy.footwork.move.utils.ActionContext;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import java.util.UUID;

public class AddAttributeModifierAction extends Action {
    private Argument<ResourceLocation> attribute;
    private transient Holder<Attribute> attr;
    private Argument<Double> amount;
    private AttributeModifier.Operation operation;
    private String name;
    private UUID uuid;
    private Argument<Entity> recipient = CasterEntityArgument.INSTANCE;

    @Override
    public int perform(ActionContext actionContext) {
        if (attr == null) {
            ResourceLocation id = attribute.resolve(actionContext);
            if (id != null) {
                attr = BuiltInRegistries.ATTRIBUTE.getHolder(id).orElse(null);
            }
        }
        if (attr != null && recipient.resolve(actionContext) instanceof LivingEntity ent) {
            AttributeInstance inst = ent.getAttribute(attr);
            if (inst != null) {
                ResourceLocation modId = ResourceLocation.fromNamespaceAndPath(
                        Footwork.MODID,
                        (name != null ? name.toLowerCase().replaceAll("[^a-z0-9/._-]", "_") : "action_mod") + "_" + (uuid != null ? uuid.toString() : "default")
                );
                inst.removeModifier(modId);
                AttributeModifier am = new AttributeModifier(modId, amount.resolve(actionContext), operation);
                inst.addTransientModifier(am);
            }
        }
        return 0;
    }
}
