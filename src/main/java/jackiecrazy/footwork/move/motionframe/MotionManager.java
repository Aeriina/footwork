package jackiecrazy.footwork.move.motionframe;

import jackiecrazy.footwork.utils.EasingFunctionEnum;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.syncher.EntityDataSerializer;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

public abstract class MotionManager {
    public static final StreamCodec<RegistryFriendlyByteBuf, MotionManager> STREAM_CODEC = StreamCodec.of(
            (buf, mm) -> {
                buf.writeVector3f(mm.angular_velocity);
                buf.writeInt(mm.getDuration());
                final int increments = Math.max(1, mm.getDuration() / 20);
                int numOfFrames = mm.getDuration() / (increments + 1);
                buf.writeInt(numOfFrames);
                for (int x = 0; x < numOfFrames; x += increments) {
                    MotionFrame.STREAM_CODEC.encode(buf, mm.getNextPoint(x));
                }
            },
            buf -> {
                Vector3f ang = buf.readVector3f();
                int dur = buf.readInt();
                List<MotionFrame> mf = new ArrayList<>();
                int max = buf.readInt();
                for (int x = 0; x < max; x++) {
                    mf.add(MotionFrame.STREAM_CODEC.decode(buf));
                }
                return new MotionManagers.DefinitionMM(new MotionGroup(mf, EasingFunctionEnum.LINEAR, dur)).setAngularVelocity(ang);
            }
    );

    public static final EntityDataSerializer<MotionManager> SERIALIZER = new EntityDataSerializer<>() {
        @Override
        public @NotNull StreamCodec<? super RegistryFriendlyByteBuf, MotionManager> codec() {
            return STREAM_CODEC;
        }

        @Override
        public @NotNull MotionManager copy(@NotNull MotionManager mm) {
            return new MotionManagers.FixedMM(new MotionFrame(mm.getStartFrame().direction(), mm.getStartFrame().offset(), mm.getStartFrame().renderOrientation()), mm.getDuration()).setAngularVelocity(mm.angular_velocity);
        }
    };
    private Vector3f angular_velocity = new Vector3f();       // degrees per tick, axis * speed

    public MotionManager setAngularVelocity(Vector3f angularVelocity) {
        this.angular_velocity = angularVelocity;
        return this;
    }

    public Vector3f getSpin() {
        return angular_velocity;
    }

    public abstract MotionFrame getNextPoint(double elapsedTicks);

    public abstract int getDuration();

    public boolean hasEnded(int atTick, double atTimer) {
        return atTick > getDuration() * 1.5 || atTimer > getDuration();
    }

    public MotionFrame getStartFrame() {
        return getNextPoint(0);
    }

    public MotionFrame getEndFrame() {
        return getNextPoint(getDuration());
    }

    public abstract MotionManager flipFrames();
}
