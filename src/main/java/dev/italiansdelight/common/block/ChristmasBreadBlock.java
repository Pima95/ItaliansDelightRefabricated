package dev.italiansdelight.common.block;

import dev.italiansdelight.common.registry.ModItems;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Shared four-portion Christmas bread, with per-stage geometry and server-side cutting. */
public final class ChristmasBreadBlock extends Block {
public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final IntegerProperty BITES = IntegerProperty.create("bites", 0, 3);
    private static final TagKey<Item> KNIVES =
            TagKey.create(Registries.ITEM, ResourceLocation.parse("c:tools/knife"));
    private static final int[][] PANETTONE = {
        {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
        {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
        {0, 0, 0, 0, 0, 7, 7, 7, 7, 7, 7, 0, 0, 0, 0, 0},
        {0, 0, 0, 0, 7, 8, 8, 8, 8, 8, 8, 7, 0, 0, 0, 0},
        {0, 0, 0, 7, 8, 8, 9, 9, 9, 9, 8, 8, 7, 0, 0, 0},
        {0, 0, 7, 8, 8, 9, 9, 10, 10, 9, 9, 8, 8, 7, 0, 0},
        {0, 0, 7, 8, 9, 9, 10, 10, 10, 10, 9, 9, 8, 7, 0, 0},
        {0, 0, 7, 8, 9, 10, 10, 10, 10, 10, 10, 9, 8, 7, 0, 0},
        {0, 0, 7, 8, 9, 10, 10, 10, 10, 10, 10, 9, 8, 7, 0, 0},
        {0, 0, 7, 8, 9, 9, 10, 10, 10, 10, 9, 9, 8, 7, 0, 0},
        {0, 0, 7, 8, 8, 9, 9, 10, 10, 9, 9, 8, 8, 7, 0, 0},
        {0, 0, 0, 7, 8, 8, 9, 9, 9, 9, 8, 8, 7, 0, 0, 0},
        {0, 0, 0, 0, 7, 8, 8, 8, 8, 8, 8, 7, 0, 0, 0, 0},
        {0, 0, 0, 0, 0, 7, 7, 7, 7, 7, 7, 0, 0, 0, 0, 0},
        {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
        {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}
    };
    private static final int[][] PANDORO = {
        {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
        {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
        {0, 0, 0, 0, 8, 8, 8, 8, 8, 8, 8, 8, 0, 0, 0, 0},
        {0, 0, 0, 0, 8, 8, 8, 8, 8, 8, 8, 8, 0, 0, 0, 0},
        {0, 0, 8, 8, 11, 11, 11, 11, 11, 11, 11, 11, 8, 8, 0, 0},
        {0, 0, 8, 8, 11, 11, 11, 11, 11, 11, 11, 11, 8, 8, 0, 0},
        {0, 0, 8, 8, 11, 11, 13, 13, 13, 13, 11, 11, 8, 8, 0, 0},
        {0, 0, 8, 8, 11, 11, 13, 13, 13, 13, 11, 11, 8, 8, 0, 0},
        {0, 0, 8, 8, 11, 11, 13, 13, 13, 13, 11, 11, 8, 8, 0, 0},
        {0, 0, 8, 8, 11, 11, 13, 13, 13, 13, 11, 11, 8, 8, 0, 0},
        {0, 0, 8, 8, 11, 11, 11, 11, 11, 11, 11, 11, 8, 8, 0, 0},
        {0, 0, 8, 8, 11, 11, 11, 11, 11, 11, 11, 11, 8, 8, 0, 0},
        {0, 0, 0, 0, 8, 8, 8, 8, 8, 8, 8, 8, 0, 0, 0, 0},
        {0, 0, 0, 0, 8, 8, 8, 8, 8, 8, 8, 8, 0, 0, 0, 0},
        {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
        {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}
    };
    private static final int[][] CIAMBELLONE = {
        {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
        {0, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 0},
        {0, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 0},
        {0, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 0},
        {0, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 0},
        {0, 8, 8, 8, 8, 0, 0, 0, 0, 0, 0, 8, 8, 8, 8, 0},
        {0, 8, 8, 8, 8, 0, 0, 0, 0, 0, 0, 8, 8, 8, 8, 0},
        {0, 8, 8, 8, 8, 0, 0, 0, 0, 0, 0, 8, 8, 8, 8, 0},
        {0, 8, 8, 8, 8, 0, 0, 0, 0, 0, 0, 8, 8, 8, 8, 0},
        {0, 8, 8, 8, 8, 0, 0, 0, 0, 0, 0, 8, 8, 8, 8, 0},
        {0, 8, 8, 8, 8, 0, 0, 0, 0, 0, 0, 8, 8, 8, 8, 0},
        {0, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 0},
        {0, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 0},
        {0, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 0},
        {0, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 0},
        {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}
    };
    public enum Variant { PANETTONE, PANDORO, CIAMBELLONE }
    private final Variant variant;
    private final VoxelShape[][] shapes;

    public ChristmasBreadBlock(Properties properties, boolean pandoro) {
        this(properties, pandoro ? Variant.PANDORO : Variant.PANETTONE);
    }

    public ChristmasBreadBlock(Properties properties, Variant variant) {
        super(properties);
        this.variant = variant;
        this.shapes = buildShapes(switch (variant) {
            case PANETTONE -> PANETTONE;
            case PANDORO -> PANDORO;
            case CIAMBELLONE -> CIAMBELLONE;
        });
        registerDefaultState(stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(BITES, 0));
    }
@Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING, BITES);
    }

    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }

    // Selection shape follows the exact same grid as the resource models.
    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos,
                                            CollisionContext context) {
        if (shapes == null) return super.getShape(state, level, pos, context);
        return shapes[state.getValue(BITES)][state.getValue(FACING).get2DDataValue()];
    }

    private static VoxelShape[][] buildShapes(int[][] heights) {
        VoxelShape[][] shapes = new VoxelShape[4][4];
        for (int bites = 0; bites < 4; bites++) {
            for (Direction facing : new Direction[] {Direction.SOUTH, Direction.WEST, Direction.NORTH, Direction.EAST}) {
                VoxelShape result = Shapes.empty();
                for (int z = 0; z < 16; z++) for (int x = 0; x < 16; x++) {
                    int q = (z >= 8 ? 2 : 0) + (x >= 8 ? 1 : 0);
                    boolean keep = switch (bites) {
                        case 0 -> true;
                        case 1 -> q != 3;
                        case 2 -> q < 2;
                        default -> q == 1;
                    };
                    int h = heights[z][x];
                    if (!keep || h == 0) continue;
                    int x1 = x, z1 = z, x2 = x + 1, z2 = z + 1;
                    VoxelShape part = switch (facing) {
                        case EAST -> Block.box(16 - z2, 0, x1, 16 - z1, h, x2);
                        case SOUTH -> Block.box(16 - x2, 0, 16 - z2, 16 - x1, h, 16 - z1);
                        case WEST -> Block.box(z1, 0, 16 - x2, z2, h, 16 - x1);
                        default -> Block.box(x1, 0, z1, x2, h, z2);
                    };
                    result = Shapes.or(result, part);
                }
                shapes[bites][facing.get2DDataValue()] = result.optimize();
            }
        }
        return shapes;
    }

    private Item slice() {
        return switch (variant) {
            case PANETTONE -> ModItems.PANETTONE_SLICE;
            case PANDORO -> ModItems.PANDORO_SLICE;
            case CIAMBELLONE -> ModItems.CIAMBELLONE_SLICE;
        };
    }

    @Override protected net.minecraft.world.ItemInteractionResult useItemOn(
            ItemStack held, BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        InteractionResult result = interactWithItem(held, state, level, pos, player, hand, hit);
        if (result == InteractionResult.PASS) return net.minecraft.world.ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (result == InteractionResult.FAIL) return net.minecraft.world.ItemInteractionResult.FAIL;
        return net.minecraft.world.ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    private InteractionResult interactWithItem(
            ItemStack held, BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        if (!held.is(KNIVES)) return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;

        // Remove before spawning the item: one quarter is consumed atomically.
        int bites = state.getValue(BITES);
        boolean success = bites == 3
                ? level.removeBlock(pos, false)
                : level.setBlock(pos, state.setValue(BITES, bites + 1), Block.UPDATE_ALL);
        if (!success) return InteractionResult.FAIL;
        Block.popResource(level, pos.above(), new ItemStack(slice()));
        level.playSound(null, pos, SoundEvents.WOOL_BREAK, SoundSource.BLOCKS, 0.75f, 1.05f);
        return InteractionResult.SUCCESS;
    }

    @Override protected InteractionResult useWithoutItem(
            BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty() || !player.getFoodData().needsFood())
            return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;

        int bites = state.getValue(BITES);
        boolean success = bites == 3
                ? level.removeBlock(pos, false)
                : level.setBlock(pos, state.setValue(BITES, bites + 1), Block.UPDATE_ALL);
        if (!success) return InteractionResult.FAIL;
        // Same nutrition and saturation as the portable slice.
        player.getFoodData().eat(4, 0.5f);
        level.playSound(null, pos, SoundEvents.GENERIC_EAT, SoundSource.PLAYERS, 0.8f, 1f);
        return InteractionResult.SUCCESS;
    }

    @Override protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP);
    }

    @Override protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (direction == Direction.DOWN && !canSurvive(state, level, pos)) {
            // Scheduled breaking invokes getDrops: no lost or doubled servings.
            level.scheduleTick(pos, this, 1);
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!canSurvive(state, level, pos)) level.destroyBlock(pos, true);
    }

    @Override protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        int remaining = 4 - state.getValue(BITES);
        // Never return a WHOLE cake after any part has been eaten/cut.
        if (remaining == 4) return List.of(new ItemStack(this));
        return List.of(new ItemStack(slice(), remaining));
    }
}
