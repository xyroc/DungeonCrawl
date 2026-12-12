package xiroc.dungeoncrawl.dungeon.type.level;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import org.jetbrains.annotations.Nullable;
import xiroc.dungeoncrawl.dungeon.blueprint.Blueprint;
import xiroc.dungeoncrawl.util.random.IRandom;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public record CorridorStyle(List<Segment> segments, boolean shuffleStart) {
    private static final boolean DEFAULT_SHUFFLE_START = false;

    public interface Codecs {
        Codec<CorridorStyle> DIRECT = RecordCodecBuilder.create(builder -> builder.group(
                Segment.CODEC.listOf().fieldOf("segments").forGetter(CorridorStyle::segments),
                Codec.BOOL.optionalFieldOf("shuffle_start", DEFAULT_SHUFFLE_START).forGetter(CorridorStyle::shuffleStart)
        ).apply(builder, CorridorStyle::new));
        Codec<IRandom.Builder<CorridorStyle>> RANDOM_BUILDER = IRandom.makeBuilderCodec(DIRECT, "style", null);
        Codec<IRandom<CorridorStyle>> RANDOM = IRandom.makeCodec(RANDOM_BUILDER);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final ImmutableList.Builder<Segment> segments = ImmutableList.builder();
        private boolean shuffleStart = DEFAULT_SHUFFLE_START;

        public Builder segment(Segment.Builder segment) {
            return segment(segment.build());
        }

        public Builder segment(Segment segment) {
            segments.add(segment);
            return this;
        }

        public Builder shuffleStart(boolean shuffle) {
            this.shuffleStart = shuffle;
            return this;
        }

        public CorridorStyle build() {
            return new CorridorStyle(segments.build(), shuffleStart);
        }
    }

    /**
     * Represents a segment of the corridor.
     *
     * @param variants         The possible blueprints for the base part of the segment.
     * @param sideSegments     Decorative side parts to be added to junctures of the base segment, if present.
     * @param visibleEntrances Decorative side parts with a visible secret room entrance.
     * @param hiddenEntrances  Decorative side parts with a hidden secret room entrance.
     */
    public record Segment(IRandom<Holder<Blueprint>> variants,
                          @Nullable IRandom<Holder<Blueprint>> sideSegments,
                          @Nullable IRandom<Holder<Blueprint>> visibleEntrances,
                          @Nullable IRandom<Holder<Blueprint>> hiddenEntrances) {
        public static final Codec<Segment> CODEC = RecordCodecBuilder.create(builder -> builder.group(
                Blueprint.RANDOM_HOLDER_CODEC.fieldOf("variants").forGetter(Segment::variants),
                Blueprint.RANDOM_HOLDER_CODEC.optionalFieldOf("side_segments").forGetter(segment -> Optional.ofNullable(segment.sideSegments())),
                Blueprint.RANDOM_HOLDER_CODEC.optionalFieldOf("visible_entrances").forGetter(segment -> Optional.ofNullable(segment.visibleEntrances())),
                Blueprint.RANDOM_HOLDER_CODEC.optionalFieldOf("hidden_entrances").forGetter(segment -> Optional.ofNullable(segment.hiddenEntrances()))
        ).apply(builder, (segments, sideSegments, visibleEntrances, hiddenEntrances) -> new Segment(
                segments,
                sideSegments.orElse(null),
                visibleEntrances.orElse(null),
                hiddenEntrances.orElse(null))
        ));

        public static Builder builder() {
            return new Builder();
        }

        public static class Builder {
            @Nullable
            private IRandom<Holder<Blueprint>> variants = null;
            @Nullable
            private IRandom<Holder<Blueprint>> sideSegments = null;
            @Nullable
            private IRandom<Holder<Blueprint>> visibleEntrances = null;
            @Nullable
            private IRandom<Holder<Blueprint>> hiddenEntrances = null;

            public Builder variants(IRandom<Holder<Blueprint>> variants) {
                this.variants = variants;
                return this;
            }

            public Builder sideSegments(IRandom<Holder<Blueprint>> sideSegments) {
                this.sideSegments = sideSegments;
                return this;
            }

            public Builder visibleEntrances(IRandom<Holder<Blueprint>> visibleEntrances) {
                this.visibleEntrances = visibleEntrances;
                return this;
            }

            public Builder hiddenEntrances(IRandom<Holder<Blueprint>> hiddenEntrances) {
                this.hiddenEntrances = hiddenEntrances;
                return this;
            }

            public Segment build() {
                Objects.requireNonNull(variants, "Missing segment variants");
                return new Segment(variants, sideSegments, visibleEntrances, hiddenEntrances);
            }
        }
    }
}
