package com.mushokucraft.weapon.modular;

import com.mushokucraft.data.PlayerMasteryData;
import com.mushokucraft.data.PlayerMasteryProvider;
import com.mushokucraft.init.ModEffects;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.phys.Vec3;

public class WeaponCoreType {
    private final String id;
    private final String translationKey;
    private final int color;
    private final String perkNameKey;
    private final String perkDescKey;

    public WeaponCoreType(String id, String translationKey, int color, String perkNameKey, String perkDescKey) {
        this.id = id;
        this.translationKey = translationKey;
        this.color = color;
        this.perkNameKey = perkNameKey;
        this.perkDescKey = perkDescKey;
    }

    public String getId() {
        return id;
    }

    public String getTranslationKey() {
        return translationKey;
    }

    public int getColor() {
        return color;
    }

    public Component getDisplayName() {
        return Component.translatable(translationKey);
    }

    public Component getPerkName() {
        return Component.translatable(perkNameKey);
    }

    public Component getPerkDescription() {
        return Component.translatable(perkDescKey);
    }

    public void onHit(ItemStack weapon, LivingEntity target, LivingEntity attacker, float damageDealt) {
        if ("sabertooth_wolf".equals(id)) {
            // Savage Rend: Execute extra damage on targets with < 50% HP
            float healthRatio = target.getHealth() / target.getMaxHealth();
            if (healthRatio <= 0.5f) {
                float executeBonus = Math.max(2.0f, damageDealt * 0.25f);
                target.hurt(target.damageSources().mobAttack(attacker), executeBonus);

                // Inflict Slowness / Crippling Bleed
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));

                if (attacker.level() instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY() + target.getBbHeight() / 2, target.getZ(), 12, 0.3, 0.3, 0.3, 0.15);
                    serverLevel.sendParticles(ParticleTypes.ANGRY_VILLAGER, target.getX(), target.getY() + target.getBbHeight(), target.getZ(), 3, 0.2, 0.2, 0.2, 0.05);
                }
                attacker.level().playSound(null, target.blockPosition(), SoundEvents.WOLF_GROWL, SoundSource.PLAYERS, 1.2f, 0.9f);
            }

            // On hit or kill: Grant brief predator speed burst to wielder
            attacker.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 1, false, false, true));
        } else if ("arcane_toad".equals(id)) {
            // Venomous Burst: Poison targets and detonate extra toxic damage against already poisoned foes
            boolean alreadyPoisoned = target.hasEffect(MobEffects.POISON);
            if (!alreadyPoisoned || attacker.getRandom().nextFloat() < 0.5f) {
                target.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 0));
            }
            if (alreadyPoisoned) {
                float toxicBonus = Math.max(2.0f, damageDealt * 0.25f);
                target.hurt(target.damageSources().magic(), toxicBonus);
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0));

                if (attacker.level() instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.WITCH, target.getX(), target.getY() + target.getBbHeight() / 2, target.getZ(), 10, 0.3, 0.3, 0.3, 0.1);
                    serverLevel.sendParticles(ParticleTypes.ITEM_SLIME, target.getX(), target.getY() + target.getBbHeight() / 2, target.getZ(), 8, 0.25, 0.25, 0.25, 0.1);
                }
                attacker.level().playSound(null, target.blockPosition(), SoundEvents.SLIME_ATTACK, SoundSource.PLAYERS, 0.9f, 1.2f);
            }
        } else if ("ent".equals(id)) {
            // Rooting Grasp: Entangles target with roots (Slowness III + Weakness) and leeches life to heal the wielder
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2));
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0));

            float natureBonus = Math.max(1.5f, damageDealt * 0.20f);
            target.hurt(target.damageSources().magic(), natureBonus);

            float healAmount = Math.min(2.5f, Math.max(1.0f, damageDealt * 0.15f));
            attacker.heal(healAmount);

            if (attacker.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, target.getX(), target.getY() + target.getBbHeight() / 2, target.getZ(), 10, 0.35, 0.35, 0.35, 0.08);
                serverLevel.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, attacker.getX(), attacker.getY() + 1.0, attacker.getZ(), 8, 0.3, 0.4, 0.3, 0.05);
            }
            attacker.level().playSound(null, target.blockPosition(), SoundEvents.AZALEA_LEAVES_BREAK, SoundSource.PLAYERS, 1.0f, 0.9f);
        } else if ("red_dragon".equals(id)) {
            // Draconic Inferno (Boss Core): Armor-piercing % max HP dragonfire + AoE shockwave + Dragon's Dominion buffs
            target.igniteForSeconds(6);
            float dragonfireBonus = Math.min(18.0f, Math.max(4.0f, damageDealt * 0.35f + target.getMaxHealth() * 0.04f));
            target.hurt(target.damageSources().magic(), dragonfireBonus);

            // Fiery shockwave around the target
            float shockwaveDamage = Math.max(3.0f, damageDealt * 0.45f);
            for (LivingEntity nearby : target.level().getEntitiesOfClass(
                    LivingEntity.class,
                    target.getBoundingBox().inflate(3.5),
                    e -> e != attacker && e != target && e.isAlive() && !e.isAlliedTo(attacker)
            )) {
                nearby.igniteForSeconds(4);
                nearby.hurt(target.damageSources().magic(), shockwaveDamage);
            }

            // Dragon's Dominion buffs to wielder
            attacker.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 120, 0, false, false, true));
            attacker.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 80, 1, false, false, true));
            attacker.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 1, false, false, true));
            if (target.isDeadOrDying() || target.getHealth() / target.getMaxHealth() <= 0.25f) {
                attacker.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 160, 1, false, false, true));
            }

            if (attacker.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.FLAME, target.getX(), target.getY() + target.getBbHeight() / 2, target.getZ(), 22, 0.8, 0.5, 0.8, 0.12);
                serverLevel.sendParticles(ParticleTypes.LAVA, target.getX(), target.getY() + target.getBbHeight() / 2, target.getZ(), 8, 0.5, 0.4, 0.5, 0.05);
                serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, target.getX(), target.getY() + target.getBbHeight() / 2, target.getZ(), 6, 0.4, 0.4, 0.4, 0.06);
            }
            attacker.level().playSound(null, target.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.85f, 0.75f);
        } else if ("rift_stalker".equals(id)) {
            // Spatial Ambush: Every 3rd strike or backstab tears space for bonus magic damage and grants a speed surge
            CompoundTag tag = weapon.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
            int nextHits = (tag.getInt("RiftStalkerHits") + 1) % 3;
            CustomData.update(DataComponents.CUSTOM_DATA, weapon, t -> t.putInt("RiftStalkerHits", nextHits));

            Vec3 aLook = attacker.getLookAngle();
            Vec3 tLook = target.getLookAngle();
            Vec3 aHoriz = new Vec3(aLook.x, 0.0, aLook.z);
            Vec3 tHoriz = new Vec3(tLook.x, 0.0, tLook.z);
            boolean backstab = aHoriz.lengthSqr() > 1.0E-5 && tHoriz.lengthSqr() > 1.0E-5
                    && aHoriz.normalize().dot(tHoriz.normalize()) > 0.35;

            if ((nextHits == 0 || backstab) && target.isAlive()) {
                float spatialBonus = Math.min(10.0f, Math.max(2.5f, damageDealt * (backstab ? 0.35f : 0.25f)));
                int prevInvuln = target.invulnerableTime;
                target.invulnerableTime = 0;
                target.hurt(target.damageSources().magic(), spatialBonus);
                target.invulnerableTime = Math.max(prevInvuln, target.invulnerableTime);
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0));
                if (attacker.level() instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, target.getX(), target.getY() + target.getBbHeight() / 2, target.getZ(), 16, 0.4, 0.4, 0.4, 0.14);
                    serverLevel.sendParticles(ParticleTypes.PORTAL, target.getX(), target.getY() + target.getBbHeight() / 2, target.getZ(), 10, 0.35, 0.35, 0.35, 0.1);
                }
                attacker.level().playSound(null, target.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.55f, 1.55f);
            }
            attacker.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 50, 0, false, false, true));
        } else if ("manatite_hydra".equals(id)) {
            // Tri-Headed Mana Rift (Boss Core): Bonus void blast + chains to 2 nearby foes + siphons Mana
            if (target.isAlive()) {
                float mainBonus = Math.min(14.0f, Math.max(3.5f, damageDealt * 0.30f + target.getMaxHealth() * 0.025f));
                int prevInvuln = target.invulnerableTime;
                target.invulnerableTime = 0;
                target.hurt(target.damageSources().magic(), mainBonus);
                target.invulnerableTime = Math.max(prevInvuln, target.invulnerableTime);
            }

            float arcDamage = Math.max(2.5f, damageDealt * 0.35f);
            int chained = 0;
            for (LivingEntity nearby : target.level().getEntitiesOfClass(
                    LivingEntity.class,
                    target.getBoundingBox().inflate(4.5),
                    e -> e != attacker && e != target && e.isAlive() && !e.isAlliedTo(attacker)
            )) {
                nearby.hurt(target.damageSources().magic(), arcDamage);
                nearby.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1));
                if (++chained >= 2) break;
            }

            if (attacker instanceof Player player) {
                PlayerMasteryData data = PlayerMasteryProvider.get(player);
                if (data != null) {
                    data.regenMana(12.0f);
                    PlayerMasteryProvider.sync(player);
                }
            }
            attacker.addEffect(new MobEffectInstance(ModEffects.holder(ModEffects.MANA_REGENERATION), 80, 0, false, false, true));
            attacker.addEffect(new MobEffectInstance(ModEffects.holder(ModEffects.MAGIC_POTENCY), 80, 0, false, false, true));

            if (attacker.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.DRAGON_BREATH, target.getX(), target.getY() + target.getBbHeight() / 2, target.getZ(), 18, 0.8, 0.5, 0.8, 0.08);
                serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, target.getX(), target.getY() + target.getBbHeight() / 2, target.getZ(), 14, 0.6, 0.5, 0.6, 0.12);
            }
            attacker.level().playSound(null, target.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 0.9f, 0.8f);
        } else if ("living_aegis".equals(id)) {
            // Kinetic Ward: Concussive Kekkai bash + reinforces wielder Resistance & Absorption
            if (target.isAlive()) {
                float kineticBonus = Math.max(1.5f, damageDealt * 0.20f);
                int prevInvuln = target.invulnerableTime;
                target.invulnerableTime = 0;
                target.hurt(target.damageSources().magic(), kineticBonus);
                target.invulnerableTime = Math.max(prevInvuln, target.invulnerableTime);
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 50, 0));

                Vec3 push = target.position().subtract(attacker.position());
                if (push.lengthSqr() > 1.0E-4) {
                    push = push.normalize();
                    target.push(push.x * 0.38, 0.12, push.z * 0.38);
                    target.hurtMarked = true;
                }
            }

            attacker.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 70, 0, false, false, true));
            if (attacker.getHealth() / attacker.getMaxHealth() <= 0.65f && !attacker.hasEffect(MobEffects.ABSORPTION)) {
                attacker.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 0, false, false, true));
            }

            if (attacker.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, target.getX(), target.getY() + target.getBbHeight() / 2, target.getZ(), 10, 0.35, 0.35, 0.35, 0.08);
                serverLevel.sendParticles(ParticleTypes.ENCHANT, attacker.getX(), attacker.getY() + 1.0, attacker.getZ(), 8, 0.35, 0.4, 0.35, 0.05);
            }
            attacker.level().playSound(null, target.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 0.7f, 1.35f);
        } else if ("bastion_archon".equals(id)) {
            // Sovereign Bastion (Boss Core): Shattering Kekkai shockwave + Mana Burnout + golden Bastion buffs
            if (target.isAlive()) {
                target.addEffect(new MobEffectInstance(ModEffects.holder(ModEffects.MANA_BURNOUT), 60, 0));
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 1));
                float bastionBonus = Math.min(15.0f, Math.max(3.5f, damageDealt * 0.30f));
                int prevInvuln = target.invulnerableTime;
                target.invulnerableTime = 0;
                target.hurt(target.damageSources().magic(), bastionBonus);
                target.invulnerableTime = Math.max(prevInvuln, target.invulnerableTime);
            }

            float shockwaveDamage = Math.max(3.0f, damageDealt * 0.40f);
            for (LivingEntity nearby : target.level().getEntitiesOfClass(
                    LivingEntity.class,
                    target.getBoundingBox().inflate(3.5),
                    e -> e != attacker && e != target && e.isAlive() && !e.isAlliedTo(attacker)
            )) {
                nearby.hurt(target.damageSources().magic(), shockwaveDamage);
                nearby.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1));
                Vec3 push = nearby.position().subtract(target.position());
                if (push.lengthSqr() > 1.0E-4) {
                    push = push.normalize();
                    nearby.push(push.x * 0.45, 0.16, push.z * 0.45);
                    nearby.hurtMarked = true;
                }
            }

            attacker.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 80, 1, false, false, true));
            if (!attacker.hasEffect(MobEffects.ABSORPTION)) {
                attacker.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 140, 1, false, false, true));
            }
            if (attacker instanceof Player player) {
                PlayerMasteryData data = PlayerMasteryProvider.get(player);
                if (data != null) {
                    data.regenMana(15.0f);
                    PlayerMasteryProvider.sync(player);
                }
            }

            if (attacker.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.END_ROD, target.getX(), target.getY() + target.getBbHeight() / 2, target.getZ(), 18, 0.75, 0.45, 0.75, 0.1);
                serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, target.getX(), target.getY() + target.getBbHeight() / 2, target.getZ(), 14, 0.6, 0.5, 0.6, 0.12);
            }
            attacker.level().playSound(null, target.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.45f, 1.35f);
            attacker.level().playSound(null, target.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.55f, 1.45f);
        }
    }
}
