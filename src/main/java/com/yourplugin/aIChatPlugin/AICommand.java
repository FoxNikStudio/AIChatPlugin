package com.yourplugin.aIChatPlugin;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class AICommand implements CommandExecutor {
    private final AIChatPlugin plugin;
    private final AIResponse aiResponse;

    public AICommand(AIChatPlugin plugin, AIResponse aiResponse) {
        this.plugin = plugin;
        this.aiResponse = aiResponse;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Эта команда только для игроков!");
            return true;
        }

        Player player = (Player) sender;

        if (args.length == 0) {
            player.sendMessage("Использование: /ai <ваш вопрос>");
            return true;
        }

        // Проверка кулдауна
        if (plugin.getConfigManager().isOnCooldown(player)) {
            long cooldown = plugin.getConfigManager().getCooldownSeconds(player);
            player.sendMessage("Подождите " + cooldown + " секунд перед следующим запросом");
            return true;
        }

        String question = String.join(" ", args);

        // Асинхронная обработка запроса
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            String response = aiResponse.getResponse(question, player);

            // Синхронная отправка ответа
            plugin.getServer().getScheduler().runTask(plugin, () -> {
                player.sendMessage(response);
            });
        });

        // Установка кулдауна
        plugin.getConfigManager().setCooldown(player);

        return true;
    }
}