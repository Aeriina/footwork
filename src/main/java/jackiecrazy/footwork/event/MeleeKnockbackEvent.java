package jackiecrazy.footwork.event;

import net.neoforged.neoforge.common.util.TriState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.bus.api.Event;

public class MeleeKnockbackEvent extends LivingEvent {
    private TriState result = TriState.DEFAULT;
    public TriState getResult() { return result; }
    public void setResult(TriState result) { this.result = result; }
    protected final double originalStrength;
    protected final double originalRatioX, originalRatioZ;
    protected LivingEntity attacker;
    protected DamageSource ds;
    protected double strength;
    protected double ratioX, ratioZ;

    public MeleeKnockbackEvent(LivingEntity attacker, DamageSource source, LivingEntity target, double strength, double ratioX, double ratioZ) {
        super(target);
        this.strength = this.originalStrength = strength;
        this.ratioX = this.originalRatioX = ratioX;
        this.ratioZ = this.originalRatioZ = ratioZ;
        ds = source;
        this.attacker = attacker;
    }

    public double getStrength() {return this.strength;}

    public void setStrength(float strength) {this.strength = strength;}

    public double getRatioX() {return this.ratioX;}

    public void setRatioX(double ratioX) {this.ratioX = ratioX;}

    public double getRatioZ() {return this.ratioZ;}

    public void setRatioZ(double ratioZ) {this.ratioZ = ratioZ;}

    public double getOriginalStrength() {return this.originalStrength;}

    public double getOriginalRatioX() {return this.originalRatioX;}

    public double getOriginalRatioZ() {return this.originalRatioZ;}

    public LivingEntity getAttacker() {
        return attacker;
    }

    public DamageSource getDamageSource() {
        return ds;
    }
}
