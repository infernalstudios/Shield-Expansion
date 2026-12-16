package org.infernalstudios.shieldexp.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.client.Minecraft;
import org.infernalstudios.shieldexp.events.ClientEvents;
import org.infernalstudios.shieldexp.events.TooltipEvents;
import org.infernalstudios.shieldexp.platform.Services;

public class ShieldExpansionModClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientEvents.copyOptionalResourcePackIfMissing();

        ItemTooltipCallback.EVENT.register((stack, context, type, lines) ->
                TooltipEvents.addTooltip(stack, Minecraft.getInstance().player, lines));

        // Better Combat has no 26.4 release. Its integration source is retained.
    }
}