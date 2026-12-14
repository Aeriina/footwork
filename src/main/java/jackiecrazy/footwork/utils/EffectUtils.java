package jackiecrazy.footwork.utils;

import jackiecrazy.footwork.capability.goal.GoalCapabilityProvider;
import jackiecrazy.footwork.potion.FootworkEffects;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public class EffectUtils {
    //so you think immunity to my potions is clever, eh?

    /**
     * Attempts to add the potion effect. If it fails, the function will *permanently* apply all the attribute modifiers, with the option to stack them as well
     * Take that, wither!
     */
    public static boolean attemptAddPot(LivingEntity elb, MobEffectInstance pot, boolean stackWhenFailed) {
        Holder<MobEffect> p = pot.getEffect();
        elb.addEffect(pot);
        if (!elb.hasEffect(p)) {
            //I'm gonna do it anyways, take that.
            p.value().createModifiers(pot.getAmplifier(), (attrHolder, mod) -> {
                final AttributeInstance attribute = elb.getAttribute(attrHolder);
                if (attribute != null) {
                    if (stackWhenFailed) {
                        AttributeModifier am = attribute.getModifier(mod.id());
                        if (am != null && am.operation() == mod.operation()) {
                            AttributeModifier apply = new AttributeModifier(mod.id(), am.amount() + mod.amount(), am.operation());
                            attribute.removeModifier(mod.id());
                            attribute.addTransientModifier(apply);
                        } else attribute.addTransientModifier(mod);
                    } else {
                        attribute.removeModifier(mod.id());
                        attribute.addTransientModifier(mod);
                    }
                }
            });
            elb.getActiveEffectsMap().put(pot.getEffect(), pot);
            return false;
        } else {
            MobEffectInstance existing = elb.getEffect(pot.getEffect());
            if (existing != null) existing.update(pot);
        }
        return true;
    }

    /**
     * increases the potion amplifier on the entity, with options on the duration
     */
    public static MobEffectInstance stackPot(LivingEntity elb, MobEffectInstance toAdd, StackingMethod method) {
        Holder<MobEffect> p = toAdd.getEffect();
        MobEffectInstance pe = elb.getEffect(p);
        if (pe == null || method == StackingMethod.NONE) {
            return toAdd;
        }
        int length = pe.getDuration();
        int potency = pe.getAmplifier() + 1 + toAdd.getAmplifier();

        switch (method) {
            case ADD:
                length = toAdd.getDuration() + pe.getDuration();
                break;
            case MAX_DURATION:
                length = Math.max(pe.getDuration(), toAdd.getDuration());
                break;
            case MAX_POTENCY:
                length = pe.getAmplifier() == toAdd.getAmplifier() ? Math.max(pe.getDuration(), toAdd.getDuration()) : pe.getAmplifier() > toAdd.getAmplifier() ? pe.getDuration() : toAdd.getDuration();
                break;
            case MIN_DURATION:
                length = Math.min(pe.getDuration(), toAdd.getDuration());
                break;
            case MIN_POTENCY:
                length = pe.getAmplifier() == toAdd.getAmplifier() ? Math.min(pe.getDuration(), toAdd.getDuration()) : pe.getAmplifier() < toAdd.getAmplifier() ? pe.getDuration() : toAdd.getDuration();
                break;
            case ONLY_ADD:
                potency = toAdd.getAmplifier();
                length = toAdd.getDuration() + pe.getDuration();
                break;
        }
        return new MobEffectInstance(p, length, potency, pe.isAmbient(), pe.isVisible(), pe.showIcon());
    }

    public static int getEffectiveLevel(LivingEntity elb, Holder<MobEffect> p) {
        MobEffectInstance eff = elb.getEffect(p);
        if (eff != null)
            return eff.getAmplifier() + 1;
        return 0;
    }

    public static int getEffectiveLevel(LivingEntity elb, MobEffect p) {
        return getEffectiveLevel(elb, BuiltInRegistries.MOB_EFFECT.wrapAsHolder(p));
    }

    public static void causeFear(LivingEntity elb, LivingEntity applier, int duration) {
        attemptAddPot(elb, new MobEffectInstance(FootworkEffects.FEAR, duration, 0), false);
        if (elb instanceof Mob el) {
            el.getNavigation().stop();
            el.setTarget(null);
            GoalCapabilityProvider.getCap(elb).ifPresent(a -> a.setFearSource(applier));
        }
    }

    public enum StackingMethod {
        NONE,
        ADD,
        MAX_DURATION,
        MAX_POTENCY,
        MIN_DURATION,
        MIN_POTENCY,
        ONLY_ADD
    }
}
