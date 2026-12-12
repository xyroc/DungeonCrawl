package xiroc.dungeoncrawl.dungeon.generator.element;

import net.minecraft.world.level.levelgen.structure.StructurePiece;
import xiroc.dungeoncrawl.dungeon.component.DungeonComponent;
import xiroc.dungeoncrawl.dungeon.generator.level.GeneratorContext;
import xiroc.dungeoncrawl.dungeon.piece.DungeonPiece;
import xiroc.dungeoncrawl.worldgen.DungeonWorldGenContext;

import java.util.function.Consumer;

public class ComponentElement extends DungeonElement {
    private final DungeonComponent component;
    private final DungeonWorldGenContext worldGenContext;

    public ComponentElement(DungeonComponent component, GeneratorContext generatorContext) {
        super(component.boundingBox().create());
        this.component = component;
        this.worldGenContext = new DungeonWorldGenContext(
                generatorContext.levelGenerator().primaryTheme,
                generatorContext.levelGenerator().secondaryTheme,
                boundingBox.minY(),
                generatorContext.levelGenerator().stage
        );
    }

    @Override
    public void createPieces(Consumer<StructurePiece> consumer) {
        consumer.accept(new DungeonPiece(component, worldGenContext));
    }
}
