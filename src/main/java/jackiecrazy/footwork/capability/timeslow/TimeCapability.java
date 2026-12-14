package jackiecrazy.footwork.capability.timeslow;

import jackiecrazy.footwork.Footwork;
import jackiecrazy.footwork.networking.UpdateTimeSlowPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Tuple;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;

import java.lang.ref.WeakReference;
import java.util.ArrayList;

public class TimeCapability implements ITimeChange {
    private static final ResourceLocation GRAVITY = ResourceLocation.fromNamespaceAndPath(Footwork.MODID, "time_slow_gravity");
    private final ArrayList<Tuple<Integer, Double>> modify = new ArrayList<>();
    WeakReference<Entity> bind;
    private double speed = 1;
    private int longest;
    private double partialTick = 0;
    private boolean firstTick = true;
    private boolean gravity = false;
    private boolean gravityLock = false;

    public TimeCapability() {
    }

    public TimeCapability(Entity bindTo) {
        bind = new WeakReference<>(bindTo);
    }

    private void recalculateSpeed() {
        double spd = 1;
        longest = 0;
        for (Tuple<Integer, Double> entry : modify) {
            if (entry.getB() < spd) spd = entry.getB();
            if (entry.getA() > longest) longest = entry.getA();
        }
        speed = spd;
        if (bind != null) {
            final Entity bound = bind.get();
            if (bound == null) return;

            if (bound instanceof Player p) {
                var attr = p.getAttribute(Attributes.GRAVITY);
                if (attr != null) {
                    attr.removeModifier(GRAVITY);
                    attr.addTransientModifier(new AttributeModifier(GRAVITY, speed - 1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
                }
            }
            if (!bound.level().isClientSide) {
                PacketDistributor.sendToPlayersTrackingEntity(bound, new UpdateTimeSlowPacket(bound.getId(), spd, longest));
            }
        }
    }

    @Override
    public void alterSpeed(int ticks, double speed) {
        modify.add(new Tuple<>(ticks, speed));
        recalculateSpeed();
    }

    @Override
    public int tickDown(int currentTick) {
        modify.forEach(a -> a.setA(a.getA() - 1));
        if (modify.stream().anyMatch(a -> a.getA() <= 0)) {
            modify.removeIf(a -> a.getA() <= 0);
            recalculateSpeed();
        }
        if (firstTick) {
            recalculateSpeed();
            firstTick = false;
        }
        partialTick += speed;
        longest--;
        int ret = -1;
        while (partialTick >= 1) {
            partialTick -= 1;
            ret += 1;
        }
        return ret;
    }

    @Override
    public void resetSpeed() {
        speed = 1;
    }

    @Override
    public void setRawSpeed(int ticks, double speed) {
        this.speed = speed;
        this.longest = ticks;
    }

    @Override
    public float getPartialTick(float originalPT) {
        if (speed >= 1) return originalPT;
        return (float) (partialTick + originalPT * speed);
    }

    @Override
    public double getEffectiveSpeed() {
        return speed;
    }

    @Override
    public int getTimeRemaining() {
        return longest;
    }
}
