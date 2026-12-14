package jackiecrazy.footwork.client.particle;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

import java.awt.*;

public class ScalingParticleType implements ParticleOptions {
    private final ParticleType<ScalingParticleType> type;
    private final double xsize, ysize;
    private final Color c;
    private final int life;

    public ScalingParticleType(ParticleType<ScalingParticleType> type, double xsize, double ysize, int ticks, int r, int g, int b) {
        super();
        this.type = type;
        this.xsize = xsize;
        this.ysize = ysize;
        c = new Color(r, g, b);
        life = ticks;
    }

    public ScalingParticleType(ParticleType<ScalingParticleType> type, double xsize, double ysize, int life, Color c) {
        this(type, xsize, ysize, life, c.getRed(), c.getGreen(), c.getBlue());
    }

    public ScalingParticleType(ParticleType<ScalingParticleType> type, double xsize, double ysize, int life) {
        this(type, xsize, ysize, life, 255, 255, 255);
    }

    public ScalingParticleType(ParticleType<ScalingParticleType> type, double xsize, double ysize) {
        this(type, xsize, ysize, 10);
    }

    public static MapCodec<ScalingParticleType> codec(ParticleType<ScalingParticleType> type) {
        return RecordCodecBuilder.mapCodec((grouper) ->
                grouper.group(
                        Codec.DOUBLE.fieldOf("xsize").forGetter((orig) -> orig.xsize),
                        Codec.DOUBLE.fieldOf("ysize").forGetter((orig) -> orig.ysize),
                        Codec.INT.fieldOf("time").forGetter((orig) -> orig.life),
                        Codec.INT.fieldOf("red").forGetter((orig) -> orig.c.getRed()),
                        Codec.INT.fieldOf("green").forGetter((orig) -> orig.c.getGreen()),
                        Codec.INT.fieldOf("blue").forGetter((orig) -> orig.c.getBlue())
                ).apply(grouper, (size1, size2, time, r, g, b) -> new ScalingParticleType(type, size1, size2, time, r, g, b)));
    }

    public static StreamCodec<RegistryFriendlyByteBuf, ScalingParticleType> streamCodec(ParticleType<ScalingParticleType> type) {
        return StreamCodec.of(
                (buf, val) -> {
                    buf.writeDouble(val.xsize);
                    buf.writeDouble(val.ysize);
                    buf.writeInt(val.life);
                    buf.writeInt(val.c.getRed());
                    buf.writeInt(val.c.getGreen());
                    buf.writeInt(val.c.getBlue());
                },
                buf -> new ScalingParticleType(type, buf.readDouble(), buf.readDouble(), buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt())
        );
    }

    public int getLife() {
        return life;
    }

    public Color getColor() {
        return c;
    }

    @Override
    public ParticleType<?> getType() {
        return type;
    }

    public double getXSize() {
        return xsize;
    }

    public double getYSize() {
        return ysize;
    }
}
