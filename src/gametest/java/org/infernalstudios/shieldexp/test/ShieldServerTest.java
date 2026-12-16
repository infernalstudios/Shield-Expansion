package org.infernalstudios.shieldexp.test;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.GameType;

public class ShieldServerTest {
    @GameTest
    public void shieldComponents(GameTestHelper helper) {
        for (var supplier : org.infernalstudios.shieldexp.init.ItemsInit.SHIELDS) {
            var stack = supplier.get().getDefaultInstance();
            if (!stack.isValidRepairItem(net.minecraft.world.item.Items.OAK_PLANKS.getDefaultInstance()))
                throw new AssertionError("Shield must accept planks for anvil repair");
            var equippable = stack.get(net.minecraft.core.component.DataComponents.EQUIPPABLE);
            if (equippable == null || equippable.slot() != net.minecraft.world.entity.EquipmentSlot.OFFHAND)
                throw new AssertionError("Shield must equip in offhand");
            if (stack.get(net.minecraft.core.component.DataComponents.BLOCKS_ATTACKS).blockDelaySeconds() != 0.25F)
                throw new AssertionError("Item-only mode must retain five-tick blocking delay");
        }
        helper.succeed();
    }

    @GameTest
    public void blockingDelayModes(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        ShieldBehavior.equip(player, org.infernalstudios.shieldexp.init.ItemsInit.DIAMOND_SHIELD.get());
        ShieldBehavior.check(player.getItemBlockingWith() != null, "Normal mode must block immediately");
        org.infernalstudios.shieldexp.config.ShieldExpansionConfig.ITEM_ONLY_MODE = true;
        try {
            ShieldBehavior.equip(player, org.infernalstudios.shieldexp.init.ItemsInit.DIAMOND_SHIELD.get());
            for (int i = 0; i < 5; i++) {
                ShieldBehavior.check(player.getItemBlockingWith() == null, "Item-only mode must wait five ticks");
                ShieldBehavior.tick(player);
            }
            ShieldBehavior.check(player.getItemBlockingWith() != null, "Item-only mode must block after five ticks");
        } finally {
            player.stopUsingItem();
            org.infernalstudios.shieldexp.config.ShieldExpansionConfig.ITEM_ONLY_MODE = false;
        }
        helper.succeed();
    }

    @GameTest
    public void ordinaryDeflection(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        for (int yaw : new int[] {0, 180}) {
            ShieldBehavior.equip(player, org.infernalstudios.shieldexp.init.ItemsInit.DIAMOND_SHIELD.get());
            player.setYRot(yaw);
            player.setYHeadRot(yaw);
            for (int i = 0; i < 6; i++) ShieldBehavior.tick(player);
            var access = org.infernalstudios.shieldexp.access.LivingEntityAccess.get(player);
            ShieldBehavior.check(access.shieldexp$getParryWindow() == 0, "Deflection must be outside parry window");
            var projectile = new net.minecraft.world.entity.projectile.arrow.Arrow(
                helper.getLevel(), 0, 100, 0, net.minecraft.world.item.Items.ARROW.getDefaultInstance(), null);
            var facing = player.getLookAngle();
            projectile.setPos(player.position().add(facing.scale(2)));
            var velocity = new net.minecraft.world.phys.Vec3(0.3, -0.4, yaw == 0 ? -0.8 : 0.8);
            projectile.setDeltaMovement(velocity);
            ShieldBehavior.check(org.infernalstudios.shieldexp.events.ShieldEvents.onProjectileImpact(player, projectile),
                "Ordinary projectile must be blocked in both directions");
            var reversed = projectile.getDeltaMovement();
            ShieldBehavior.check(reversed.subtract(velocity.scale(-0.1)).lengthSqr() < 1.0E-10,
                "Ordinary deflection must reverse every velocity component");
        }
        helper.succeed();
    }

    @GameTest
    public void tierCooldowns(GameTestHelper helper) {
        ShieldBehavior.cooldown(helper.makeMockPlayer(GameType.SURVIVAL), helper.getLevel());
        helper.succeed();
    }

    @GameTest
    public void parryTiming(GameTestHelper helper) {
        ShieldBehavior.parry(helper.makeMockPlayer(GameType.SURVIVAL), helper.getLevel());
        helper.succeed();
    }
}
