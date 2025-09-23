package com.yourplugin.aIChatPlugin;

import org.bukkit.plugin.java.JavaPlugin;

public class AIChatPlugin extends JavaPlugin {
    private ConfigManager configManager;
    private AIResponse aiResponse;

    @Override
    public void onEnable() {
        // Создание конфига если его нет
        saveDefaultConfig();

        configManager = new ConfigManager(this);
        aiResponse = new AIResponse(configManager);

        // Регистрация команды
        getCommand("ai").setExecutor(new AICommand(this, aiResponse));

        getLogger().info("AIChatPlugin успешно запущен!");
    }

    @Override
    public void onDisable() {
        getLogger().info("AIChatPlugin отключен");
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }
}