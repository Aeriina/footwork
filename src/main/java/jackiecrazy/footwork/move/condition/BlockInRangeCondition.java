package jackiecrazy.footwork.move.condition;

import jackiecrazy.footwork.move.argument.Argument;
import jackiecrazy.footwork.move.argument.number.FixedNumberArgument;
import jackiecrazy.footwork.move.argument.vector.ContextualVectorArgument;
import jackiecrazy.footwork.move.utils.ArgumentContext;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class BlockInRangeCondition extends Condition {
    private Argument<ResourceLocation> block;
    private Condition testAsTag;
    private transient Block bloc;
    private transient TagKey<Block> tag;
    private Argument<Double> range, min_count = FixedNumberArgument.ZERO;
    private Argument<Vec3> from = ContextualVectorArgument.INSTANCE;

    @Override
    public Boolean resolve(ArgumentContext argumentContext) {
        boolean testTag = testAsTag.resolve(argumentContext);
        if (testTag) {
            if (tag == null)
                tag = TagKey.create(Registries.BLOCK, block.resolve(argumentContext));
        } else if (bloc == null)
            bloc = BuiltInRegistries.BLOCK.get(block.resolve(argumentContext));
        Vec3 pos = from.resolve(argumentContext);
        double radius = range.resolve(argumentContext);
        return min_count.resolve(argumentContext) <= argumentContext.performer().level().getBlockStatesIfLoaded(new AABB(pos, pos).inflate(radius)).filter(bs -> testTag ? bs.is(tag) : bs.is(bloc)).count();
    }
}
