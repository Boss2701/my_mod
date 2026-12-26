package ru.boss2701.synth;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Установка 2x2x3. Координаты части: x (0 слева, 1 справа), z (0 спереди, 1 сзади), y (высота).
 * Начало координат - левый передний нижний блок.
 */
public abstract class MachineBlock extends Block {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final IntegerProperty X = IntegerProperty.create("x", 0, 1);
    public static final IntegerProperty Z = IntegerProperty.create("z", 0, 1);
    public static final IntegerProperty Y = IntegerProperty.create("y", 0, 2);
    public static final BooleanProperty ON = BooleanProperty.create("on");
    public static final BooleanProperty LIT = BooleanProperty.create("lit");
    public static final BooleanProperty READY = BooleanProperty.create("ready");
    public static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, 40);
    public static final IntegerProperty TIME = IntegerProperty.create("time", 0, 120);
    /** 0 - батареи нет, иначе заряд + 1 */
    public static final IntegerProperty BATTERY = IntegerProperty.create("battery", 0, 101);
    /** сколько секунд уже отработано из текущего процента */
    public static final IntegerProperty USED = IntegerProperty.create("used", 0, 9);

    private static final int TOTAL_SECONDS = 120;
    private static final int SECONDS_PER_PERCENT = 10;
    private static final int IRON_AMOUNT = 15;
    /** пауза перед следующим циклом */
    private static final int RESTART_DELAY = 20 * 3;
    /** сколько готовых порций помещается внутри (по 15 слитков) */
    private static final int MAX_STORED = 64;
    /** готовые незабранные порции, хранятся в блоке рычага */
    public static final IntegerProperty STORED = IntegerProperty.create("stored", 0, MAX_STORED);

    protected MachineBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    /** {x, z, y} */
    protected abstract int[] offset(BlockState state);

    private static Block expected(int x, int z, int y) {
        if (z == 0 && x == 0) {
            return y == 0 ? SynthMod.BASE.get() : y == 1 ? SynthMod.SCREEN.get() : SynthMod.TIMER.get();
        }
        if (z == 0 && y > 0) {
            return y == 1 ? SynthMod.LEVER.get() : SynthMod.LAMP.get();
        }
        if (z == 1 && x == 0 && y == 1) {
            return SynthMod.SLOT.get();
        }
        return SynthMod.PART.get();
    }

    private static BlockPos at(BlockPos origin, Direction front, int x, int z, int y) {
        return origin.relative(front.getCounterClockWise(), x).relative(front.getOpposite(), z).above(y);
    }

    private BlockPos origin(BlockState state, BlockPos pos) {
        Direction front = state.getValue(FACING);
        int[] o = offset(state);
        return pos.relative(front.getClockWise(), o[0]).relative(front, o[1]).below(o[2]);
    }

    private static boolean complete(Level level, BlockPos origin, Direction front) {
        for (int x = 0; x < 2; x++) {
            for (int z = 0; z < 2; z++) {
                for (int y = 0; y < 3; y++) {
                    BlockState part = level.getBlockState(at(origin, front, x, z, y));
                    if (!part.is(expected(x, z, y)) || part.getValue(FACING) != front) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block,
                                   Orientation orientation, boolean movedByPiston) {
        if (!level.isClientSide() && !complete(level, origin(state, pos), state.getValue(FACING))) {
            level.destroyBlock(pos, true);
        }
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand, BlockHitResult hit) {
        boolean insert = this instanceof Slot
                && stack.is(SynthMod.BATTERY.get())
                && hit.getDirection() == state.getValue(FACING).getOpposite()
                && state.getValue(BATTERY) == 0;
        if (!insert) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (!level.isClientSide()) {
            level.setBlock(pos, state.setValue(BATTERY, BatteryItem.charge(stack) + 1).setValue(USED, 0),
                    Block.UPDATE_CLIENTS);
            stack.shrink(1);
            level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.8F, 1.4F);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        Direction front = state.getValue(FACING);
        Direction side = hit.getDirection();
        boolean lever = this instanceof Lever && side == front.getCounterClockWise();
        boolean output = this instanceof Screen && side == front.getClockWise();
        boolean slot = this instanceof Slot && side == front.getOpposite() && state.getValue(BATTERY) > 0;
        if (!lever && !output && !slot) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        BlockPos origin = origin(state, pos);
        if (!complete(level, origin, front)) {
            return InteractionResult.PASS;
        }
        if (slot) {
            ItemStack battery = batteryStack(state.getValue(BATTERY) - 1);
            level.setBlock(pos, state.setValue(BATTERY, 0).setValue(USED, 0), Block.UPDATE_CLIENTS);
            player.getInventory().placeItemBackInInventory(battery);
            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 1.0F, 0.8F);
        } else if (lever) {
            toggle(level, origin, front, !state.getValue(ON));
            if (!state.getValue(ON) && !powered(level, origin, front)) {
                player.sendOverlayMessage(Component.translatable("message.synth.no_power"));
            }
        } else if (state.getValue(READY)) {
            BlockPos leverPos = at(origin, front, 1, 0, 1);
            int iron = level.getBlockState(leverPos).getValue(STORED) * IRON_AMOUNT;
            set(level, leverPos, STORED, 0);
            level.setBlock(pos, state.setValue(READY, false), Block.UPDATE_CLIENTS);
            while (iron > 0) {
                int count = Math.min(iron, 64);
                player.getInventory().placeItemBackInInventory(new ItemStack(Items.IRON_INGOT, count));
                iron -= count;
            }
            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 1.0F, 1.0F);
        } else {
            player.sendOverlayMessage(Component.translatable("message.synth.not_ready"));
        }
        return InteractionResult.SUCCESS;
    }

    protected static ItemStack batteryStack(int charge) {
        ItemStack stack = new ItemStack(SynthMod.BATTERY.get());
        stack.setDamageValue(100 - charge);
        return stack;
    }

    private static boolean powered(Level level, BlockPos origin, Direction front) {
        return level.getBlockState(at(origin, front, 0, 1, 1)).getValue(BATTERY) > 1;
    }

    private static <T extends Comparable<T>> void set(Level level, BlockPos pos,
            net.minecraft.world.level.block.state.properties.Property<T> property, T value) {
        BlockState state = level.getBlockState(pos);
        level.setBlock(pos, state.setValue(property, value), Block.UPDATE_CLIENTS);
    }

    /** Четыре нижних блока показывают бур: ON - крутится. */
    private static void setDrill(Level level, BlockPos origin, Direction front, boolean working) {
        for (int x = 0; x < 2; x++) {
            for (int z = 0; z < 2; z++) {
                BlockPos pos = at(origin, front, x, z, 0);
                if (level.getBlockState(pos).getValue(ON) != working) {
                    set(level, pos, ON, working);
                }
            }
        }
    }

    /** Переключение рычага сбрасывает таймер и круг, заряд батареи сохраняется. */
    private static void toggle(Level level, BlockPos origin, Direction front, boolean on) {
        BlockPos screen = at(origin, front, 0, 0, 1);
        BlockPos timer = at(origin, front, 0, 0, 2);
        set(level, screen, ON, on);
        set(level, screen, STAGE, 0);
        set(level, timer, ON, on);
        set(level, timer, TIME, TOTAL_SECONDS);
        set(level, at(origin, front, 1, 0, 1), ON, on);
        set(level, at(origin, front, 1, 0, 2), LIT, on && powered(level, origin, front));
        setDrill(level, origin, front, on && powered(level, origin, front));
        level.playSound(null, screen, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.6F, on ? 0.7F : 0.5F);
        if (on) {
            level.scheduleTick(screen, SynthMod.SCREEN.get(), 20);
        }
    }

    /** Раз в секунду, только у блока с экраном. */
    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!(this instanceof Screen) || !state.getValue(ON)) {
            return;
        }
        Direction front = state.getValue(FACING);
        BlockPos origin = origin(state, pos);
        if (!complete(level, origin, front)) {
            return;
        }
        BlockPos timer = at(origin, front, 0, 0, 2);
        BlockPos slot = at(origin, front, 0, 1, 1);
        BlockPos lamp = at(origin, front, 1, 0, 2);
        int left = level.getBlockState(timer).getValue(TIME);
        if (left == 0) {
            // прошло 3 секунды: начинаем заново, железо остаётся внутри
            set(level, timer, TIME, TOTAL_SECONDS);
            set(level, pos, STAGE, 0);
            level.scheduleTick(pos, this, 20);
            return;
        }
        BlockPos leverPos = at(origin, front, 1, 0, 1);
        int stored = level.getBlockState(leverPos).getValue(STORED);
        boolean powered = powered(level, origin, front) && stored < MAX_STORED;
        if (powered) {
            left--;
            int used = level.getBlockState(slot).getValue(USED) + 1;
            if (used == SECONDS_PER_PERCENT) {
                used = 0;
                set(level, slot, BATTERY, level.getBlockState(slot).getValue(BATTERY) - 1);
            }
            set(level, slot, USED, used);
            set(level, timer, TIME, left);
            set(level, pos, STAGE, (TOTAL_SECONDS - left) * 40 / TOTAL_SECONDS);
            if (left == 0) {
                set(level, leverPos, STORED, stored + 1);
                set(level, pos, READY, true);
            }
        }
        boolean working = left > 0 && powered(level, origin, front);
        set(level, lamp, LIT, working);
        setDrill(level, origin, front, working);
        if (working) {
            BlockPos beside = at(origin, front, 1, 1, 0);
            double cx = (origin.getX() + beside.getX()) / 2.0 + 0.5;
            double cz = (origin.getZ() + beside.getZ()) / 2.0 + 0.5;
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DIRT.defaultBlockState()),
                    cx, origin.getY() + 0.1, cz, 20, 0.3, 0.05, 0.3, 0.1);
        }
        if (left == 0) {
            level.playSound(null, pos, SoundEvents.PLAYER_LEVELUP, SoundSource.BLOCKS, 0.7F, 1.4F);
            level.scheduleTick(pos, this, RESTART_DELAY);
        } else {
            level.scheduleTick(pos, this, 20);
        }
    }

    public static final class Base extends MachineBlock {
        public Base(BlockBehaviour.Properties properties) {
            super(properties);
            registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(ON, false));
        }

        @Override
        protected int[] offset(BlockState state) {
            return new int[] {0, 0, 0};
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FACING, ON);
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext context) {
            BlockPos origin = context.getClickedPos();
            Level level = context.getLevel();
            Direction front = context.getHorizontalDirection().getOpposite();
            for (int x = 0; x < 2; x++) {
                for (int z = 0; z < 2; z++) {
                    for (int y = 0; y < 3; y++) {
                        BlockPos pos = at(origin, front, x, z, y);
                        if (level.isOutsideBuildHeight(pos) || !level.getBlockState(pos).canBeReplaced(context)) {
                            return null;
                        }
                    }
                }
            }
            return defaultBlockState().setValue(FACING, front);
        }

        @Override
        public void setPlacedBy(Level level, BlockPos origin, BlockState state, LivingEntity placer, ItemStack stack) {
            Direction front = state.getValue(FACING);
            for (int x = 0; x < 2; x++) {
                for (int z = 0; z < 2; z++) {
                    for (int y = 0; y < 3; y++) {
                        if (x == 0 && z == 0 && y == 0) {
                            continue;
                        }
                        BlockState part = expected(x, z, y).defaultBlockState().setValue(FACING, front);
                        if (part.is(SynthMod.PART.get())) {
                            part = part.setValue(X, x).setValue(Z, z).setValue(Y, y);
                        }
                        level.setBlock(at(origin, front, x, z, y), part, Block.UPDATE_CLIENTS);
                    }
                }
            }
        }
    }

    public static final class Part extends MachineBlock {
        public Part(BlockBehaviour.Properties properties) {
            super(properties);
            registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH)
                    .setValue(X, 0).setValue(Z, 0).setValue(Y, 0).setValue(ON, false));
        }

        @Override
        protected int[] offset(BlockState state) {
            return new int[] {state.getValue(X), state.getValue(Z), state.getValue(Y)};
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FACING, X, Z, Y, ON);
        }
    }

    public static final class Screen extends MachineBlock {
        public Screen(BlockBehaviour.Properties properties) {
            super(properties);
            registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH)
                    .setValue(ON, false).setValue(READY, false).setValue(STAGE, 0));
        }

        @Override
        protected int[] offset(BlockState state) {
            return new int[] {0, 0, 1};
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FACING, ON, READY, STAGE);
        }
    }

    public static final class Timer extends MachineBlock {
        public Timer(BlockBehaviour.Properties properties) {
            super(properties);
            registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH)
                    .setValue(ON, false).setValue(TIME, TOTAL_SECONDS));
        }

        @Override
        protected int[] offset(BlockState state) {
            return new int[] {0, 0, 2};
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FACING, ON, TIME);
        }
    }

    public static final class Lever extends MachineBlock {
        public Lever(BlockBehaviour.Properties properties) {
            super(properties);
            registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(ON, false).setValue(STORED, 0));
        }

        /** При разрушении установки накопленное железо выпадает. */
        @Override
        protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
            int iron = state.getValue(STORED) * IRON_AMOUNT;
            while (iron > 0) {
                int count = Math.min(iron, 64);
                Block.popResource(level, pos, new ItemStack(Items.IRON_INGOT, count));
                iron -= count;
            }
        }

        @Override
        protected int[] offset(BlockState state) {
            return new int[] {1, 0, 1};
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FACING, ON, STORED);
        }
    }

    public static final class Lamp extends MachineBlock {
        public Lamp(BlockBehaviour.Properties properties) {
            super(properties);
            registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(LIT, false));
        }

        @Override
        protected int[] offset(BlockState state) {
            return new int[] {1, 0, 2};
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FACING, LIT);
        }
    }

    public static final class Slot extends MachineBlock {
        public Slot(BlockBehaviour.Properties properties) {
            super(properties);
            registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH)
                    .setValue(BATTERY, 0).setValue(USED, 0));
        }

        @Override
        protected int[] offset(BlockState state) {
            return new int[] {0, 1, 1};
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FACING, BATTERY, USED);
        }

        /** При разрушении установки батарея выпадает с тем же зарядом. */
        @Override
        protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
            if (state.getValue(BATTERY) > 0) {
                Block.popResource(level, pos, batteryStack(state.getValue(BATTERY) - 1));
            }
        }
    }
}
