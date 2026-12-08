package cn.noryea.vortexmod.gui;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/** Adds the "Configure" button in Mod Menu. Only loaded when Mod Menu is installed. */
public class VortexModModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return VortexScreen::new;
    }
}
