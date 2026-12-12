package xiroc.dungeoncrawl.dungeon.type;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import org.jetbrains.annotations.Nullable;
import xiroc.dungeoncrawl.dungeon.blueprint.Blueprint;
import xiroc.dungeoncrawl.util.random.IRandom;
import xiroc.dungeoncrawl.util.random.value.RandomValue;

import java.util.Objects;
import java.util.Optional;

public record SecretRoom(IRandom<Holder<Blueprint>> variants, @Nullable RandomValue level, RandomValue amount, boolean visibleEntrance) {
    public static final Codec<SecretRoom> CODEC = RecordCodecBuilder.create(builder -> builder.group(
            Blueprint.RANDOM_HOLDER_CODEC.fieldOf("variants").forGetter(SecretRoom::variants),
            RandomValue.CODEC.optionalFieldOf("level").forGetter(secretRoom -> Optional.ofNullable(secretRoom.level())),
            RandomValue.CODEC.fieldOf("amount").forGetter(SecretRoom::amount),
            Codec.BOOL.fieldOf("visible_entrance").forGetter(SecretRoom::visibleEntrance)
    ).apply(builder, (variants, level, amount, visibleEntrance) ->
            new SecretRoom(
                    variants,
                    level.orElse(null),
                    amount,
                    visibleEntrance
            )
    ));

    public static class Builder {
        @Nullable
        private IRandom<Holder<Blueprint>> variants;
        @Nullable
        private RandomValue level;
        @Nullable
        private RandomValue amount;
        @Nullable
        private Boolean visibleEntrance;

        public Builder variants(IRandom<Holder<Blueprint>> variants) {
            this.variants = variants;
            return this;
        }

        public Builder level(RandomValue level) {
            this.level = level;
            return this;
        }

        public Builder amount(RandomValue amount) {
            this.amount = amount;
            return this;
        }

        public Builder visibleEntrance(boolean visible) {
            this.visibleEntrance = visible;
            return this;
        }

        public SecretRoom build() {
            Objects.requireNonNull(variants, "No variants were specified");
            Objects.requireNonNull(amount, "No amount was specified");
            Objects.requireNonNull(visibleEntrance, "Entrance visibility was not specified");
            return new SecretRoom(variants, level, amount, visibleEntrance);
        }
    }
}
