package xiroc.dungeoncrawl.data.type;

import net.minecraft.core.Holder;
import net.minecraft.data.worldgen.BootstrapContext;
import xiroc.dungeoncrawl.data.SharedKeys;
import xiroc.dungeoncrawl.data.blueprint.BlueprintKeys;
import xiroc.dungeoncrawl.data.loot.chest.ChestLootTableKeys;
import xiroc.dungeoncrawl.data.tags.BlueprintPoolTags;
import xiroc.dungeoncrawl.data.tags.spawner.SpawnerTypePoolTags;
import xiroc.dungeoncrawl.datapack.registry.DatapackRegistries;
import xiroc.dungeoncrawl.dungeon.blueprint.Blueprint;
import xiroc.dungeoncrawl.dungeon.generator.level.ClusterNodeSettings;
import xiroc.dungeoncrawl.dungeon.generator.level.LevelGeneratorSettings;
import xiroc.dungeoncrawl.dungeon.monster.SpawnerType;
import xiroc.dungeoncrawl.dungeon.type.SecretRoom;
import xiroc.dungeoncrawl.dungeon.type.level.CorridorStyle;
import xiroc.dungeoncrawl.dungeon.type.level.LevelType;
import xiroc.dungeoncrawl.dungeon.type.level.SpecialRoom;
import xiroc.dungeoncrawl.util.random.IRandom;
import xiroc.dungeoncrawl.util.random.value.Constant;
import xiroc.dungeoncrawl.util.random.value.Range;

public interface LevelTypes {
    static void generate(BootstrapContext<LevelType> context) {
        final var spawnerTypePools = context.lookup(DatapackRegistries.SPAWNER_TYPE_POOLS);
        final var blueprints = context.lookup(DatapackRegistries.BLUEPRINT);
        final var blueprintPools = context.lookup(DatapackRegistries.BLUEPRINT_POOLS);

        context.register(SharedKeys.Dungeon.Level.DEFAULT, new LevelType.Builder()
                .settings(new LevelGeneratorSettings.Builder()
                        .maxRooms(64)
                        .corridorLength(new Range(3, 20))
                        .maxDepth(8)
                        .minStairsDepth(3)
                        .minSeparation(10)
                        .maxClusterNodes(2))
                .rooms(new LevelType.LevelRooms.Builder()
                        .ordinary(new IRandom.Builder<Holder<Blueprint>>()
                                .add(blueprints.getOrThrow(BlueprintKeys.Room.BRICK))
                                .add(blueprints.getOrThrow(BlueprintKeys.Room.CORNER))
                                .add(blueprints.getOrThrow(BlueprintKeys.Room.DARK_HALL))
                                .add(blueprints.getOrThrow(BlueprintKeys.Room.ENIKO))
                                .add(blueprints.getOrThrow(BlueprintKeys.Room.FORT))
                                .add(blueprints.getOrThrow(BlueprintKeys.Room.POTION_LAB))
                                .add(blueprints.getOrThrow(BlueprintKeys.Room.PRISON), 4)
                                .add(blueprints.getOrThrow(BlueprintKeys.Room.SARCOPHAGUS))
                                .add(blueprints.getOrThrow(BlueprintKeys.Room.SEWER))
                                .add(blueprints.getOrThrow(BlueprintKeys.Room.SPIDER))
                                .add(blueprints.getOrThrow(BlueprintKeys.Room.STORAGE)))
                        .lowerStaircase(new IRandom.Builder<Holder<Blueprint>>()
                                .add(blueprints.getOrThrow(BlueprintKeys.Room.STAIRCASE_LOWER)))
                        .upperStaircase(new IRandom.Builder<Holder<Blueprint>>()
                                .add(blueprints.getOrThrow(BlueprintKeys.Room.STAIRCASE_UPPER)))
                        .cluster(new IRandom.Builder<ClusterNodeSettings>()
                                .add(new ClusterNodeSettings(
                                        3,
                                        6,
                                        1.0f,
                                        IRandom.<Holder<Blueprint>>builder()
                                                .add(blueprints.getOrThrow(BlueprintKeys.Room.CRYPT_TURN))
                                                .add(blueprints.getOrThrow(BlueprintKeys.Room.CRYPT_CROSSING))
                                                .build(),
                                        IRandom.<Holder<Blueprint>>builder()
                                                .add(blueprints.getOrThrow(BlueprintKeys.Room.CRYPT_TURN))
                                                .add(blueprints.getOrThrow(BlueprintKeys.Room.CRYPT_CROSSING))
                                                .build()
                                )))
                        .build())
                        .corridorStyles(new IRandom.Builder<CorridorStyle>()
                                .add(CorridorStyle.builder()
                                        .shuffleStart(true)
                                        .segment(CorridorStyle.Segment.builder()
                                                .variants(IRandom.<Holder<Blueprint>>builder()
                                                        .setPools(blueprintPools.getOrThrow(BlueprintPoolTags.CORRIDOR_SEGMENT_BASE_LEVEL_0))
                                                        .build())
                                                .sideSegments(IRandom.<Holder<Blueprint>>builder()
                                                        .setPools(blueprintPools.getOrThrow(BlueprintPoolTags.CORRIDOR_SIDE_LEVEL_0))
                                                        .build())
                                                .visibleEntrances(IRandom.<Holder<Blueprint>>builder()
                                                        .setPools(blueprintPools.getOrThrow(BlueprintPoolTags.CORRIDOR_SIDE_ENTRANCE_VISIBLE_LEVEL_0))
                                                        .build())
                                                .hiddenEntrances(IRandom.<Holder<Blueprint>>builder()
                                                        .setPools(blueprintPools.getOrThrow(BlueprintPoolTags.CORRIDOR_SIDE_ENTRANCE_HIDDEN_LEVEL_0))
                                                        .build()))
                                        .segment(CorridorStyle.Segment.builder()
                                                .variants(IRandom.<Holder<Blueprint>>builder()
                                                        .setPools(blueprintPools.getOrThrow(BlueprintPoolTags.CORRIDOR_SEGMENT_ARCH_LEVEL_0))
                                                        .build()))
                                        .build()))
                .specialRoom(new SpecialRoom(
                        new IRandom.Builder<Holder<Blueprint>>()
                                .add(blueprints.getOrThrow(BlueprintKeys.Room.POOL))
                                .build(),
                        new Constant(4),
                        new Constant(1)
                ))
                .secretRoom(new SecretRoom.Builder()
                        .variants(new IRandom.Builder<Holder<Blueprint>>()
                                .add(blueprints.getOrThrow(BlueprintKeys.Room.SMITHY))
                                .build())
                        .amount(new Constant(1))
                        .visibleEntrance(true)
                )
                .secretRoom(new SecretRoom.Builder()
                        .variants(new IRandom.Builder<Holder<Blueprint>>()
                                .add(blueprints.getOrThrow(BlueprintKeys.Room.BEDROOM))
                                .build())
                        .amount(new Constant(1))
                        .visibleEntrance(true)
                )
                .spawnerTypes(new IRandom.Builder<Holder<SpawnerType>>()
                        .setPools(spawnerTypePools.getOrThrow(SpawnerTypePoolTags.LEVEL_O)))
                .lootTable(ChestLootTableKeys.LEVEL_0)
                .build());
    }
}
