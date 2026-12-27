package com.speakerman.horrormod;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class SpeakermanBossEntity extends Monster {
    private final ServerBossEvent bossEvent = new ServerBossEvent(
            this.getDisplayName(), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS);
    private int attackCooldown = 0;
    private boolean playedSpawnSound = false;

    public SpeakermanBossEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 200;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 350.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.ATTACK_DAMAGE, 14.0D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.9D)
                .add(Attributes.FOLLOW_RANGE, 48.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.1D, false));
        this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 16.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (result && !this.level().isClientSide) {
            this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
            this.level().playSound(null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.6F, 1.5F);
        }
        return result;
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide) {
            if (!this.playedSpawnSound) {
                this.playedSpawnSound = true;
                this.level().playSound(null, this.blockPosition(), SpeakermanHorrorMod.BOSS_SPAWN_SOUND.get(), SoundSource.HOSTILE, 4.0F, 1.0F);
            }

            this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());

            if (this.level() instanceof ServerLevel serverLevel && this.tickCount % 3 == 0) {
                serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE,
                        this.getX(), this.getY() + 2.8, this.getZ(), 2, 1.2, 0.3, 1.2, 0.02);
                serverLevel.sendParticles(ParticleTypes.FLAME,
                        this.getX(), this.getY() + 1.4, this.getZ(), 1, 0.5, 0.5, 0.5, 0.01);
            }

            LivingEntity target = this.getTarget();
            if (target != null && target.isAlive()) {
                if (attackCooldown > 0) {
                    attackCooldown--;
                } else {
                    double dist = this.distanceTo(target);
                    if (dist < 8.0) {
                        performSonicBoom();
                        attackCooldown = 90;
                    } else if (dist < 32.0) {
                        performCannonShot(target);
                        attackCooldown = 60;
                    }
                }
            }
        }
    }

    private void performSonicBoom() {
        this.level().playSound(null, this.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 3.0F, 0.6F);
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.SONIC_BOOM, this.getX(), this.getY() + 2.5, this.getZ(), 5, 1.0, 0.5, 1.0, 0.0);
        }

        List<Player> players = this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(9.0D));
        for (Player player : players) {
            Vec3 push = player.position().subtract(this.position()).normalize().scale(1.8).add(0, 0.5, 0);
            player.setDeltaMovement(push);
            player.hurtMarked = true;
            player.hurt(this.damageSources().mobAttack(this), 8.0F);
            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 80, 0));
            player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 0));
        }
    }

    private void performCannonShot(LivingEntity target) {
        this.level().playSound(null, this.blockPosition(), SpeakermanHorrorMod.BOSS_SHOOT_SOUND.get(), SoundSource.HOSTILE, 3.0F, 1.0F);
        for (int side = -1; side <= 1; side += 2) {
            Vec3 look = this.getLookAngle();
            Vec3 right = new Vec3(-look.z, 0, look.x).normalize().scale(side * 1.4);
            double startX = this.getX() + right.x;
            double startY = this.getY() + 1.5;
            double startZ = this.getZ() + right.z;

            double dX = target.getX() - startX;
            double dY = target.getY(0.5) - startY;
            double dZ = target.getZ() - startZ;

            SmallFireball fireball = new SmallFireball(this.level(), this, dX, dY, dZ);
            fireball.setPos(startX, startY, startZ);
            this.level().addFreshEntity(fireball);
        }
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }
}
