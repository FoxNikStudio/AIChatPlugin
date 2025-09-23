package com.yourplugin.aIChatPlugin;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import java.util.HashMap;
import java.util.Map;

public class ConfigManager {
    private final AIChatPlugin plugin;
    private final Map<Player, Long> cooldowns = new HashMap<>();
    private FileConfiguration config;

    public ConfigManager(AIChatPlugin plugin) {
        this.plugin = plugin;
        this.config = plugin.getConfig();
    }

    public void reloadConfig() {
        plugin.reloadConfig();
        config = plugin.getConfig();
    }

    public String getApiUrl() {
        return config.getString("api.url", "https://api.openai.com/v1/completions");
    }

    public String getApiKey() {
        return config.getString("api.key", "your-api-key-here");
    }

    public String getModel() {
        return config.getString("api.model", "text-davinci-003");
    }

    public int getMaxTokens() {
        return config.getInt("api.max_tokens", 150);
    }

    public double getTemperature() {
        return config.getDouble("api.temperature", 0.7);
    }

    public int getCooldownTime() {
        return config.getInt("cooldown.seconds", 30);
    }

    public boolean isOnCooldown(Player player) {
        if (!cooldowns.containsKey(player)) return false;

        long currentTime = System.currentTimeMillis();
        long lastRequest = cooldowns.get(player);
        long cooldownTime = getCooldownTime() * 1000L;

        return (currentTime - lastRequest) < cooldownTime;
    }

    public long getCooldownSeconds(Player player) {
        if (!cooldowns.containsKey(player)) return 0;

        long currentTime = System.currentTimeMillis();
        long lastRequest = cooldowns.get(player);
        long cooldownTime = getCooldownTime() * 1000L;
        long remaining = cooldownTime - (currentTime - lastRequest);

        return remaining / 1000;
    }

    public void setCooldown(Player player) {
        cooldowns.put(player, System.currentTimeMillis());
    }
}