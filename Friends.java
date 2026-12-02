package com.ezvisuals;

import com.google.gson.*;
import net.minecraft.entity.player.PlayerEntity;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/** Friend list: saved in config/ezvisuals/friends.json, shared by every config. Names are case-insensitive. */
public final class Friends {
    private Friends() {}

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Pattern NICK = Pattern.compile("[A-Za-z0-9_.]{1,24}");
    /** lower case -> name as typed */
    private static final Map<String, String> MAP = new LinkedHashMap<>();

    private static Path file() { return Config.dir().resolve("friends.json"); }

    public static boolean valid(String nick) { return nick != null && NICK.matcher(nick).matches(); }

    public static boolean is(String name) {
        return name != null && MAP.containsKey(name.toLowerCase(Locale.ROOT));
    }

    public static boolean is(PlayerEntity p) {
        return p != null && is(p.getName().getString());
    }

    /** Friend features only work while the Friends module is on. */
    public static boolean active() { return Modules.FRIENDS.enabled; }

    public static boolean isActive(PlayerEntity p) { return active() && is(p); }

    public static List<String> all() { return new ArrayList<>(MAP.values()); }

    public static int count() { return MAP.size(); }

    /** @return false if it is already in the list. */
    public static boolean add(String nick) {
        String k = nick.toLowerCase(Locale.ROOT);
        if (MAP.containsKey(k)) return false;
        MAP.put(k, nick);
        save();
        return true;
    }

    public static boolean remove(String nick) {
        boolean r = MAP.remove(nick.toLowerCase(Locale.ROOT)) != null;
        if (r) save();
        return r;
    }

    public static void clear() {
        MAP.clear();
        save();
    }

    public static void load() {
        try {
            Path f = file();
            if (!Files.exists(f)) return;
            JsonElement root = JsonParser.parseString(Files.readString(f, StandardCharsets.UTF_8));
            MAP.clear();
            JsonArray a = root.isJsonArray() ? root.getAsJsonArray() : root.getAsJsonObject().getAsJsonArray("friends");
            for (JsonElement e : a) {
                String n = e.getAsString();
                if (valid(n)) MAP.put(n.toLowerCase(Locale.ROOT), n);
            }
        } catch (Exception ignored) {}
    }

    public static void save() {
        try {
            JsonArray a = new JsonArray();
            for (String n : MAP.values()) a.add(n);
            JsonObject o = new JsonObject();
            o.add("friends", a);
            Files.writeString(file(), GSON.toJson(o), StandardCharsets.UTF_8);
        } catch (Exception ignored) {}
    }

    // ---------------- look ----------------
    public static final String[] COLOR_NAMES = {"Green", "Cyan", "Gold", "Pink", "Orange", "Theme", "Rainbow"};
    public static final int[] COLOR_SW = {0xFF5CFF7A, 0xFF3DE0FF, 0xFFFFD34D, 0xFFFF6EC7, 0xFFFF8A3D, Palette.SW_THEME, Palette.SW_RAINBOW};

    public static int color() {
        int m = Modules.FRIENDS.get("color").i();
        return switch (m) {
            case 0 -> 0xFF5CFF7A;
            case 1 -> 0xFF3DE0FF;
            case 2 -> 0xFFFFD34D;
            case 3 -> 0xFFFF6EC7;
            case 4 -> 0xFFFF8A3D;
            case 5 -> Theme.cur().accent;
            default -> GuiStyle.hsb((System.currentTimeMillis() % 4000) / 4000f, 0.65f, 1f);
        };
    }
}
