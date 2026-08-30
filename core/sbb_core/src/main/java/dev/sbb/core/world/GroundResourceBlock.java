package dev.sbb.core.world;

import dev.sbb.core.SbbCore;
import dev.sbb.core.advancement.SbbMilestones;
import dev.sbb.core.item.ItemTransfer;
import dev.sbb.core.state.Milestone;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A small, non-colliding world resource that can be picked up empty-handed or broken for loot. */
public final class GroundResourceBlock extends Block {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    public enum Profile {
        PEBBLES(Shapes.or(box(2, 0, 3, 7, 2, 8), box(8, 0, 7, 14, 3, 13), box(5, 0, 11, 9, 2, 15))),
        FLINT(Shapes.or(box(3, 0, 4, 12, 1, 10), box(8, 0, 8, 14, 2, 14))),
        BRANCH(box(1, 0, 7, 15, 2, 9)),
        TUFT(box(3, 0, 3, 13, 9, 13)),
        LUMP(Shapes.or(box(3, 0, 4, 10, 3, 11), box(8, 0, 7, 14, 2, 14)));

        private final VoxelShape[] shapes;

        Profile(VoxelShape shape) {
            this.shapes = new VoxelShape[4];
            this.shapes[0] = shape;
            for (int index = 1; index < this.shapes.length; index++) {
                this.shapes[index] = rotateClockwise(this.shapes[index - 1]);
            }
        }

        VoxelShape shapeFor(Direction facing) {
            return switch (facing) {
                case NORTH -> shapes[0];
                case EAST -> shapes[1];
                case SOUTH -> shapes[2];
                case WEST -> shapes[3];
                default -> throw new IllegalArgumentException("ground resource facing must be horizontal");
            };
        }
    }

    private final ResourceLocation pickupItem;
    private final int pickupCount;
    @Nullable
    private final ResourceLocation secondaryPickupItem;
    private final int secondaryPickupCount;
    private final Profile profile;
    private final Milestone pickupMilestone;

    public GroundResourceBlock(Properties properties, ResourceLocation pickupItem, int pickupCount, Profile profile,
                               Milestone pickupMilestone) {
        this(properties, pickupItem, pickupCount, null, 0, profile, pickupMilestone);
    }

    public GroundResourceBlock(Properties properties, ResourceLocation pickupItem, int pickupCount,
                               @Nullable ResourceLocation secondaryPickupItem, int secondaryPickupCount,
                               Profile profile, Milestone pickupMilestone) {
        super(properties);
        if (pickupCount < 1) throw new IllegalArgumentException("ground resource pickup count must be positive");
        if ((secondaryPickupItem == null) != (secondaryPickupCount == 0)) {
            throw new IllegalArgumentException("secondary ground resource pickup requires both an item and a positive count");
        }
        this.pickupItem = pickupItem;
        this.pickupCount = pickupCount;
        this.secondaryPickupItem = secondaryPickupItem;
        this.secondaryPickupCount = secondaryPickupCount;
        this.profile = profile;
        this.pickupMilestone = pickupMilestone;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return profile.shapeFor(state.getValue(FACING));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos belowPos = pos.below();
        BlockState below = level.getBlockState(belowPos);
        return below.is(Blocks.SNOW) || below.isFaceSturdy(level, belowPos, Direction.UP);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                     LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return direction == Direction.DOWN && !state.canSurvive(level, pos)
                ? Blocks.AIR.defaultBlockState()
                : super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hitResult) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        Item item = BuiltInRegistries.ITEM.getOptional(pickupItem).orElse(Items.AIR);
        if (item == Items.AIR) {
            SbbCore.LOGGER.error("Ground resource {} has missing pickup item {}", BuiltInRegistries.BLOCK.getKey(this), pickupItem);
            return InteractionResult.FAIL;
        }
        Item secondaryItem = secondaryPickupItem == null ? Items.AIR
                : BuiltInRegistries.ITEM.getOptional(secondaryPickupItem).orElse(Items.AIR);
        if (secondaryPickupItem != null && secondaryItem == Items.AIR) {
            SbbCore.LOGGER.error("Ground resource {} has missing secondary pickup item {}",
                    BuiltInRegistries.BLOCK.getKey(this), secondaryPickupItem);
            return InteractionResult.FAIL;
        }
        ItemTransfer.giveOrDrop(player, new ItemStack(item, pickupCount));
        if (secondaryItem != Items.AIR) {
            ItemTransfer.giveOrDrop(player, new ItemStack(secondaryItem, secondaryPickupCount));
        }
        level.removeBlock(pos, false);
        level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.25F, 1.35F);
        if (player instanceof ServerPlayer serverPlayer) {
            SbbMilestones.complete(serverPlayer.server, Milestone.READ_THE_LAND, serverPlayer);
            if (pickupMilestone != Milestone.READ_THE_LAND) {
                SbbMilestones.complete(serverPlayer.server, pickupMilestone, serverPlayer);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state,
                              @Nullable BlockEntity blockEntity, ItemStack tool) {
        super.playerDestroy(level, player, pos, state, blockEntity, tool);
        if (player instanceof ServerPlayer serverPlayer) {
            SbbMilestones.complete(serverPlayer.server, Milestone.READ_THE_LAND, serverPlayer);
            if (pickupMilestone != Milestone.READ_THE_LAND) {
                SbbMilestones.complete(serverPlayer.server, pickupMilestone, serverPlayer);
            }
        }
    }

    private static VoxelShape rotateClockwise(VoxelShape shape) {
        VoxelShape rotated = Shapes.empty();
        for (AABB box : shape.toAabbs()) {
            rotated = Shapes.or(rotated, Shapes.create(
                    1.0D - box.maxZ, box.minY, box.minX,
                    1.0D - box.minZ, box.maxY, box.maxX));
        }
        return rotated.optimize();
    }
}
