package jackiecrazy.footwork.handler;

import jackiecrazy.footwork.Footwork;
import jackiecrazy.footwork.api.CombatDamageSource;
import jackiecrazy.footwork.api.FootworkDamageArchetype;
import jackiecrazy.footwork.capability.action.ActionData;
import jackiecrazy.footwork.capability.resources.CombatData;
import jackiecrazy.footwork.capability.resources.ICombatCapability;
import jackiecrazy.footwork.capability.stylish.StylishData;
import jackiecrazy.footwork.capability.timeslow.TimeSlowData;
import jackiecrazy.footwork.capability.weaponry.CombatManipulator;
import jackiecrazy.footwork.capability.weaponry.ICombatItemCapability;
import jackiecrazy.footwork.entity.ai.CompelledVengeanceGoal;
import jackiecrazy.footwork.entity.ai.FearGoal;
import jackiecrazy.footwork.entity.ai.NoGoal;
import jackiecrazy.footwork.move.motionframe.render.ItemPreTransforms;
import jackiecrazy.footwork.potion.FootworkEffects;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

@EventBusSubscriber(modid = Footwork.MODID)
public class EntityHandler {

    private static final ResourceLocation ARMOR_REMOVAL_ID = ResourceLocation.fromNamespaceAndPath(Footwork.MODID, "temporary_armor_removal");
    private static final ResourceLocation ARMOR_MULT_ID = ResourceLocation.fromNamespaceAndPath(Footwork.MODID, "temporary_armor_multiplier");

    @SubscribeEvent
    public static void clear(LevelTickEvent.Post e) {
        if (e.getLevel().getGameTime() % 600 == 0) {
            //every 30 seconds flush the caches fully
            ActionData.flushCache();
            TimeSlowData.flushCache();
            CombatData.flushCache();
            StylishData.flushCache();
        }
    }

    @SubscribeEvent
    public static void removed(EntityLeaveLevelEvent e) {
        Entity en = e.getEntity();
        ActionData.flushCache(en);
        TimeSlowData.flushCache(en);
        CombatData.flushCache(en);
        StylishData.flushCache(en);
    }

