package org.infernalstudios.shieldexp.test;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

public class ShieldClientTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        if (org.infernalstudios.shieldexp.compat.ModMenuIntegration.configScreenFactory(false).create(null) != null)
            throw new AssertionError("Missing Cloth Config must return no screen");
        try (TestSingleplayerContext sp = context.worldBuilder().create()) {
            sp.getConnection().waitForChunksRender();
            context.waitTicks(40);
            sp.getServer().runOnServer(server -> {
                var player = server.getPlayerList().getPlayers().getFirst();
                player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
                ShieldBehavior.cooldown(player, player.level());
                ShieldBehavior.parry(player, player.level());
                player.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
                int slot = 0;
                for (var shield : org.infernalstudios.shieldexp.init.ItemsInit.SHIELDS) {
                    player.getInventory().setItem(slot++, shield.get().getDefaultInstance());
                }
            });
            context.runOnClient(mc -> mc.gui.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)));
            context.waitTicks(10);
            context.runOnClient(mc -> mc.gui.toastManager().clear());
            context.takeScreenshot("shield-items");
            context.setScreen(() -> org.infernalstudios.shieldexp.config.ClothConfigIntegration.createScreen(null));
            context.waitTicks(10);
            context.runOnClient(mc -> mc.gui.toastManager().clear());
            context.takeScreenshot("shield-config");
            context.setScreen(() -> null);
        }
    }
}
