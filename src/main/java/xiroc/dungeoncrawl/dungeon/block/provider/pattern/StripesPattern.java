package xiroc.dungeoncrawl.dungeon.block.provider.pattern;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import xiroc.dungeoncrawl.dungeon.block.provider.BlockStateProvider;

import java.util.Objects;

public record StripesPattern(BlockStateProvider even, BlockStateProvider odd, Direction.Axis axis, int mask) implements BlockStateProvider {
    private static final int DEFAULT_MASK = 1;
    private static final int MIN_ALLOWED_MASK = 1;

    public static final MapCodec<StripesPattern> MAP_CODEC = RecordCodecBuilder.mapCodec(builder -> builder.group(
            BlockStateProvider.CODEC.fieldOf("even").forGetter(StripesPattern::even),
            BlockStateProvider.CODEC.fieldOf("odd").forGetter(StripesPattern::odd),
            Direction.Axis.CODEC.fieldOf("axis").forGetter(StripesPattern::axis),
            Codec.intRange(MIN_ALLOWED_MASK, Integer.MAX_VALUE).optionalFieldOf("mask", DEFAULT_MASK).forGetter(StripesPattern::mask)
    ).apply(builder, StripesPattern::new));

    @Override
    public BlockState get(BlockPos pos, RandomSource random) {
        int coordinate = axis.choose(pos.getX(), pos.getY(), pos.getZ());
        return (coordinate & mask) == 0 ? even.get(pos, random) : odd.get(pos, random);
    }

    @Override
    public MapCodec<? extends BlockStateProvider> type() {
        return MAP_CODEC;
    }

    public static Builder stripes() {
        return new Builder();
    }

    public static class Builder {
        @Nullable
        private BlockStateProvider even;
        @Nullable
        private BlockStateProvider odd;
        @Nullable
        private Direction.Axis axis;
        private int mask = DEFAULT_MASK;

        public Builder even(BlockStateProvider even) {
            this.even = even;
            return this;
        }

        public Builder odd(BlockStateProvider odd) {
            this.odd = odd;
            return this;
        }

        public Builder axis(Direction.Axis axis) {
            this.axis = axis;
            return this;
        }

        public Builder mask(int mask) {
            this.mask = mask;
            return this;
        }

        public StripesPattern build() {
            Objects.requireNonNull(even, "Even case block state provider not specified");
            Objects.requireNonNull(odd, "Odd case block state provider not specified");
            Objects.requireNonNull(axis, "Stripe axis not specified");
            if (mask < MIN_ALLOWED_MASK) {
                throw new IllegalStateException("Specified stripe mask of " + mask + " is below the allowed minimum of " + MIN_ALLOWED_MASK);
            }
            return new StripesPattern(even, odd, axis, mask);
        }
    }
}
