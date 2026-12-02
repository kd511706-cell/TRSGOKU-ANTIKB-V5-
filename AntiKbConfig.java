package com.void.antikb;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

public final class AntiKbConfig {
    public static final double DEFAULT_SCALE = 0.92;
    public static boolean enabled = true;
    public static double scale = DEFAULT_SCALE;
    private static final Map<String, Profile> profiles = new HashMap<>();
    private static String lastServer = null;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve(".netcache");

    public static final class Profile {
        public boolean enabled = true;
        public double scale = DEFAULT_SCALE;
        public Profile() {}
        public Profile(boolean e, double s) { enabled = e; scale = s; }
    }
    public static double effectiveScale() { return enabled ? scale : 1.0; }
    public static String currentServerKey() {
        var mc = MinecraftClient.getInstance();
        if (mc.getCurrentServerEntry() != null) {
            String addr = mc.getCurrentServerEntry().address;
            if (addr != null && !addr.isBlank()) return addr;
        }
        return mc.isInSingleplayer() ? "singleplayer" : "unknown";
    }
    public static void load() {
        try {
            if (Files.exists(FILE)) {
                Type t = new TypeToken<Map<String, Profile>>(){}.getType();
                Map<String, Profile> read = GSON.fromJson(Files.readString(FILE), t);
                if (read != null) {
                    profiles.clear();
                    read.forEach((k, v) -> profiles.put(new String(Base64.getDecoder().decode(k), StandardCharsets.UTF_8), v));
                }
            }
        } catch (Exception e) { System.err.println("[netlib] load failed: " + e); }
    }
    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Map<String, Profile> enc = new HashMap<>();
            profiles.forEach((k, v) -> enc.put(Base64.getEncoder().encodeToString(k.getBytes(StandardCharsets.UTF_8)), v));
            Files.writeString(FILE, GSON.toJson(enc));
        } catch (IOException e) { System.err.println("[netlib] save failed: " + e); }
    }
    public static void tick() {
        String key = currentServerKey();
        if (key.equals(lastServer)) return;
        lastServer = key;
        Profile p = profiles.get(key);
        if (p != null) { enabled = p.enabled; scale = p.scale; }
        else { enabled = true; scale = DEFAULT_SCALE; }
    }
    public static void saveCurrentProfile() {
        profiles.put(currentServerKey(), new Profile(enabled, scale));
        save();
    }
    public static boolean hasProfileForCurrent() { return profiles.containsKey(currentServerKey()); }
}
