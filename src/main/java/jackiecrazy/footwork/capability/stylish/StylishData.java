package jackiecrazy.footwork.capability.stylish;

import jackiecrazy.footwork.Footwork;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.capabilities.EntityCapability;

import java.util.IdentityHashMap;
import java.util.Map;

public class StylishData {
    private static final IStyleCapability OHNO = new NoStyleCap();

    public static final EntityCapability<IStyleCapability, Void> CAP = EntityCapability.createVoid(
            ResourceLocation.fromNamespaceAndPath(Footwork.MODID, "stylish_data"),
            IStyleCapability.class
    );

    private static final Map<Entity, IStyleCapability> CACHE = new IdentityHashMap<>();

    public static IStyleCapability getCap(LivingEntity entity) {
        if (entity == null) return OHNO;
        IStyleCapability cap = entity.getCapability(CAP);
        return cap != null ? cap : OHNO;
    }

    public static void flushCache() {
        CACHE.keySet().removeIf(e -> !e.isAlive());
    }

    public static void flushCache(Entity e) {
        CACHE.remove(e);
    }
}
