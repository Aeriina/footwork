package jackiecrazy.footwork.capability.goal;

import jackiecrazy.footwork.Footwork;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.Optional;

public class GoalCapabilityProvider {

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<IGoalHelper>> ATTACHMENT =
            Footwork.ATTACHMENTS.register("targeting", () ->
                    AttachmentType.<IGoalHelper>builder(GoalCapability::new).build());

    public static Optional<IGoalHelper> getCap(LivingEntity le) {
        if (le == null) return Optional.empty();
        return Optional.of(le.getData(ATTACHMENT));
    }
}
