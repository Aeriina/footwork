package jackiecrazy.footwork.event;

import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.bus.api.ICancellableEvent;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.bus.api.Event;

/**
 * default for... default, allow to bypass config hard cap
 */
public class ConsumePostureEvent extends LivingEvent implements ICancellableEvent {
    private TriState result = TriState.DEFAULT;
    public TriState getResult() { return result; }
    public void setResult(TriState result) { this.result = result; }
    private final float original;
    private final LivingEntity attacker;
    private float amount;
    private boolean resetCooldown;

    public ConsumePostureEvent(LivingEntity entity, LivingEntity attacker, float amnt) {
        super(entity);
        amount = original = amnt;
        this.attacker = attacker;
        resetCooldown = true;
    }

    public float getAmount() {
        return amount;
    }

    public void setAmount(float amount) {
        this.amount = amount;
    }

    public float getOriginal() {
        return original;
    }

    public LivingEntity getAttacker() {
        return attacker;
    }

    public boolean resetsCooldown() {
        return resetCooldown;
    }

    public void setResetCooldown(boolean reset) {
        resetCooldown = reset;
    }
}
