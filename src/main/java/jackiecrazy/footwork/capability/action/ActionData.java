package jackiecrazy.footwork.capability.action;

import jackiecrazy.footwork.Footwork;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.IdentityHashMap;
import java.util.Map;

public class ActionData {
    private static final IAttachAction OHNO = new DummyAttachActionCap();

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<IAttachAction>> ATTACHMENT =
            Footwork.ATTACHMENTS.register("actions", () ->
                    AttachmentType.<IAttachAction>builder(holder -> holder instanceof Entity e ? new AttachAction(e) : new DummyAttachActionCap()).build());

    private static final Map<Entity, IAttachAction> CACHE = new IdentityHashMap<>();

    public static IAttachAction getCap(Entity entity) {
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
