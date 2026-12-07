package com.mushokucraft.neoforge;

import com.mushokucraft.client.ModClientSetup;
import com.mushokucraft.client.gui.MushokuConfigScreen;
import com.mushokucraft.client.input.CombatInputHandler;
import com.mushokucraft.client.input.MenuInputHandler;
import com.mushokucraft.client.input.ModKeybindings;
import com.mushokucraft.client.input.QteInputHandler;
import com.mushokucraft.event.ModClientEvents;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

public class NeoForgeClientInit {
    public static void init(ModContainer modContainer) {
        modContainer.registerExtensionPoint(
                IConfigScreenFactory.class,
                (IConfigScreenFactory) (container, parent) -> new MushokuConfigScreen(parent)
        );
        ModClientEvents.register();
        ModClientSetup.register();

        CombatInputHandler.register();
        MenuInputHandler.register();
        QteInputHandler.register();
        ModKeybindings.register();
    }
}
