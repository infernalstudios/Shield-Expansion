package org.infernalstudios.shieldexp.compat;

import net.fabricmc.loader.api.FabricLoader;

import org.infernalstudios.shieldexp.config.ClothConfigIntegration;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

public class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return configScreenFactory(FabricLoader.getInstance().isModLoaded("cloth-config"));
    }

    public static ConfigScreenFactory<?> configScreenFactory(boolean clothConfigLoaded) {
        if (!clothConfigLoaded) return parent -> null;
        return ClothConfigIntegration::createScreen;
    }
}