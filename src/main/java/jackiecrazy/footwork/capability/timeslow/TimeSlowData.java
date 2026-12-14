package jackiecrazy.footwork.capability.timeslow;

import jackiecrazy.footwork.Footwork;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.IdentityHashMap;
import java.util.Map;

public class TimeSlowData {
    private static final ITimeChange OHNO = new TimeCapability();

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<ITimeChange>> ATTACHMENT =
            Footwork.ATTACHMENTS.register("timeslow", () ->
                    AttachmentType.<ITimeChange>builder(holder -> holder instanceof Entity e ? new TimeCapability(e) : new TimeCapability()).build());

    private static final Map<Entity, ITimeChange> CACHE = new IdentityHashMap<>();

    public static ITimeChange getCap(Entity entity) {
        if (entity == null) return OHNO;
        return entity.getData(ATTACHMENT);
    }

    public static void flushCache() {
        CACHE.keySet().removeIf(e -> !e.isAlive());
    }

    public static void flushCache(Entity e) {
        CACHE.remove(e);
    }
}
