package com.ezvisuals;

import com.ezvisuals.mixin.MinecraftClientAccessor;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.session.Session;
import net.minecraft.util.Uuids;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.regex.Pattern;

/** Offline nickname switcher (works on cracked / offline-mode servers). Saved in config/ezvisuals/alts.json. */
public final class AltManager {
    private AltManager() {}

    public static final List<String> ALTS = new ArrayList<>();
    private static final Pattern NAME = Pattern.compile("[A-Za-z0-9_]{3,16}");
    private static boolean loaded;

    private static Path file() { return Config.dir().resolve("alts.json"); }

    public static void load() {
        if (loaded) return;
        loaded = true;
        try {
            Path f = file();
            if (!Files.exists(f)) return;
            JsonObject o = JsonParser.parseString(Files.readString(f)).getAsJsonObject();
            for (var e : o.getAsJsonArray("alts")) {
                String n = e.getAsString();
                if (NAME.matcher(n).matches() && !ALTS.contains(n)) ALTS.add(n);
            }
        } catch (Exception ignored) {}
    }

    public static void save() {
        try {
            JsonObject o = new JsonObject();
            JsonArray a = new JsonArray();
            for (String n : ALTS) a.add(n);
            o.add("alts", a);
            Files.writeString(file(), new Gson().toJson(o));
        } catch (Exception ignored) {}
    }

    public static boolean valid(String n) { return n != null && NAME.matcher(n).matches(); }

    /** @return null when added, otherwise the reason it was refused. */
    public static String add(String n) {
        n = n == null ? "" : n.trim();
        if (!valid(n)) return "Nickname: 3-16 characters, letters, digits and _";
        for (String x : ALTS) if (x.equalsIgnoreCase(n)) return "Already in the list";
        ALTS.add(n);
        save();
        return null;
    }

    public static void remove(String n) { ALTS.remove(n); save(); }

    public static String random() {
        String[] a = {"Shadow", "Frost", "Nova", "Pixel", "Ender", "Blaze", "Ghost", "Storm", "Zero", "Lunar"};
        String[] b = {"Wolf", "Fox", "Hunter", "Rider", "Knight", "Walker", "Byte", "Mage", "Raven", "Spark"};
        Random r = new Random();
        return a[r.nextInt(a.length)] + b[r.nextInt(b.length)] + (10 + r.nextInt(90));
    }

    public static String current() {
        return MinecraftClient.getInstance().getSession().getUsername();
    }

    /** Switches the nickname (offline UUID). @return null on success or an error text. */
    public static String login(String name) {
        if (!valid(name)) return "Bad nickname";
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world != null) return "Leave the world first";
        try {
            Session s = new Session(name, Uuids.getOfflinePlayerUuid(name), "", Optional.empty(), Optional.empty(), Session.AccountType.MOJANG);
            ((MinecraftClientAccessor) mc).ezv$setSession(s);
            return null;
        } catch (Throwable t) {
            return "Could not switch: " + t.getClass().getSimpleName();
        }
    }
}
