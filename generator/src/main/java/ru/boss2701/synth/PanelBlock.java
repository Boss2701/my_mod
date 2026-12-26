package ru.boss2701.synth;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CopperBulbBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Настенный электрощиток: включённый подаёт питание всем механизмам в радиусе 10 блоков. */
public class PanelBlock extends Block {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty ON = BooleanProperty.create("on");
    private static final int RADIUS = 10;
    /** включённые щитки; заполняется заново после перезахода в мир */
    static final Set<GlobalPos> ACTIVE = new HashSet<>();

    public PanelBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(ON, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ON);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction face = context.getClickedFace();
        if (face.getAxis().isVertical()) {
            return null;
        }
        BlockState state = defaultBlockState().setValue(FACING, face);
        return hasWall(state, context.getLevel(), context.getClickedPos()) ? state : null;
    }

    private static boolean hasWall(BlockState state, Level level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        BlockPos wall = pos.relative(facing.getOpposite());
        return level.getBlockState(wall).isFaceSturdy(level, wall, facing);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case SOUTH -> Block.box(0, 0, 0, 16, 16, 6);
            case WEST -> Block.box(10, 0, 0, 16, 16, 16);
            case EAST -> Block.box(0, 0, 0, 6, 16, 16);
            default -> Block.box(0, 0, 10, 16, 16, 16);
        };
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block,
                                   Orientation orientation, boolean movedByPiston) {
        if (!level.isClientSide() && !hasWall(state, level, pos)) {
            level.destroyBlock(pos, true);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (!(level instanceof ServerLevel server)) {
            return InteractionResult.SUCCESS;
        }
        boolean on = !state.getValue(ON);
        level.setBlock(pos, state.setValue(ON, on), Block.UPDATE_ALL);
        level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.8F, on ? 0.8F : 0.6F);
        Component message = Component.translatable(on ? "message.synth.power_on" : "message.synth.power_off");
        for (ServerPlayer other : server.players()) {
            if (other.blockPosition().closerThan(pos, 32)) {
                other.sendOverlayMessage(message);
            }
        }
        if (on) {
            power(server, pos);
            server.scheduleTick(pos, this, 20);
        } else {
            ACTIVE.remove(GlobalPos.of(server.dimension(), pos.immutable()));
            for (BlockPos other : area(pos)) {
                if (server.getBlockState(other).is(SynthMod.FIELD.get()) && !covered(server, other)) {
                    server.removeBlock(other, false);
                }
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(ON)) {
            power(level, pos);
            level.scheduleTick(pos, this, 20);
        }
    }

    private static Iterable<BlockPos> area(BlockPos center) {
        return BlockPos.betweenClosed(center.offset(-RADIUS, -RADIUS, -RADIUS), center.offset(RADIUS, RADIUS, RADIUS));
    }

    /** Есть ли включённый щиток, который достаёт до этой точки. */
    static boolean covered(ServerLevel level, BlockPos pos) {
        for (GlobalPos panel : ACTIVE) {
            if (panel.dimension() == level.dimension() && panel.pos().distSqr(pos) <= (RADIUS + 1) * (RADIUS + 1)) {
                BlockState state = level.getBlockState(panel.pos());
                if (state.is(SynthMod.PANEL.get()) && state.getValue(ON)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isMechanism(Block block) {
        return block instanceof RedstoneLampBlock || block instanceof CopperBulbBlock
                || block instanceof PistonBaseBlock || block instanceof DoorBlock
                || block instanceof TrapDoorBlock || block instanceof FenceGateBlock
                || block instanceof DispenserBlock || block instanceof NoteBlock
                || block instanceof RedStoneWireBlock || block instanceof PoweredRailBlock;
    }

    /** Ставит рядом с каждым механизмом невидимый источник сигнала. */
    private static void power(ServerLevel level, BlockPos center) {
        ACTIVE.add(GlobalPos.of(level.dimension(), center.immutable()));
        for (BlockPos pos : area(center)) {
            if (pos.distSqr(center) > RADIUS * RADIUS || !isMechanism(level.getBlockState(pos).getBlock())) {
                continue;
            }
            BlockPos free = null;
            boolean powered = false;
            for (Direction side : new Direction[] {Direction.DOWN, Direction.NORTH, Direction.SOUTH,
                    Direction.WEST, Direction.EAST, Direction.UP}) {
                BlockPos next = pos.relative(side);
                BlockState state = level.getBlockState(next);
                if (state.is(SynthMod.FIELD.get())) {
                    powered = true;
                    break;
                }
                if (free == null && state.isAir()) {
                    free = next.immutable();
                }
            }
            if (!powered && free != null) {
                level.setBlock(free, SynthMod.FIELD.get().defaultBlockState(), Block.UPDATE_ALL);
            }
        }
    }
}
