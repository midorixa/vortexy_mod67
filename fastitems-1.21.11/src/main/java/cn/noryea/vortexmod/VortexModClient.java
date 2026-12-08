package cn.noryea.vortexmod;

import cn.noryea.vortexmod.config.VortexModConfig;
import cn.noryea.vortexmod.gui.VortexScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class VortexModClient implements ClientModInitializer {
    public static final String MOD_ID = "vortex_mod";

    @Override
    public void onInitializeClient() {
        VortexModConfig.load();

        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of(MOD_ID, "main"));
        KeyBinding openMenu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.vortex_mod.open_menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_CONTROL, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new VortexScreen(null));
                }
            }
        });

        // /vortex_mod opens the menu too. send() waits one tick so the chat screen cannot close it again.
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("vortex_mod").executes(context -> {
                    var client = context.getSource().getClient();
                    client.send(() -> client.setScreen(new VortexScreen(null)));
                    return 1;
                })));
    }
}
