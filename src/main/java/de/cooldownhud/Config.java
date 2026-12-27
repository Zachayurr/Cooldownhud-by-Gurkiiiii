package de.cooldownhud;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("cooldownhud.json");

    /** Position als Anteil des freien Bildschirms (0..1), passt so bei jeder Auflösung. */
    public float x = 0.5f;
    public float y = 0.65f;
    public float scale = 1.0f;
    public boolean onlyShield = false;

    public static Config INSTANCE = load();

    private static Config load() {
        if (Files.exists(FILE)) {
            try {
                Config c = GSON.fromJson(Files.readString(FILE), Config.class);
                if (c != null) return c;
            } catch (IOException | RuntimeException e) {
                System.err.println("[CooldownHUD] Config nicht lesbar: " + e);
            }
        }
        return new Config();
    }

    public void save() {
        try {
            Files.writeString(FILE, GSON.toJson(this));
        } catch (IOException e) {
            System.err.println("[CooldownHUD] Config nicht gespeichert: " + e);
        }
    }
}
