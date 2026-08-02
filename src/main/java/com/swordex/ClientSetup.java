package com.swordex;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScreenManager;
import net.minecraft.client.gui.screen.inventory.InventoryScreen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.text.StringTextComponent;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.lwjgl.glfw.GLFW;

public final class ClientSetup {
    private static final KeyBinding OPEN_SWORDEX = new KeyBinding(
            "key.swordex.open", GLFW.GLFW_KEY_N, "key.categories.inventory");

    private ClientSetup() {}

    public static void register(IEventBus modBus) {
        modBus.addListener(ClientSetup::onSetup);
        MinecraftForge.EVENT_BUS.addListener(ClientSetup::onClientTick);
        MinecraftForge.EVENT_BUS.addListener(ClientSetup::addInventoryButtons);
        MinecraftForge.EVENT_BUS.addListener(ClientSetup::renderOverlay);
    }

    private static void onSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            Minecraft minecraft = Minecraft.getInstance();
            SwordexLanguage.load(minecraft.gameDirectory.toPath());
            ClientRegistry.registerKeyBinding(OPEN_SWORDEX);
            ScreenManager.register(SwordexMod.GRAND_FORGE_MENU.get(), GrandForgeScreen::new);
        });
    }

    private static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft minecraft = Minecraft.getInstance();
        while (OPEN_SWORDEX.consumeClick()) {
            if (minecraft.screen instanceof SwordexGuideScreen) minecraft.setScreen(null);
            else minecraft.setScreen(new SwordexGuideScreen(minecraft.screen));
        }
    }

    private static void addInventoryButtons(GuiScreenEvent.InitGuiEvent.Post event) {
        if (!(event.getGui() instanceof InventoryScreen)) return;
        Minecraft minecraft = Minecraft.getInstance();
        int x = minecraft.getWindow().getGuiScaledWidth() / 2 + 91;
        int y = minecraft.getWindow().getGuiScaledHeight() / 2 - 82;
        event.addWidget(new Button(x, y, 126, 20,
                new StringTextComponent(SwordexLanguage.text(
                        "Справочник Swordex", "Swordex Guide")),
                button -> minecraft.setScreen(new SwordexGuideScreen(event.getGui()))));
        event.addWidget(new Button(x + 130, y, 40, 20,
                new StringTextComponent("RU"), button -> {
                    SwordexLanguage.setEnglish(false);
                    minecraft.setScreen(new SwordexGuideScreen(event.getGui()));
                }));
        event.addWidget(new Button(x + 172, y, 40, 20,
                new StringTextComponent("US"), button -> {
                    SwordexLanguage.setEnglish(true);
                    minecraft.setScreen(new SwordexGuideScreen(event.getGui()));
                }));
    }

    private static void renderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        SwordexHudRenderer.render(event.getMatrixStack(),
                event.getWindow().getGuiScaledWidth(), event.getWindow().getGuiScaledHeight());
    }
}