    @SubscribeEvent
    public static void auxEffects(MobEffectEvent.Added e) {
        if (e.getEffectInstance().is(FootworkEffects.CONFUSION)) {
            //accompanied by nausea
            e.getEntity().addEffect(new MobEffectInstance(MobEffects.CONFUSION, e.getEffectInstance().getDuration(), e.getEffectInstance().getAmplifier()));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void damageAmp(LivingDamageEvent.Pre e) {
        if (e.getSource() instanceof CombatDamageSource cds) {
            e.setNewDamage(e.getNewDamage() * cds.getMultiplier());
        }
    }

    static boolean isMeleeAttack(DamageSource s) {
        if (s instanceof CombatDamageSource cds) {
            return cds.canProcAutoEffects();
        }
        return s.getEntity() != null && s.getEntity() == s.getDirectEntity() && !s.is(DamageTypeTags.IS_EXPLOSION) && !s.is(DamageTypeTags.IS_PROJECTILE);
    }

    static boolean isPhysicalAttack(DamageSource s) {
        if (s instanceof CombatDamageSource cds) {
            return cds.getDamageTyping() == FootworkDamageArchetype.PHYSICAL;
        }
        return !s.is(DamageTypeTags.IS_EXPLOSION) && !s.is(DamageTypeTags.IS_FIRE) && !s.is(DamageTypeTags.WITCH_RESISTANT_TO) && !s.is(DamageTypeTags.BYPASSES_ARMOR);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void pain(LivingIncomingDamageEvent e) {
        LivingEntity uke = e.getEntity();
        DamageSource ds = e.getSource();

        //damage amping from vulnerable
        if (uke.hasEffect(FootworkEffects.VULNERABLE) && !isPhysicalAttack(ds)) {
            MobEffectInstance vuln = uke.getEffect(FootworkEffects.VULNERABLE);
            if (vuln != null) {
                e.setAmount(e.getAmount() + vuln.getAmplifier() + 1);
            }
        }

        //armor piercing calculation
        AttributeInstance armorAttr = uke.getAttribute(Attributes.ARMOR);
        if (armorAttr != null) {
            armorAttr.removeModifier(ARMOR_REMOVAL_ID);
            armorAttr.removeModifier(ARMOR_MULT_ID);
            if (ds instanceof CombatDamageSource cds) {
                float mult = -cds.getArmorReductionPercentage();
                if (mult != 0) {
                    AttributeModifier armor = new AttributeModifier(ARMOR_MULT_ID, mult, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
                    armorAttr.addTransientModifier(armor);
                }
            }
        }

        //item capabilities
        ItemStack ukemain = uke.getMainHandItem();
        ItemStack ukeoff = uke.getOffhandItem();
        ICombatItemCapability mainCap = ukemain.getCapability(CombatManipulator.CAP);
        if (mainCap != null) {
            e.setAmount(mainCap.onBeingHurt(e.getSource(), uke, ukemain, e.getAmount()));
        }
        ICombatItemCapability offCap = ukeoff.getCapability(CombatManipulator.CAP);
        if (offCap != null) {
            e.setAmount(offCap.onBeingHurt(e.getSource(), uke, ukeoff, e.getAmount()));
        }
        if (ds.getEntity() instanceof LivingEntity seme) {
            ICombatItemCapability semeCap = seme.getMainHandItem().getCapability(CombatManipulator.CAP);
            if (semeCap != null) {
                e.setAmount(semeCap.hurtStart(e.getSource(), seme, uke, seme.getMainHandItem(), e.getAmount()) * semeCap.damageMultiplier(seme, uke, seme.getMainHandItem()));
                if (armorAttr != null) {
                    AttributeModifier armor = new AttributeModifier(ARMOR_REMOVAL_ID, -semeCap.armorIgnoreAmount(e.getSource(), seme, uke, seme.getMainHandItem(), e.getAmount()), AttributeModifier.Operation.ADD_VALUE);
                    armorAttr.addTransientModifier(armor);
                }
            }
        }
    }

    @SubscribeEvent
    public static void reload(OnDatapackSyncEvent e) {
        e.getRelevantPlayers().forEach(ItemPreTransforms::sendItemData);
    }

    @SubscribeEvent
    public static void takeThis(EntityJoinLevelEvent e) {
        if (e.getEntity() instanceof Mob mob) {
            mob.goalSelector.addGoal(-1, new NoGoal(mob));
            mob.targetSelector.addGoal(-1, new NoGoal(mob));
            if (e.getEntity() instanceof PathfinderMob creature) {
                mob.targetSelector.addGoal(0, new CompelledVengeanceGoal(creature));
                mob.targetSelector.addGoal(0, new FearGoal(creature));
            }
        } else if (!e.getLevel().isClientSide && e.getEntity() instanceof ServerPlayer sp) {
            ItemPreTransforms.sendItemData(sp);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void tanky(LivingDamageEvent.Pre e) {
        final LivingEntity uke = e.getEntity();
        AttributeInstance armorAttr = uke.getAttribute(Attributes.ARMOR);
        if (armorAttr != null) {
            armorAttr.removeModifier(ARMOR_REMOVAL_ID);
            armorAttr.removeModifier(ARMOR_MULT_ID);
        }
        if (e.getEntity().hasEffect(FootworkEffects.PETRIFY)) {
            e.setNewDamage(e.getNewDamage() / 2);
            CombatData.getCap(e.getEntity()).recordDamage(e.getNewDamage());
        }
        if (e.getSource().getEntity() instanceof LivingEntity seme) {
            if (isMeleeAttack(e.getSource())) {
                ItemStack sememain = seme.getMainHandItem();
                ICombatItemCapability semeCap = sememain.getCapability(CombatManipulator.CAP);
                if (semeCap != null) {
                    e.setNewDamage(semeCap.damageStart(e.getSource(), seme, uke, sememain, e.getNewDamage()));
                }
                ItemStack ukemain = uke.getMainHandItem();
                ItemStack ukeoff = uke.getOffhandItem();
                ICombatItemCapability mainCap = ukemain.getCapability(CombatManipulator.CAP);
                if (mainCap != null) {
                    e.setNewDamage(mainCap.onBeingDamaged(e.getSource(), uke, ukemain, e.getNewDamage()));
                }
                ICombatItemCapability offCap = ukeoff.getCapability(CombatManipulator.CAP);
                if (offCap != null) {
                    e.setNewDamage(offCap.onBeingDamaged(e.getSource(), uke, ukeoff, e.getNewDamage()));
                }
            }
        }
        if (e.getNewDamage() < 0) e.setNewDamage(0);
    }

    @SubscribeEvent
    public static void tickMobs(EntityTickEvent.Post e) {
        if (!(e.getEntity() instanceof LivingEntity elb)) return;
        if (CombatData.getCap(elb).isKnockdown() || CombatData.getCap(elb).isPinned() || elb.hasEffect(FootworkEffects.PETRIFY) || elb.hasEffect(FootworkEffects.SLEEP) || elb.hasEffect(FootworkEffects.PARALYSIS)) {
            elb.setXRot(elb.xRotO);
            elb.setYRot(elb.yRotO);
            elb.yHeadRot = elb.yHeadRotO;
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void clearEffects(LivingDamageEvent.Post e) {
        LivingEntity uke = e.getEntity();
        uke.removeEffect(FootworkEffects.DISTRACTION);
        uke.removeEffect(FootworkEffects.FEAR);
        uke.removeEffect(FootworkEffects.SLEEP);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void noHealing(LivingHealEvent e) {
        LivingEntity uke = e.getEntity();
        if (uke.hasEffect(FootworkEffects.PETRIFY)) {
            e.setCanceled(true);
        }
        if (uke.hasEffect(FootworkEffects.WOUND)) {
            MobEffectInstance wound = uke.getEffect(FootworkEffects.WOUND);
            if (wound != null) {
                e.setAmount(e.getAmount() * (0.95f - (0.05f * wound.getAmplifier())));
                if (e.getAmount() < 0) e.setCanceled(true);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void updateDamage(LivingDamageEvent.Post e) {
        if (e.getSource() instanceof CombatDamageSource cds) cds.setFinalDamage(e.getNewDamage());
    }
}
