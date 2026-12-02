package com.rhs.antikb;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import org.lwjgl.glfw.GLFW;

public class AntiKbClient implements ClientModInitializer {
    private static final boolean[] held = new boolean[GLFW.GLFW_KEY_LAST + 1];

    private static boolean pressed(long win, int key) {
        boolean now = GLFW.glfwGetKey(win, key) == GLFW.GLFW_PRESS;
        boolean fired = now && !held[key];
        held[key] = now;
        return fired;
    }

    @Override
    public void onInitializeClient() {
        AntiKbConfig.load();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            AntiKbConfig.tick();

            long win = client.getWindow().getHandle();

            if (client.currentScreen == null) {
                if (pressed(win, GLFW.GLFW_KEY_K)) {
                    AntiKbConfig.enabled = !AntiKbConfig.enabled;
                }
                if (pressed(win, GLFW.GLFW_KEY_N)) {
                    client.setScreen(new AntiKbScreen(null));
                }
            } else {
                held[GLFW.GLFW_KEY_K] = GLFW.glfwGetKey(win, GLFW.GLFW_KEY_K) == GLFW.GLFW_PRESS;
                held[GLFW.GLFW_KEY_N] = GLFW.glfwGetKey(win, GLFW.GLFW_KEY_N) == GLFW.GLFW_PRESS;
            }
        });
    }
}
