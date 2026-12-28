package com.example.quickhud;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class QuickHud implements ClientModInitializer {
    public static final String[] NAMES = {"Coordinates", "Direction", "FPS", "World time"};
    public static final boolean[] ENABLED = {true, true, true, false};
    public static KeyBinding openKey;
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("quickhud.properties");

    @Override
    public void onInitializeClient() {
        load();
        openKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Open Quick HUD", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_ALT,
                KeyBinding.Category.create(Identifier.of("quickhud", "main"))));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new HudScreen());
            }
        });
        HudElementRegistry.addLast(Identifier.of("quickhud", "hud"), (context, tickCounter) -> render(context));
    }

    private static void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.options.hudHidden
                || client.getDebugHud().shouldShowDebugHud()) return;

        List<String> lines = new ArrayList<>();
        if (ENABLED[0]) lines.add("XYZ: " + client.player.getBlockX() + " " + client.player.getBlockY() + " " + client.player.getBlockZ());
        if (ENABLED[1]) lines.add("Facing: " + client.player.getHorizontalFacing().asString());
        if (ENABLED[2]) lines.add("FPS: " + client.getCurrentFps());
        if (ENABLED[3]) {
            long t = (client.world.getTimeOfDay() + 6000) % 24000;
            lines.add(String.format("Time: %02d:%02d", t / 1000, (t % 1000) * 60 / 1000));
        }
        int y = 5;
        for (String line : lines) {
            context.drawTextWithShadow(client.textRenderer, line, 5, y, 0xFFFFFFFF);
            y += 11;
        }
    }

    private static void load() {
        if (!Files.exists(FILE)) return;
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(FILE)) {
            p.load(r);
            for (int i = 0; i < NAMES.length; i++) {
                ENABLED[i] = Boolean.parseBoolean(p.getProperty(NAMES[i], String.valueOf(ENABLED[i])));
            }
        } catch (IOException e) {
            System.err.println("Quick HUD could not load settings: " + e);
        }
    }

    public static void save() {
        Properties p = new Properties();
        for (int i = 0; i < NAMES.length; i++) p.setProperty(NAMES[i], String.valueOf(ENABLED[i]));
        try (Writer w = Files.newBufferedWriter(FILE)) {
            p.store(w, "Quick HUD");
        } catch (IOException e) {
            System.err.println("Quick HUD could not save settings: " + e);
        }
    }
}
