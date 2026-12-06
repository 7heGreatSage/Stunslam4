package com.shieldmace.combo;

import com.mojang.blaze3d.platform.InputConstants;
import com.shieldmace.ShieldMaceClient;
import com.shieldmace.config.ShieldMaceConfig;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.function.Predicate;

public class ComboManager {
    private static final ComboManager INSTANCE = new ComboManager();

    private enum Stage {
        IDLE,
        WAIT_AXE_ATTACK,
        WAIT_MACE_SWAP,
        WAIT_MACE_ATTACK,
        WAIT_RETURN_SLOT
    }

    private Stage stage = Stage.IDLE;
    private long stageDeadlineNanos = 0L;
    private Player targetPlayer = null;
    private int originalSlot = -1;

    private ComboManager() {
    }

    public static ComboManager getInstance() {
        return INSTANCE;
    }

    public boolean isComboActive() {
        return stage != Stage.IDLE;
    }

    public void reset() {
        stage = Stage.IDLE;
        stageDeadlineNanos = 0L;
        targetPlayer = null;
        originalSlot = -1;
    }

    public boolean tryStartCombo(Minecraft mc) {
        ShieldMaceConfig config = ShieldMaceConfig.get();
        if (!config.enabled || isComboActive()) {
            return false;
        }
        if (mc.player == null || mc.level == null || mc.gameMode == null || mc.screen != null) {
            return false;
        }

        LocalPlayer player = mc.player;

        // Condition 1: Falling from higher than configured blocks (default > 5.0)
        if (player.onGround() || player.fallDistance <= config.minFallDistance) {
            return false;
        }

        // Condition 2: Holding a Sword, Axe, or Spear
        ItemStack held = player.getMainHandItem();
        if (!isValidTriggerWeapon(held, config)) {
            return false;
        }

        // Condition 3: Looking at a player holding a shield up
        if (!(mc.crosshairPickEntity instanceof Player target) || !target.isAlive()) {
            return false;
        }
        if (!isTargetHoldingShield(target, config)) {
            return false;
        }

        // Verify we have valid swap targets before intercepting
        int axeSlot = findTargetSlot(mc, ShieldMaceClient.AXE_SWAP_KEY, stack -> stack.is(ItemTags.AXES), config.swapMode);
        int maceSlot = findTargetSlot(mc, ShieldMaceClient.MACE_SWAP_KEY, stack -> stack.is(Items.MACE), config.swapMode);
        if (axeSlot == -1 || maceSlot == -1) {
            return false;
        }

        this.originalSlot = player.getInventory().getSelectedSlot();
        this.targetPlayer = target;

        // Step 1: Swap to Axe (MB5 keybind by default)
        selectHotbarSlot(mc, axeSlot, ShieldMaceClient.AXE_SWAP_KEY);

        if (config.axeAttackDelayMs <= 0) {
            executeAxeBreakAndAdvance(mc, config);
        } else {
            stage = Stage.WAIT_AXE_ATTACK;
            stageDeadlineNanos = System.nanoTime() + config.axeAttackDelayMs * 1_000_000L;
        }

        return true;
    }

    public void onFrame(Minecraft mc) {
        if (stage == Stage.IDLE) {
            return;
        }
        if (mc.player == null || mc.level == null || mc.gameMode == null || targetPlayer == null || !targetPlayer.isAlive()) {
            reset();
            return;
        }

        long now = System.nanoTime();
        if (now < stageDeadlineNanos) {
            return;
        }

        ShieldMaceConfig config = ShieldMaceConfig.get();

        switch (stage) {
            case WAIT_AXE_ATTACK -> executeAxeBreakAndAdvance(mc, config);
            case WAIT_MACE_SWAP -> executeMaceSwapAndAdvance(mc, config);
            case WAIT_MACE_ATTACK -> executeMaceAttackAndAdvance(mc, config);
            case WAIT_RETURN_SLOT -> {
                if (originalSlot >= 0 && originalSlot < 9) {
                    mc.player.getInventory().setSelectedSlot(originalSlot);
                }
                reset();
            }
            case IDLE -> {
            }
        }
    }

    private void executeAxeBreakAndAdvance(Minecraft mc, ShieldMaceConfig config) {
        performAttack(mc, targetPlayer);

        if (config.axeToMaceDelayMs <= 0) {
            executeMaceSwapAndAdvance(mc, config);
        } else {
            stage = Stage.WAIT_MACE_SWAP;
            stageDeadlineNanos = System.nanoTime() + config.axeToMaceDelayMs * 1_000_000L;
        }
    }

