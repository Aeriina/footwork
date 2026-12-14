package jackiecrazy.footwork.event;

import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.bus.api.ICancellableEvent;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.bus.api.Event;

/**
 * cancel to not consume spirit
 * allow to return true, deny to return false
 * if not canceled and denied, the spirit will be consumed but will return false.
 * if not canceled and allowed, the spirit will be consumed to the limit, but will always return true.
 */
public class ConsumeSpiritEvent extends LivingEvent implements ICancellableEvent {
    private TriState result = TriState.DEFAULT;
    public TriState getResult() { return result; }
    public void setResult(TriState result) { this.result = result; }
    private final float original;
    private float amount;
    public ConsumeSpiritEvent(LivingEntity entity, float amnt) {
        super(entity);
        amount=original=amnt;
    }

    public float getAmount(){
        return amount;
    }

    public float getOriginal() {
        return original;
    }

    public void setAmount(float amount){
        this.amount=amount;
    }
}
