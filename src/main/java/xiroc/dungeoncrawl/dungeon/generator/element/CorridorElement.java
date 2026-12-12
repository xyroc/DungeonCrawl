package xiroc.dungeoncrawl.dungeon.generator.element;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import org.jetbrains.annotations.Nullable;
import xiroc.dungeoncrawl.DungeonCrawl;
import xiroc.dungeoncrawl.dungeon.blueprint.Blueprint;
import xiroc.dungeoncrawl.dungeon.blueprint.anchor.Anchor;
import xiroc.dungeoncrawl.dungeon.blueprint.anchor.BuiltinAnchorTypes;
import xiroc.dungeoncrawl.dungeon.component.BlueprintComponent;
import xiroc.dungeoncrawl.dungeon.component.CuboidComponent;
import xiroc.dungeoncrawl.dungeon.component.DungeonComponent;
import xiroc.dungeoncrawl.dungeon.component.TunnelComponent;
import xiroc.dungeoncrawl.dungeon.generator.level.GeneratorContext;
import xiroc.dungeoncrawl.dungeon.generator.level.LevelGenerator;
import xiroc.dungeoncrawl.dungeon.piece.BlueprintPiece;
import xiroc.dungeoncrawl.dungeon.piece.DungeonPiece;
import xiroc.dungeoncrawl.dungeon.theme.PrimaryTheme;
import xiroc.dungeoncrawl.dungeon.theme.SecondaryTheme;
import xiroc.dungeoncrawl.dungeon.type.SecretRoom;
import xiroc.dungeoncrawl.dungeon.type.level.CorridorStyle;
import xiroc.dungeoncrawl.util.CoordinateSpace;
import xiroc.dungeoncrawl.util.bounds.Bounded;
import xiroc.dungeoncrawl.util.bounds.BoundingBoxBuilder;
import xiroc.dungeoncrawl.util.random.IRandom;
import xiroc.dungeoncrawl.worldgen.DungeonWorldGenContext;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class CorridorElement extends DungeonElement {
    private final GeneratorContext context;
    private final Direction direction;
    private final BlockPos start;
    private final CorridorStyle style;

    private final List<Fragment> fragments;
    private final List<DungeonComponent> additionalComponents;

    public CorridorElement(GeneratorContext context, BlockPos start, Direction direction, BoundingBox boundingBox) {
        super(boundingBox);
        this.context = context;
        this.start = start;
        this.direction = direction;
        this.style = context.levelGenerator().levelType.corridorStyles().roll(context.levelGenerator().random);
        this.fragments = new ArrayList<>();
        this.additionalComponents = new ArrayList<>();
        fragment();
    }

    public int length() {
        return direction.getAxis() == Direction.Axis.X ? boundingBox.getXSpan() : boundingBox.getZSpan();
    }

    private int lengthInCorridorDirection(Bounded bounded) {
        return this.direction.getAxis() == Direction.Axis.X ? bounded.xSpan() : bounded.zSpan();
    }

    private record PreliminaryFragment(Holder<Blueprint> blueprint, BlockPos.MutableBlockPos position, Rotation rotation, CorridorStyle.Segment segment) {
    }

    private void fragment() {
        final int segmentCount = style.segments().size();

        if (segmentCount == 0) {
            return;
        }

        final LevelGenerator levelGenerator = context.levelGenerator();
        final List<PreliminaryFragment> preliminaryFragments = new ArrayList<>();
        final BlockPos.MutableBlockPos cursor = start.mutable();

        int currentSegment = 0;
        if (style.shuffleStart()) {
            currentSegment = levelGenerator.random.nextInt(segmentCount);
        }
        int totalSegmentLength = 0;
        int remainingDistance = length();
        while (remainingDistance > 0) {
            final CorridorStyle.Segment segment = style.segments().get(currentSegment);
            final Holder<Blueprint> base = segment.variants().roll(levelGenerator.random);
            final Blueprint baseBlueprint = base.value();

            final Anchor attachmentPoint = new Anchor(cursor.relative(direction.getOpposite()), direction);
            final List<Anchor> corridorAnchors = baseBlueprint.anchors().get(BuiltinAnchorTypes.CORRIDOR);

            boolean placementFailed = false;

            if (corridorAnchors == null || corridorAnchors.isEmpty()) {
                DungeonCrawl.LOGGER.warn("Corridor segment blueprint {} does not have any anchors of the type {} and can therefore not generate.", base.getKey(),
                        BuiltinAnchorTypes.CORRIDOR);
                placementFailed = true;
            }

            int segmentLength = 0;

            if (!placementFailed) {
                final Anchor corridorAnchor = corridorAnchors.get(context.levelGenerator().random.nextInt(corridorAnchors.size()));
                final var placement = corridorAnchor.latchOnto(attachmentPoint, baseBlueprint);
                final BoundingBoxBuilder bounds = baseBlueprint.boundingBox(placement.getSecond()).move(placement.getFirst());
                if (!bounds.encapsulatedBy(this.boundingBox)) {
                    placementFailed = true;
                } else {
                    segmentLength = lengthInCorridorDirection(bounds);
                    if (segmentLength > remainingDistance) {
                        placementFailed = true;
                    } else {
                        preliminaryFragments.add(new PreliminaryFragment(base, placement.getFirst(), placement.getSecond(), segment));
                    }
                }
            }

            if (placementFailed) {
                break;
            }
            cursor.move(direction, segmentLength);

            remainingDistance -= segmentLength;
            totalSegmentLength += segmentLength;
            currentSegment = (currentSegment + 1) % segmentCount;
        }

        int offset = (length() - totalSegmentLength) / 2;

        if (offset > 0) {
            additionalComponents.add(new TunnelComponent(start, direction, offset, 5, 2));
        }
        int remainingLength = length() - totalSegmentLength - offset;
        if (remainingLength > 0) {
            additionalComponents.add(new TunnelComponent(start.relative(direction, totalSegmentLength + offset), direction, remainingLength, 5, 2));
        }

        for (PreliminaryFragment preliminaryFragment : preliminaryFragments) {
            preliminaryFragment.position.move(this.direction, offset);
            BlueprintPiece piece = levelGenerator.assemblePiece(preliminaryFragment.blueprint, preliminaryFragment.position, preliminaryFragment.rotation, start.getY());
            if (piece != null) {
                fragments.add(new Fragment(piece, preliminaryFragment.segment));
            } else {
                int length = lengthInCorridorDirection(preliminaryFragment.blueprint.value()
                        .boundingBox(preliminaryFragment.rotation)
                        .move(preliminaryFragment.position));
                additionalComponents.add(new TunnelComponent(preliminaryFragment.position, direction, length, 5, 2));
            }
        }
    }

    private void addSideSegments() {
        final LevelGenerator levelGenerator = context.levelGenerator();
        for (Fragment fragment : this.fragments) {
            final IRandom<Holder<Blueprint>> sideSegmentVariants = fragment.segment.sideSegments();
            if (sideSegmentVariants == null) {
                continue;
            }

            final Blueprint mainSegment = fragment.piece.base.blueprint().value();
            final CoordinateSpace coordinateSpace = mainSegment.coordinateSpace(fragment.piece.base.position());

            for (Anchor juncture : fragment.unusedJunctures) {
                final Anchor attachmentPoint = coordinateSpace.rotateAndTranslateToOrigin(juncture, fragment.piece.base.rotation());
                if (attachmentPoint.direction().getAxis() != this.direction.getClockWise().getAxis()) {
                    // Side segments must be horizontal and perpendicular to the corridor's direction.
                    continue;
                }
                final BlueprintComponent sideSegment = createSideSegment(sideSegmentVariants.roll(levelGenerator.random), attachmentPoint);

                if (sideSegment != null) {
                    fragment.piece.addComponent(sideSegment);
                    sideSegment.blueprint().value().populateFeatures(levelGenerator, sideSegment.position(), sideSegment.rotation(), fragment.piece::addComponent);
                } else {
                    // Side segment could not be placed, close the side off with a wall
                    final BlockPos wallPlacement = attachmentPoint.position().relative(attachmentPoint.direction()).above();
                    final BoundingBoxBuilder mainSegmentBounds = fragment.piece.base.boundingBox();
                    switch (attachmentPoint.direction().getAxis()) {
                        case X -> {
                            final CuboidComponent wall = new CuboidComponent(new BoundingBox(
                                    wallPlacement.getX(),
                                    wallPlacement.getY(),
                                    mainSegmentBounds.minZ,
                                    wallPlacement.getX(),
                                    mainSegmentBounds.maxY - 1,
                                    mainSegmentBounds.maxZ
                            ));
                            fragment.piece.addComponent(wall);
                        }
                        case Z -> {
                            final CuboidComponent wall = new CuboidComponent(new BoundingBox(
                                    mainSegmentBounds.minX,
                                    wallPlacement.getY(),
                                    wallPlacement.getZ(),
                                    mainSegmentBounds.maxX,
                                    mainSegmentBounds.maxY - 1,
                                    wallPlacement.getZ()
                            ));
                            fragment.piece.addComponent(wall);
                        }
                    }
                }
            }
            fragment.unusedJunctures.clear();
            fragment.piece.updateBoundingBox();
        }
    }

    @Nullable
    private BlueprintComponent createSideSegment(Holder<Blueprint> segment, Anchor attachmentPoint) {
        final List<Anchor> junctures = segment.value().anchors().get(BuiltinAnchorTypes.JUNCTURE);
        if (junctures == null || junctures.isEmpty()) {
            return null;
        }

        final LevelGenerator levelGenerator = context.levelGenerator();

        for (int attempt = 0; attempt < junctures.size(); ++attempt) {
            final int chosenJuncture = levelGenerator.random.nextInt(junctures.size());
            final Anchor juncture = junctures.get(chosenJuncture);
            final var placement = juncture.latchOnto(attachmentPoint, segment.value());
            final BlueprintComponent segmentComponent = new BlueprintComponent(segment, placement.getFirst(), placement.getSecond());

            if (context.dungeonPlan().anyMatch(segmentComponent.boundingBox(), element -> element != this)) {
                // Collision with another element.
                continue;
            }

            return segmentComponent;
        }

        return null;
    }

    public boolean attachSecretRoomWithEntrance(SecretRoom room) {
        final RandomSource random = context.levelGenerator().random;
        for (int fragmentAttempt = 0; fragmentAttempt < fragments.size(); fragmentAttempt++) {
            final Fragment fragment = fragments.get(random.nextInt(fragments.size()));
            final List<Anchor> junctures = fragment.unusedJunctures;
            final CoordinateSpace coordinateSpace = fragment.piece.base.blueprint().value().coordinateSpace(fragment.piece.base.position());
            final IRandom<Holder<Blueprint>> entranceVariants = room.visibleEntrance() ? fragment.segment.visibleEntrances() : fragment.segment.hiddenEntrances();
            if (entranceVariants == null) {
                continue;
            }

            for (int junctureAttempt = 0; junctureAttempt < junctures.size(); junctureAttempt++) {
                final int chosenJuncture = random.nextInt(junctures.size());
                final Anchor juncture = junctures.get(chosenJuncture);
                final Anchor attachmentPoint = coordinateSpace.rotateAndTranslateToOrigin(juncture, fragment.piece.base.rotation());

                final BlueprintComponent entranceSegment = attachSecretRoomWithEntrance(room, attachmentPoint, entranceVariants);
                if (entranceSegment != null) {
                    fragment.piece.addComponent(entranceSegment);
                    junctures.remove(chosenJuncture);
                    return true;
                }
            }
        }
        return false;
    }

    @Nullable
    private BlueprintComponent attachSecretRoomWithEntrance(SecretRoom room, Anchor attachmentPoint, IRandom<Holder<Blueprint>> entranceVariants) {
        final LevelGenerator levelGenerator = context.levelGenerator();
        final Holder<Blueprint> entranceBlueprint = entranceVariants.roll(levelGenerator.random);

        final BlueprintComponent entranceSegment = createSideSegment(entranceBlueprint, attachmentPoint);
        if (entranceSegment == null) {
            return null;
        }

        final List<Anchor> entrances = entranceSegment.blueprint().value().anchors().get(BuiltinAnchorTypes.ENTRANCE);
        if (entrances == null || entrances.isEmpty()) {
            return null;
        }

        final CoordinateSpace coordinateSpace = entranceSegment.blueprint().value().coordinateSpace(entranceSegment.position());
        for (int entranceAttempt = 0; entranceAttempt < entrances.size(); entranceAttempt++) {
            final Anchor entrance = entrances.get(levelGenerator.random.nextInt(entrances.size()));
            final Anchor roomAttachmentPoint = coordinateSpace.rotateAndTranslateToOrigin(entrance, entranceSegment.rotation());

            if (attachSecretRoom(room, roomAttachmentPoint)) {
                return entranceSegment;
            }
        }

        return null;
    }

    private boolean attachSecretRoom(SecretRoom room, Anchor attachmentPoint) {
        final LevelGenerator levelGenerator = context.levelGenerator();
        final int entranceTunnelLength = 3 + levelGenerator.random.nextInt(5);

        final BlockPos tunnelStart = attachmentPoint.position().relative(attachmentPoint.direction());
        final DungeonComponent tunnelComponent = new TunnelComponent(tunnelStart, attachmentPoint.direction(), entranceTunnelLength, 4, 1);

        if (!context.dungeonPlan().isFree(tunnelComponent.boundingBox())) {
            return false;
        }

        final Anchor roomAttachmentPoint = new Anchor(tunnelStart.relative(attachmentPoint.direction(), entranceTunnelLength - 1), attachmentPoint.direction());
        final Holder<Blueprint> roomVariant = room.variants().roll(levelGenerator.random);
        final NodeElement node = NodeElement.attachRoom(context, roomAttachmentPoint, roomVariant, 0);

        if (node != null) {
            context.dungeonPlan().add(new ComponentElement(tunnelComponent, context));
            return true;
        }

        return false;
    }

    @Override
    public void createPieces(Consumer<StructurePiece> consumer) {
        addSideSegments();
        fragments.forEach(fragment -> consumer.accept(fragment.piece));

        if (!additionalComponents.isEmpty()) {
            final LevelGenerator levelGenerator = context.levelGenerator();
            final Holder<PrimaryTheme> primaryTheme = levelGenerator.primaryTheme;
            final Holder<SecondaryTheme> secondaryTheme = levelGenerator.secondaryTheme;
            final int stage = levelGenerator.stage;
            final DungeonWorldGenContext tunnelGenContext = new DungeonWorldGenContext(primaryTheme, secondaryTheme, start.getY() - 1, stage);
            consumer.accept(DungeonPiece.withComponents(additionalComponents, tunnelGenContext));
        }
    }

    private static class Fragment {
        public final BlueprintPiece piece;
        public final CorridorStyle.Segment segment;
        public final List<Anchor> unusedJunctures;

        public Fragment(BlueprintPiece piece, CorridorStyle.Segment segment) {
            this.piece = piece;
            this.segment = segment;
            var junctures = piece.base.blueprint().value().anchors().get(BuiltinAnchorTypes.JUNCTURE);
            this.unusedJunctures = junctures != null ? new ArrayList<>(junctures) : new ArrayList<>(0);
        }
    }
}