    private void executeMaceSwapAndAdvance(Minecraft mc, ShieldMaceConfig config) {
        int maceSlot = findTargetSlot(mc, ShieldMaceClient.MACE_SWAP_KEY, stack -> stack.is(Items.MACE), config.swapMode);
        if (maceSlot == -1) {
            reset();
            return;
        }

        selectHotbarSlot(mc, maceSlot, ShieldMaceClient.MACE_SWAP_KEY);
        stage = Stage.WAIT_MACE_ATTACK;
        stageDeadlineNanos = System.nanoTime() + config.maceAttackDelayMs * 1_000_000L;
    }

    private void executeMaceAttackAndAdvance(Minecraft mc, ShieldMaceConfig config) {
        performAttack(mc, targetPlayer);

        if (config.returnToOriginalSlot && originalSlot >= 0 && originalSlot < 9) {
            stage = Stage.WAIT_RETURN_SLOT;
            stageDeadlineNanos = System.nanoTime() + config.returnSlotDelayMs * 1_000_000L;
        } else {
            reset();
        }
    }

    private void performAttack(Minecraft mc, Player target) {
        if (mc.player == null || mc.gameMode == null) {
            return;
        }
        Player attackTarget = (mc.crosshairPickEntity instanceof Player p && p.isAlive()) ? p : target;
        if (attackTarget != null && attackTarget.isAlive()) {
            mc.gameMode.attack(mc.player, attackTarget);
            mc.player.swing(InteractionHand.MAIN_HAND);
        }
    }

    private boolean isValidTriggerWeapon(ItemStack stack, ShieldMaceConfig config) {
        if (stack.isEmpty()) {
            return false;
        }
        if (config.triggerOnSword && stack.is(ItemTags.SWORDS)) {
            return true;
        }
        if (config.triggerOnAxe && stack.is(ItemTags.AXES)) {
            return true;
        }
        return config.triggerOnSpear && stack.is(ItemTags.SPEARS);
    }

    private boolean isTargetHoldingShield(Player target, ShieldMaceConfig config) {
        if (target.isBlocking()) {
            return true;
        }
        if (!config.requireActiveBlocking) {
            return target.getMainHandItem().is(Items.SHIELD) || target.getOffhandItem().is(Items.SHIELD);
        }
        return false;
    }

    private int findTargetSlot(Minecraft mc, KeyMapping keybind, Predicate<ItemStack> itemPredicate, ShieldMaceConfig.SwapMode mode) {
        if (mc.player == null) {
            return -1;
        }
        Inventory inv = mc.player.getInventory();

        // 1. Check vanilla hotbar keybinds matching our configured keybind (e.g., MB5 or R)
        if (mode == ShieldMaceConfig.SwapMode.KEYBIND_ONLY || mode == ShieldMaceConfig.SwapMode.KEYBIND_WITH_HOTBAR_FALLBACK) {
            InputConstants.Key targetKey = KeyBindingHelper.getBoundKeyOf(keybind);
            if (targetKey != InputConstants.UNKNOWN) {
                KeyMapping[] hotbarKeys = mc.options.keyHotbarSlots;
                for (int i = 0; i < Math.min(9, hotbarKeys.length); i++) {
                    InputConstants.Key hotbarKey = KeyBindingHelper.getBoundKeyOf(hotbarKeys[i]);
                    if (hotbarKey.equals(targetKey)) {
                        return i;
                    }
                }
            }
            if (mode == ShieldMaceConfig.SwapMode.KEYBIND_ONLY) {
                return -1;
            }
        }

        // 2. Fallback / Auto-find in hotbar slots 0-8
        for (int i = 0; i < 9; i++) {
            if (itemPredicate.test(inv.getItem(i))) {
                return i;
            }
        }
        return -1;
    }

    private void selectHotbarSlot(Minecraft mc, int slot, KeyMapping keybind) {
        if (mc.player == null || slot < 0 || slot >= 9) {
            return;
        }
        mc.player.getInventory().setSelectedSlot(slot);
        InputConstants.Key key = KeyBindingHelper.getBoundKeyOf(keybind);
        if (key != InputConstants.UNKNOWN) {
            KeyMapping.click(key);
        }
    }
}
