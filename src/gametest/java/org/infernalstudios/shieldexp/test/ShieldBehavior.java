package org.infernalstudios.shieldexp.test;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.InteractionHand;
import org.infernalstudios.shieldexp.init.ItemsInit;
import org.infernalstudios.shieldexp.config.ShieldExpansionConfig;
import org.infernalstudios.shieldexp.access.LivingEntityAccess;

public class ShieldBehavior {
    static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    static void tick(Player player) {
        if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) serverPlayer.doTick();
        else player.tick();
    }

    static void equip(Player player, Item shield) {
        player.stopUsingItem();
        player.getCooldowns().removeCooldown(player.getCooldowns().getCooldownGroup(shield.getDefaultInstance()));
        player.setItemInHand(InteractionHand.OFF_HAND, shield.getDefaultInstance());
        player.setPos(0, 100, 0);
        player.setYRot(0);
        player.setYHeadRot(0);
        player.setInvulnerableTime(0);
        player.setHealth(20);
        player.startUsingItem(InteractionHand.OFF_HAND);
    }

    static net.minecraft.world.entity.monster.zombie.Zombie attacker(ServerLevel level) {
        var mob = new net.minecraft.world.entity.monster.zombie.Zombie(level);
        mob.setPos(0, 100, 2);
        mob.setNoAi(true);
        mob.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR).setBaseValue(0);
        return mob;
    }

    public static void cooldown(Player player, ServerLevel level) {
        check(ItemsInit.WOODEN_SHIELD.get().getDefaultInstance().getMaxDamage() == 55, "Wooden durability must be 55");
        check(ItemsInit.DIAMOND_SHIELD.get().getDefaultInstance().getMaxDamage() == 363, "Diamond durability must be 363");
        var mob = attacker(level);
        equip(player, ItemsInit.WOODEN_SHIELD.get());
        for (int i = 0; i < 6; i++) tick(player);
        player.hurtServer(level, player.damageSources().mobAttack(mob), 4);
        check(player.getHealth() == 20, "Wooden shield must block damage");
        check(player.getCooldowns().isOnCooldown(player.getOffhandItem()), "Wooden off-guard cooldown missing");
        for (int i = 0; i < 19; i++) player.getCooldowns().tick();
        check(player.getCooldowns().isOnCooldown(player.getOffhandItem()), "Wooden cooldown ended before 20 ticks");
        player.getCooldowns().tick();
        check(!player.getCooldowns().isOnCooldown(player.getOffhandItem()), "Wooden cooldown must end at 20 ticks");
        equip(player, ItemsInit.DIAMOND_SHIELD.get());
        for (int i = 0; i < 6; i++) tick(player);
        player.hurtServer(level, player.damageSources().mobAttack(mob), 4);
        check(!player.getCooldowns().isOnCooldown(player.getOffhandItem()), "Diamond stamina must survive one hit");
        check(LivingEntityAccess.get(player).shieldexp$getUsedStamina() == 2, "Diamond stamina must consume two points");
        for (int i = 0; i < 2; i++) {
            player.setInvulnerableTime(0);
            player.hurtServer(level, player.damageSources().mobAttack(mob), 4);
        }
        check(player.getCooldowns().isOnCooldown(player.getOffhandItem()), "Diamond cooldown missing after three hits");
        for (int i = 0; i < 44; i++) player.getCooldowns().tick();
        check(player.getCooldowns().isOnCooldown(player.getOffhandItem()), "Diamond cooldown ended before 45 ticks");
        player.getCooldowns().tick();
        check(!player.getCooldowns().isOnCooldown(player.getOffhandItem()), "Diamond cooldown must end at 45 ticks");
    }

    public static void parry(Player player, ServerLevel level) {
        var mob = attacker(level);
        equip(player, ItemsInit.DIAMOND_SHIELD.get());
        player.hurtServer(level, player.damageSources().mobAttack(mob), 4);
        check(Math.abs(mob.getHealth() - 14.6F) < 0.001F, "Timed diamond parry must bash for 5.4 damage");
        check(player.getHealth() == 20, "Parry must block damage");
        check(!player.getCooldowns().isOnCooldown(player.getOffhandItem()), "Parry must bypass cooldown");
        check(LivingEntityAccess.get(player).shieldexp$getUsedStamina() == 0, "Parry must preserve stamina");
        mob = attacker(level);
        equip(player, ItemsInit.DIAMOND_SHIELD.get());
        for (int i = 0; i < 6; i++) tick(player);
        player.hurtServer(level, player.damageSources().mobAttack(mob), 4);
        check(mob.getHealth() == 20, "Late block must not parry-bash");
        player.stopUsingItem();
        player.setInvulnerableTime(0);
        player.hurtServer(level, player.damageSources().mobAttack(mob), 4);
        check(player.getHealth() < 20, "Unblocked attack must damage player");
        ShieldExpansionConfig.ITEM_ONLY_MODE = true;
        try {
            equip(player, Items.SHIELD);
            for (int i = 0; i < 6; i++) tick(player);
            player.hurtServer(level, player.damageSources().mobAttack(mob), 4);
            check(player.getHealth() == 20, "Vanilla shield must block after its delay");
            check(!player.getCooldowns().isOnCooldown(player.getOffhandItem()), "Vanilla control must not gain off-guard cooldown");
        } finally {
            player.stopUsingItem();
            ShieldExpansionConfig.ITEM_ONLY_MODE = false;
        }
    }
}
