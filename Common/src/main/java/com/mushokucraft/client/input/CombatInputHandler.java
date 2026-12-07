package com.mushokucraft.client.input;

import com.mushokucraft.MushokuCraftCommon;
import com.mushokucraft.client.input.ClientCastState;
import com.mushokucraft.client.input.ClientSpellState;
import com.mushokucraft.client.input.ClientStanceState;
import com.mushokucraft.combat.SwordStyle;
import com.mushokucraft.network.CancelCastPacket;
import com.mushokucraft.network.ReleaseChargePacket;
import com.mushokucraft.network.StartChargePacket;
import com.mushokucraft.network.TriggerParryPacket;
import dev.architectury.event.EventResult;
import dev.architectury.event.events.client.ClientTickEvent;
import dev.architectury.event.events.client.ClientRawInputEvent;
import dev.architectury.networking.NetworkManager;
import dev.kosmx.playerAnim.api.IPlayable;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.api.layered.KeyframeAnimationPlayer;
import dev.kosmx.playerAnim.api.layered.ModifierLayer;
import dev.kosmx.playerAnim.core.data.KeyframeAnimation;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import org.lwjgl.glfw.GLFW;

public class CombatInputHandler {
    private static boolean isCharging = false;
    private static boolean chargingIsMouse = false;
    private static int chargingInputCode = -1;
    private static KeyframeAnimationPlayer animationPlayer = null;
    private static SwordStyle lastStance = null;
    private static KeyframeAnimationPlayer stanceAnimationPlayer = null;
    private static com.mushokucraft.magic.entity.IcicleBreakTargetEntity previewTargetEntity = null;
    private static int lastSelectedSlot = -1;

    public static boolean isCharging() {
        return isCharging;
    }

    public static com.mushokucraft.magic.entity.IcicleBreakTargetEntity getPreviewEntity() {
        return previewTargetEntity;
    }

