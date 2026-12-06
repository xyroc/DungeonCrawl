package xiroc.dungeoncrawl.data.pool.block;

import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import xiroc.dungeoncrawl.util.random.IRandom;

public interface BlockPools {
    static void generate(BootstrapContext<IRandom<BlockState>> context) {
        context.register(BlockPoolKeys.FARMLAND_CROPS, IRandom.<BlockState>builder()
                .add(Blocks.WHEAT.defaultBlockState())
                .add(Blocks.CARROTS.defaultBlockState())
                .add(Blocks.POTATOES.defaultBlockState())
                .add(Blocks.BEETROOTS.defaultBlockState())
                .build());

        context.register(BlockPoolKeys.PODZOL_FLOWERS, IRandom.<BlockState>builder()
                .add(Blocks.ROSE_BUSH.defaultBlockState(), 2)
                .add(Blocks.LILAC.defaultBlockState(), 2)
                .add(Blocks.PEONY.defaultBlockState(), 2)
                .add(Blocks.DANDELION.defaultBlockState())
                .add(Blocks.OXEYE_DAISY.defaultBlockState())
                .add(Blocks.RED_TULIP.defaultBlockState())
                .add(Blocks.ORANGE_TULIP.defaultBlockState())
                .add(Blocks.WHITE_TULIP.defaultBlockState())
                .add(Blocks.PINK_TULIP.defaultBlockState())
                .add(Blocks.POPPY.defaultBlockState())
                .add(Blocks.CORNFLOWER.defaultBlockState())
                .add(Blocks.LILY_OF_THE_VALLEY.defaultBlockState())
                .add(Blocks.AZURE_BLUET.defaultBlockState())
                .add(Blocks.ALLIUM.defaultBlockState())
                .add(Blocks.DEAD_BUSH.defaultBlockState(), 4)
                .build());
    }
}
