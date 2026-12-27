package net.eeebsiekat.dungeonry.entity.custom;

import java.util.ArrayDeque;
import java.util.Deque;

import net.eeebsiekat.dungeonry.item.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class PracticeDummy extends LivingEntity {
    private static final int WINDOW_TICKS = 60;

    private static final EntityDataAccessor<Float> PUSH_BACK =
            SynchedEntityData.defineId(PracticeDummy.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> PUSH_SIDE =
            SynchedEntityData.defineId(PracticeDummy.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> HITS =
            SynchedEntityData.defineId(PracticeDummy.class, EntityDataSerializers.INT);

    public static final class Spring {
        private final float stiffness;
        private final float damping;
        private float value;
        private float previous;
        private float velocity;

        Spring(float stiffness, float damping) {
            this.stiffness = stiffness;
            this.damping = damping;
        }

        void kick(float force) {
            velocity += force;
        }

        void tick() {
            previous = value;
            velocity = (velocity - value * stiffness) * damping;
            value = Math.clamp(value + velocity, -1.4F, 1.4F);
        }

        public float get(float partialTick) {
            return previous + (value - previous) * partialTick;
        }
    }

    public final Spring torsoPitch = new Spring(0.18F, 0.88F);
    public final Spring torsoRoll = new Spring(0.18F, 0.88F);
    public final Spring headPitch = new Spring(0.12F, 0.91F);
    public final Spring headRoll = new Spring(0.12F, 0.91F);
    public final Spring armSwing = new Spring(0.08F, 0.93F);
    public final Spring armFlail = new Spring(0.10F, 0.92F);

    private record Hit(int tick, float amount) { }

    private final Deque<Hit> recentHits = new ArrayDeque<>();
    private int lastHitTick = -100;
    private float lastAmount;

    public PracticeDummy(EntityType<? extends PracticeDummy> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return LivingEntity.createLivingAttributes().add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(PUSH_BACK, 0.0F);
        builder.define(PUSH_SIDE, 0.0F);
        builder.define(HITS, 0);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            discard();
            return true;
        }

        if (tickCount - lastHitTick < 10 && amount <= lastAmount) {
            return false;
        }

        lastHitTick = tickCount;
        lastAmount = amount;
        flop(source, amount);
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.ARMOR_STAND_HIT, SoundSource.NEUTRAL, 1.0F, 1.0F);

        recentHits.addLast(new Hit(tickCount, amount));

        while (tickCount - recentHits.peekFirst().tick() > WINDOW_TICKS) {
            recentHits.removeFirst();
        }

        if (source.getEntity() instanceof ServerPlayer player) {
            double total = recentHits.stream().mapToDouble(Hit::amount).sum();
            player.sendOverlayMessage(Component.literal(String.format(
                    "Hit %.1f  |  3s total %.1f  |  DPS %.1f", amount, total, total / 3.0)));
        }

        return true;
    }

    private void flop(DamageSource source, float amount) {
        Vec3 from = source.getSourcePosition();
        Vec3 away = from == null ? Vec3.ZERO : position().subtract(from).multiply(1, 0, 1).normalize();
        float yaw = getYRot() * (float) (Math.PI / 180);
        double forwardX = -Math.sin(yaw);
        double forwardZ = Math.cos(yaw);
        float strength = Math.clamp(amount * 0.025F, 0.08F, 0.5F);

        float back = (float) -(away.x * forwardX + away.z * forwardZ);
        float side = (float) (away.x * -forwardZ + away.z * forwardX);

        entityData.set(PUSH_BACK, back * strength);
        entityData.set(PUSH_SIDE, side * strength);
        entityData.set(HITS, entityData.get(HITS) + 1);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);

        if (HITS.equals(key) && level().isClientSide() && tickCount > 0) {
            float back = entityData.get(PUSH_BACK);
            float side = entityData.get(PUSH_SIDE);
            float force = Math.abs(back) + Math.abs(side);

            torsoPitch.kick(-back);
            torsoRoll.kick(-side);
            headPitch.kick(-back * 1.3F);
            headRoll.kick(-side * 1.3F);
            armSwing.kick(-back * 1.5F);
            armFlail.kick(force);
        }
    }

    @Override
    public void tick() {
        super.tick();

        yBodyRot = getYRot();
        yHeadRot = getYRot();

        if (level().isClientSide()) {
            torsoPitch.tick();
            torsoRoll.tick();
            headPitch.tick();
            headRoll.tick();
            armSwing.tick();
            armFlail.tick();
        }
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
        ItemStack held = player.getItemInHand(hand);

        if (hand != InteractionHand.MAIN_HAND || !player.isSecondaryUseActive()
                || !(held.isEmpty() || held.is(ItemTags.AXES))) {
            return InteractionResult.PASS;
        }

        if (!level().isClientSide()) {
            if (!player.getAbilities().instabuild) {
                player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.PRACTICE_DUMMY), Prediction.SERVER_ONLY);
            }

            discard();
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public HumanoidArm getMainArm() {
        return HumanoidArm.RIGHT;
    }
}