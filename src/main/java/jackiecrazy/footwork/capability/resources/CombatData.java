package jackiecrazy.footwork.capability.resources;

import jackiecrazy.footwork.Footwork;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.capabilities.EntityCapability;

import java.util.IdentityHashMap;
import java.util.Map;

public class CombatData {
    private static final ICombatCapability OHNO = new DummyCombatCap();

    public static final EntityCapability<ICombatCapability, Void> CAP = EntityCapability.createVoid(
            ResourceLocation.fromNamespaceAndPath(Footwork.MODID, "combat_data"),
            ICombatCapability.class
    );

    private static final Map<Entity, ICombatCapability> CACHE = new IdentityHashMap<>();

    public static ICombatCapability getCap(LivingEntity entity) {
        if (entity == null) return OHNO;
        ICombatCapability cap = entity.getCapability(CAP);
        return cap != null ? cap : OHNO;
    }

    public static void flushCache() {
        CACHE.keySet().removeIf(e -> !e.isAlive());
    }

    public static void flushCache(Entity e) {
        CACHE.remove(e);
    }
}