    public static void register() {
        ClientRawInputEvent.MOUSE_CLICKED_PRE.register((client, button, action, mods) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.screen != null) {
                return EventResult.pass();
            }
            if (ClientCastState.isQteActive) {
                if (ClientCastState.qteMode == 1 && !ClientCastState.qteMouseDone && button == 0) {
                    return EventResult.pass();
                }
                return EventResult.interruptFalse();
            }
            if (action != GLFW.GLFW_PRESS) {
                return EventResult.pass();
            }
            boolean isAttack = mc.options.keyAttack.matchesMouse(button);
            boolean isUseItem = mc.options.keyUse.matchesMouse(button);
            boolean castSpell = ModKeybindings.CAST_SPELL_KEY.isUnbound()
                    ? isAttack
                    : ModKeybindings.CAST_SPELL_KEY.matchesMouse(button);
            boolean castStance = ModKeybindings.CAST_STANCE_KEY.isUnbound()
                    ? isUseItem
                    : ModKeybindings.CAST_STANCE_KEY.matchesMouse(button);

            if (castSpell) {
                EventResult spellResult = handleSpellCastPress(mc, true, button);
                if (spellResult != EventResult.pass()) {
                    return spellResult;
                }
            }
            if (castStance) {
                EventResult stanceResult = handleStanceCastPress(mc, true, button);
                if (stanceResult != EventResult.pass()) {
                    return stanceResult;
                }
            }
            return EventResult.pass();
        });

        ClientRawInputEvent.KEY_PRESSED.register((client, keyCode, scanCode, action, modifiers) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.screen != null || ClientCastState.isQteActive || action != GLFW.GLFW_PRESS) {
                return EventResult.pass();
            }
            if (!ModKeybindings.CAST_SPELL_KEY.isUnbound() && ModKeybindings.CAST_SPELL_KEY.matches(keyCode, scanCode)) {
                EventResult spellResult = handleSpellCastPress(mc, false, keyCode);
                if (spellResult != EventResult.pass()) {
                    return spellResult;
                }
            }
            if (!ModKeybindings.CAST_STANCE_KEY.isUnbound() && ModKeybindings.CAST_STANCE_KEY.matches(keyCode, scanCode)) {
                EventResult stanceResult = handleStanceCastPress(mc, false, keyCode);
                if (stanceResult != EventResult.pass()) {
                    return stanceResult;
                }
            }
            return EventResult.pass();
        });

        ClientTickEvent.CLIENT_PRE.register(mc -> {
            if (mc.player != null && com.mushokucraft.client.render.WaterGodStanceTracker.isLocked()) {
                if (mc.player.input != null) {
                    mc.player.input.forwardImpulse = 0.0f;
                    mc.player.input.leftImpulse = 0.0f;
                    mc.player.input.jumping = false;
                    mc.player.input.shiftKeyDown = false;
                }
                mc.player.xxa = 0.0f;
                mc.player.yya = 0.0f;
                mc.player.zza = 0.0f;
                mc.player.setDeltaMovement(0.0, Math.min(0.0, mc.player.getDeltaMovement().y), 0.0);
            }
        });

        ClientTickEvent.CLIENT_POST.register(mc -> {
            boolean holdingSword;
            SwordStyle currentStance;
            ClientCastState.tick();
            com.mushokucraft.client.render.RemoteCastTracker.tick(mc);
            com.mushokucraft.client.render.StaffClientHelper.tickAmbientParticles();
            if (mc.player == null || mc.player.isDeadOrDying()) {
                if (isCharging) {
                    NetworkManager.sendToServer(new ReleaseChargePacket());
                }
                isCharging = false;
                lastStance = null;
                lastSelectedSlot = -1;
                com.mushokucraft.client.render.WaterGodStanceTracker.stopStance();
                ClientCastState.cancelAll();
                return;
            }

            int currentSlot = mc.player.getInventory().selected;
            if (lastSelectedSlot != -1 && currentSlot != lastSelectedSlot) {
                if (ClientCastState.isCasting) {
                    ClientCastState.cancelAll();
                    NetworkManager.sendToServer(new CancelCastPacket());
                }
                if (isCharging) {
                    isCharging = false;
                    NetworkManager.sendToServer(new ReleaseChargePacket());
                    CombatInputHandler.stopPlayerAnimation();
                    com.mushokucraft.client.render.WaterGodStanceTracker.stopStance();
                    lastStance = null;
                }
            }
            lastSelectedSlot = currentSlot;

            if (ClientSpellState.selectedSpell == null && ClientCastState.isCasting && !ClientCastState.isLearningCast) {
                ClientCastState.cancelAll();
                NetworkManager.sendToServer(new CancelCastPacket());
            }

            if (animationPlayer != null && !animationPlayer.isActive()) {
                animationPlayer = null;
                lastStance = null;
            }
            if (ClientCastState.isCasting && ClientCastState.currentSpell != null && (animationPlayer == null || !animationPlayer.isActive())) {
                String anim = CombatInputHandler.resolveCastAnimation(mc.player, ClientCastState.currentSpell, ClientCastState.isLearningCast);
                CombatInputHandler.startPlayerAnimation(anim);
            }
            SwordStyle swordStyle = currentStance = (holdingSword = com.mushokucraft.combat.SwordCombatHelper.isSword(mc.player.getMainHandItem())) ? ClientStanceState.selectedStance : null;
            if (currentStance != lastStance) {
                lastStance = currentStance;
                if (currentStance == null) {
                    CombatInputHandler.stopStanceAnimation();
                } else if (currentStance == SwordStyle.SWORD_GOD) {
                    CombatInputHandler.startStanceAnimation("swordgod");
                } else if (currentStance == SwordStyle.WATER_GOD) {
                    CombatInputHandler.startStanceAnimation("watergod");
                } else if (currentStance == SwordStyle.NORTH_GOD) {
                    CombatInputHandler.startStanceAnimation("northgod");
                }
            }
            if (isCharging) {
                long window = mc.getWindow().getWindow();
                boolean isHeld = chargingInputCode != -1 && (chargingIsMouse
                        ? GLFW.glfwGetMouseButton(window, chargingInputCode) == GLFW.GLFW_PRESS
                        : GLFW.glfwGetKey(window, chargingInputCode) == GLFW.GLFW_PRESS);
                if (!isHeld) {
                    isCharging = false;
                    chargingInputCode = -1;
                    NetworkManager.sendToServer(new ReleaseChargePacket());
                    CombatInputHandler.stopPlayerAnimation();
                    com.mushokucraft.client.render.WaterGodStanceTracker.stopStance();
                    lastStance = null;
                }
            }
            if (com.mushokucraft.client.render.WaterGodStanceTracker.isLocked() && mc.player != null) {
                if (mc.player.input != null) {
                    mc.player.input.forwardImpulse = 0.0f;
                    mc.player.input.leftImpulse = 0.0f;
                    mc.player.input.jumping = false;
                    mc.player.input.shiftKeyDown = false;
                }
                mc.player.xxa = 0.0f;
                mc.player.yya = 0.0f;
                mc.player.zza = 0.0f;
                mc.player.setDeltaMovement(0.0, Math.min(0.0, mc.player.getDeltaMovement().y), 0.0);
            }
            if (ClientSpellState.selectedSpell != null && ClientSpellState.selectedSpell.getPath().equals("icicle_break")) {
                if (mc.level != null && mc.player != null) {
                    com.mushokucraft.data.PlayerMasteryData mastery = (com.mushokucraft.data.PlayerMasteryData) com.mushokucraft.data.PlayerMasteryProvider.get(mc.player);
                    float spellMastery = mastery != null ? mastery.getSpellMastery(ClientSpellState.selectedSpell) : 0f;
                    
                    if (isCharging && spellMastery >= 1.0f) {
                        // Silent Cast is charging, server handles the render. Discard client preview.
                        if (previewTargetEntity != null) {
                            previewTargetEntity.discard();
                            previewTargetEntity = null;
                        }
                    } else {
                        // Not charging, OR Regular Cast is charging (server hasn't spawned yet)
                        net.minecraft.world.phys.Vec3 eyePos = mc.player.getEyePosition();
                        net.minecraft.world.phys.Vec3 look = mc.player.getLookAngle();
                        net.minecraft.world.phys.Vec3 endPos = eyePos.add(look.scale(7.0));
                        net.minecraft.world.phys.HitResult result = mc.level.clip(new net.minecraft.world.level.ClipContext(eyePos, endPos, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, mc.player));
                        net.minecraft.world.phys.Vec3 hitPos = result.getLocation();
                        
                        net.minecraft.world.phys.HitResult groundResult = mc.level.clip(new net.minecraft.world.level.ClipContext(hitPos, hitPos.add(0, -64, 0), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, mc.player));
                        net.minecraft.world.phys.Vec3 groundPos = groundResult.getLocation();

                        if (previewTargetEntity == null) {
                            previewTargetEntity = new com.mushokucraft.magic.entity.IcicleBreakTargetEntity(mc.level, mc.player);
                            previewTargetEntity.setPos(groundPos.x, groundPos.y + 0.05, groundPos.z);
                            previewTargetEntity.setSnappedToGround(true);
                            mc.level.addEntity(previewTargetEntity);
                        } else {
                            // Lerp position
                            double lerpFactor = 0.3; // Adjust for smoothness vs responsiveness
                            double newX = previewTargetEntity.getX() + (groundPos.x - previewTargetEntity.getX()) * lerpFactor;
                            double newZ = previewTargetEntity.getZ() + (groundPos.z - previewTargetEntity.getZ()) * lerpFactor;
                            
                            previewTargetEntity.xOld = previewTargetEntity.getX();
                            previewTargetEntity.yOld = previewTargetEntity.getY();
                            previewTargetEntity.zOld = previewTargetEntity.getZ();
                            previewTargetEntity.setPos(newX, groundPos.y + 0.05, newZ);
                        }
                    }
                }
            } else {
                if (previewTargetEntity != null) {
                    previewTargetEntity.discard();
                    previewTargetEntity = null;
                }
            }
        });
    }

    public static void startPlayerAnimation(String animationName) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        animationPlayer = startPlayerAnimation(mc.player, animationName);
    }

    public static KeyframeAnimationPlayer startPlayerAnimation(AbstractClientPlayer player, String animationName) {
        if (player == null || animationName == null) {
            return null;
        }
        try {
            IPlayable anim;
            ModifierLayer animationLayer = (ModifierLayer)PlayerAnimationAccess.getPlayerAssociatedData(player).get(ResourceLocation.fromNamespaceAndPath("mushokucraft", "animation"));
            if (animationLayer != null && (anim = PlayerAnimationRegistry.getAnimation(ResourceLocation.fromNamespaceAndPath("mushokucraft", animationName))) != null) {
                KeyframeAnimationPlayer newPlayer = new KeyframeAnimationPlayer((KeyframeAnimation)anim);
                animationLayer.setAnimation((IAnimation)newPlayer);
                return newPlayer;
            }
        }
        catch (Exception e) {
            MushokuCraftCommon.LOGGER.error("Failed to play animation", (Throwable)e);
        }
        return null;
    }

    /**
     * Resolves the player animation name for casting or learning a spell.
     */
    public static String resolveCastAnimation(net.minecraft.world.entity.player.Player player, ResourceLocation spellId, boolean isLearning) {
        String staffAnim = com.mushokucraft.client.render.StaffClientHelper.getCastPlayerAnimation(player);
        if (staffAnim != null) {
            return staffAnim;
        }
        if (isLearning) {
            return "waterball_cast";
        }
        if (spellId != null && "cumulonimbus".equals(spellId.getPath())) {
            return "cumulonimbus_charge";
        }
        return "waterball_charge";
    }

    public static void stopPlayerAnimation() {
        if (animationPlayer != null) {
            animationPlayer.stop();
            animationPlayer = null;
        }
    }

    public static void playParryAnimation() {
        CombatInputHandler.startPlayerAnimation("parry");
    }

    private static void startStanceAnimation(String animationName) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        try {
            ModifierLayer animationLayer = (ModifierLayer)PlayerAnimationAccess.getPlayerAssociatedData((AbstractClientPlayer)mc.player).get(ResourceLocation.fromNamespaceAndPath("mushokucraft", "animation"));
            if (animationLayer != null) {
                IPlayable anim;
                if (stanceAnimationPlayer != null) {
                    stanceAnimationPlayer.stop();
                }
                if ((anim = PlayerAnimationRegistry.getAnimation(ResourceLocation.fromNamespaceAndPath("mushokucraft", animationName))) != null) {
                    stanceAnimationPlayer = new KeyframeAnimationPlayer((KeyframeAnimation)anim);
                    animationLayer.setAnimation((IAnimation)stanceAnimationPlayer);
                }
            }
        }
        catch (Exception e) {
            MushokuCraftCommon.LOGGER.error("Failed to play stance animation", (Throwable)e);
        }
    }

    private static EventResult handleSpellCastPress(Minecraft mc, boolean isMouse, int inputCode) {
        if (ClientSpellState.selectedSpell == null) {
            return EventResult.pass();
        }
        if (ClientCastState.isCasting) {
            return EventResult.interruptFalse();
        }
        String spellName = ClientSpellState.selectedSpell.getPath();
        if (spellName.equals("longsword_light") || spellName.equals("longsword_of_silence")
                || spellName.equals("north_god_feint") || spellName.equals("north_god_smoke_clones")
                || spellName.equals("water_god_tachinagi") || spellName.equals("water_god_domain")) {
            return EventResult.pass();
        }
        String staffAnim = com.mushokucraft.client.render.StaffClientHelper.getCastPlayerAnimation(mc.player);
        if (!isCharging) {
            isCharging = true;
            chargingIsMouse = isMouse;
            chargingInputCode = inputCode;
            NetworkManager.sendToServer(new StartChargePacket(ClientSpellState.selectedSpell));
            CombatInputHandler.startPlayerAnimation(CombatInputHandler.resolveCastAnimation(mc.player, ClientSpellState.selectedSpell, false));
        }
        if (staffAnim == null) {
            mc.player.swing(InteractionHand.MAIN_HAND);
        }
        return EventResult.interruptFalse();
    }

    private static EventResult handleStanceCastPress(Minecraft mc, boolean isMouse, int inputCode) {
        if (ClientSpellState.selectedSpell != null) {
            String spellName = ClientSpellState.selectedSpell.getPath();
            if (spellName.equals("longsword_light")) {
                ItemStack mainHand = mc.player.getMainHandItem();
                if (mc.player.getCooldowns().isOnCooldown(mainHand.getItem())) {
                    return EventResult.interruptFalse();
                }
                NetworkManager.sendToServer(new StartChargePacket(ClientSpellState.selectedSpell));
                mc.player.swing(InteractionHand.MAIN_HAND);
                return EventResult.interruptFalse();
            }
            if (spellName.equals("longsword_of_silence")) {
                ItemStack mainHand = mc.player.getMainHandItem();
                if (mc.player.getCooldowns().isOnCooldown(mainHand.getItem())) {
                    return EventResult.interruptFalse();
                }
                NetworkManager.sendToServer(new StartChargePacket(ClientSpellState.selectedSpell));
                CombatInputHandler.startPlayerAnimation("longsword_of_silence");
                return EventResult.interruptFalse();
            }
            if (spellName.equals("north_god_feint") || spellName.equals("north_god_smoke_clones")) {
                NetworkManager.sendToServer(new StartChargePacket(ClientSpellState.selectedSpell));
                mc.player.swing(InteractionHand.MAIN_HAND);
                return EventResult.interruptFalse();
            }
            if (spellName.equals("water_god_tachinagi") || spellName.equals("water_god_domain")) {
                ItemStack mainHand = mc.player.getMainHandItem();
                if (!(mainHand.getItem() instanceof SwordItem)) {
                    mc.player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.mushokucraft.requires_sword"), true);
                    return EventResult.interruptFalse();
                }
                if (mc.player.getCooldowns().isOnCooldown(mainHand.getItem())) {
                    return EventResult.interruptFalse();
                }
                com.mushokucraft.data.PlayerMasteryData data = com.mushokucraft.data.PlayerMasteryProvider.get(mc.player);
                if (ClientStanceState.selectedStance != SwordStyle.WATER_GOD) {
                    mc.player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.mushokucraft.requires_water_god_stance"), true);
                    return EventResult.interruptFalse();
                }
                if (data != null && data.getStanceMastery(SwordStyle.WATER_GOD) < 0.99f) {
                    mc.player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.mushokucraft.requires_max_mastery"), true);
                    return EventResult.interruptFalse();
                }
                if (spellName.equals("water_god_domain")) {
                    if (data != null && !data.hasUnlockedWaterGodDomain()) {
                        mc.player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.mushokucraft.spell_not_unlocked"), true);
                        return EventResult.interruptFalse();
                    }
                    if (data != null) {
                        float initialCost = (float) (data.getMaxMana() * com.mushokucraft.config.MushokuConfig.WATER_GOD_DOMAIN_INITIAL_MANA_PERCENT.get());
                        if (data.getMana() < initialCost) {
                            mc.player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.mushokucraft.not_enough_mana"), true);
                            return EventResult.interruptFalse();
                        }
                    }
                }

                isCharging = true;
                chargingIsMouse = isMouse;
                chargingInputCode = inputCode;
                NetworkManager.sendToServer(new StartChargePacket(ClientSpellState.selectedSpell));
                CombatInputHandler.startPlayerAnimation("water_god_stance");
                com.mushokucraft.client.render.WaterGodStanceTracker.startStance(mc.player);
                return EventResult.interruptFalse();
            }
        }
        SwordStyle stance = ClientStanceState.selectedStance;
        ItemStack mainHand = mc.player.getMainHandItem();
        if (stance == SwordStyle.WATER_GOD && com.mushokucraft.combat.SwordCombatHelper.isSword(mainHand) && !mc.player.getCooldowns().isOnCooldown(mainHand.getItem())) {
            mc.player.getCooldowns().addCooldown(mainHand.getItem(), 40);
            CombatInputHandler.playParryAnimation();
            NetworkManager.sendToServer(new TriggerParryPacket());
            return EventResult.interruptFalse();
        }
        return EventResult.pass();
    }

    private static void stopStanceAnimation() {
        if (stanceAnimationPlayer != null) {
            stanceAnimationPlayer.stop();
            stanceAnimationPlayer = null;
        }
    }
}
