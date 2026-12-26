package ru.boss2701.synth;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;

/** Общая логика трёх частей установки. */
public abstract class PartBlock extends Block {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty ON = BooleanProperty.create("on");
    public static final BooleanProperty READY = BooleanProperty.create("ready");
    public static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, 40);
    public static final IntegerProperty TIME = IntegerProperty.create("time", 0, 120);

    /** 2 минуты */
    private static final int TOTAL_SECONDS = 120;
    private static final int IRON_AMOUNT = 15;

    protected PartBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    /** 0 - низ, 1 - середина, 2 - верх */
    protected abstract int part();

    private static Block blockOfPart(int part) {
        return part == 0 ? SynthMod.BASE.get() : part == 1 ? SynthMod.CORE.get() : SynthMod.TOP.get();
    }

    private boolean complete(Level level, BlockPos pos) {
        BlockPos base = pos.below(part());
        for (int i = 0; i < 3; i++) {
            if (!level.getBlockState(base.above(i)).is(blockOfPart(i))) {
                return false;
            }
        }
        return true;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block,
                                   Orientation orientation, boolean movedByPiston) {
        if (!level.isClientSide() && !complete(level, pos)) {
            // предмет выпадает только из нижней части
            level.destroyBlock(pos, true);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (part() != 1) {
            return InteractionResult.PASS;
        }
        Direction front = state.getValue(FACING);
        boolean lever = hit.getDirection() == front.getCounterClockWise();
        boolean output = hit.getDirection() == front.getClockWise();
        if (!lever && !output) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (!complete(level, pos)) {
            return InteractionResult.PASS;
        }
        if (lever) {
            toggle(level, pos, !state.getValue(ON));
        } else if (state.getValue(READY)) {
            level.setBlock(pos, state.setValue(READY, false), Block.UPDATE_CLIENTS);
            player.getInventory().placeItemBackInInventory(new ItemStack(Items.IRON_INGOT, IRON_AMOUNT));
            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 1.0F, 1.0F);
        } else {
            player.sendOverlayMessage(Component.translatable("message.synth.not_ready"));
        }
        return InteractionResult.SUCCESS;
    }

    /** Любое переключение рычага сбрасывает таймер и круг. */
    private void toggle(Level level, BlockPos pos, boolean on) {
        BlockState core = level.getBlockState(pos);
        BlockState top = level.getBlockState(pos.above());
        level.setBlock(pos, core.setValue(ON, on).setValue(READY, false).setValue(STAGE, 0), Block.UPDATE_CLIENTS);
        level.setBlock(pos.above(), top.setValue(ON, on).setValue(TIME, TOTAL_SECONDS), Block.UPDATE_CLIENTS);
        level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.6F, on ? 0.7F : 0.5F);
        if (on) {
            level.scheduleTick(pos, this, 20);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (part() != 1 || !state.getValue(ON) || !complete(level, pos)) {
            return;
        }
        BlockState top = level.getBlockState(pos.above());
        int left = top.getValue(TIME) - 1;
        if (left < 0) {
            return;
        }
        level.setBlock(pos.above(), top.setValue(TIME, left), Block.UPDATE_CLIENTS);
        level.setBlock(pos, state.setValue(STAGE, (TOTAL_SECONDS - left) * 40 / TOTAL_SECONDS)
                .setValue(READY, left == 0), Block.UPDATE_CLIENTS);
        if (left == 0) {
            level.playSound(null, pos, SoundEvents.PLAYER_LEVELUP, SoundSource.BLOCKS, 0.7F, 1.4F);
        } else {
            level.scheduleTick(pos, this, 20);
        }
    }

    public static final class Base extends PartBlock {
        public Base(BlockBehaviour.Properties properties) {
            super(properties);
            registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
        }

        @Override
        protected int part() {
            return 0;
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FACING);
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext context) {
            BlockPos pos = context.getClickedPos();
            Level level = context.getLevel();
            for (int i = 1; i < 3; i++) {
                if (level.isOutsideBuildHeight(pos.above(i)) || !level.getBlockState(pos.above(i)).canBeReplaced(context)) {
                    return null;
                }
            }
            return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
        }

        @Override
        public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
            Direction front = state.getValue(FACING);
            level.setBlock(pos.above(), SynthMod.CORE.get().defaultBlockState().setValue(FACING, front), Block.UPDATE_CLIENTS);
            level.setBlock(pos.above(2), SynthMod.TOP.get().defaultBlockState().setValue(FACING, front), Block.UPDATE_CLIENTS);
        }
    }

    public static final class Core extends PartBlock {
        public Core(BlockBehaviour.Properties properties) {
            super(properties);
            registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH)
                    .setValue(ON, false).setValue(READY, false).setValue(STAGE, 0));
        }

        @Override
        protected int part() {
            return 1;
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FACING, ON, READY, STAGE);
        }
    }

    public static final class Top extends PartBlock {
        public Top(BlockBehaviour.Properties properties) {
            super(properties);
            registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH)
                    .setValue(ON, false).setValue(TIME, TOTAL_SECONDS));
        }

        @Override
        protected int part() {
            return 2;
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FACING, ON, TIME);
        }
    }
}
