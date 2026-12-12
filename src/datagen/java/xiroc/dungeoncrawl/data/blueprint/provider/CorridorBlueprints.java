package xiroc.dungeoncrawl.data.blueprint.provider;

import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import xiroc.dungeoncrawl.data.SharedKeys;
import xiroc.dungeoncrawl.data.blueprint.BlueprintKeys;
import xiroc.dungeoncrawl.data.blueprint.TemplateKeys;
import xiroc.dungeoncrawl.data.tags.BlockPoolTags;
import xiroc.dungeoncrawl.datapack.registry.DatapackRegistries;
import xiroc.dungeoncrawl.dungeon.block.provider.RandomBlock;
import xiroc.dungeoncrawl.dungeon.blueprint.Blueprint;
import xiroc.dungeoncrawl.dungeon.blueprint.BlueprintConfiguration;
import xiroc.dungeoncrawl.dungeon.blueprint.feature.FlowerPotFeature;
import xiroc.dungeoncrawl.dungeon.blueprint.feature.settings.PlacementSettings;
import xiroc.dungeoncrawl.dungeon.blueprint.template.block.type.FixedTemplateBlockType;
import xiroc.dungeoncrawl.util.random.IRandom;
import xiroc.dungeoncrawl.util.random.value.Constant;

import java.util.Optional;

public interface CorridorBlueprints {
    static void generate(BootstrapContext<Blueprint> context) {
        var blockPools = context.lookup(DatapackRegistries.BLOCK_STATE_POOLS);

        // Corridor Segments
        context.register(BlueprintKeys.Corridor.Segment.ARCH, new Blueprint(new BlueprintConfiguration.Builder()
                .template(TemplateKeys.Corridor.Segment.ARCH)
                .build()));

        context.register(BlueprintKeys.Corridor.Segment.BASE, new Blueprint(new BlueprintConfiguration.Builder()
                .template(TemplateKeys.Corridor.Segment.BASE)
                .build()));

        // Corridor Side Segments
        context.register(BlueprintKeys.Corridor.Side.BASE, new Blueprint(new BlueprintConfiguration.Builder()
                .template(TemplateKeys.Corridor.Side.BASE)
                .build()));

        context.register(BlueprintKeys.Corridor.Side.CROPS, new Blueprint(new BlueprintConfiguration.Builder()
                .template(TemplateKeys.Corridor.Side.CROPS)
                .mapBlock(Blocks.LIME_STAINED_GLASS, new FixedTemplateBlockType(new RandomBlock(new IRandom.Builder<BlockState>()
                        .setPools(blockPools.getOrThrow(BlockPoolTags.FARMLAND_CROPS))
                        .build())))
                .build()));

        context.register(BlueprintKeys.Corridor.Side.FIRE, new Blueprint(new BlueprintConfiguration.Builder()
                .template(TemplateKeys.Corridor.Side.FIRE)
                .build()));

        context.register(BlueprintKeys.Corridor.Side.FLOWER_POT, new Blueprint(new BlueprintConfiguration.Builder()
                .template(TemplateKeys.Corridor.Side.FLOWER_POT)
                .feature(new FlowerPotFeature(
                        new PlacementSettings(Optional.of(SharedKeys.Anchor.Feature.FLOWER_POT), new Constant(1)),
                        Blocks.PODZOL,
                        new RandomBlock(new IRandom.Builder<BlockState>()
                                .setPools(blockPools.getOrThrow(BlockPoolTags.PODZOL_FLOWERS))
                                .build())))
                .build()));

        context.register(BlueprintKeys.Corridor.Side.MASONRY, new Blueprint(new BlueprintConfiguration.Builder()
                .template(TemplateKeys.Corridor.Side.MASONRY)
                .build()));

        context.register(BlueprintKeys.Corridor.Side.ENTRANCE_BARRED, new Blueprint(new BlueprintConfiguration.Builder()
                .template(TemplateKeys.Corridor.Side.ENTRANCE_BARRED)
                .build()));

        context.register(BlueprintKeys.Corridor.Side.ENTRANCE_BOOKSHELF, new Blueprint(new BlueprintConfiguration.Builder()
                .template(TemplateKeys.Corridor.Side.ENTRANCE_BOOKSHELF)
                .build()));

        context.register(BlueprintKeys.Corridor.Side.ENTRANCE_DOOR, new Blueprint(new BlueprintConfiguration.Builder()
                .template(TemplateKeys.Corridor.Side.ENTRANCE_DOOR)
                .build()));

        context.register(BlueprintKeys.Corridor.Side.ENTRANCE_SEALED, new Blueprint(new BlueprintConfiguration.Builder()
                .template(TemplateKeys.Corridor.Side.ENTRANCE_SEALED)
                .build()));
    }
}
