package jackiecrazy.footwork.event;

import net.neoforged.bus.api.ICancellableEvent;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingEvent;

public class ExposeEvent extends StunEvent implements ICancellableEvent {

    public ExposeEvent(LivingEntity entity, LivingEntity attacker, int staggerTime) {
        super(entity, attacker, staggerTime, true);
    }
}
