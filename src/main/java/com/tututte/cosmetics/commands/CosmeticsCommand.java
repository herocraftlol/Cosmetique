package com.tututte.cosmetics.commands;

import com.tututte.cosmetics.CosmeticsPlugin;
import com.tututte.cosmetics.gui.CosmeticsMenuFactory;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class CosmeticsCommand implements CommandExecutor {

    private final CosmeticsPlugin plugin;

    public CosmeticsCommand(CosmeticsPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("Cette commande est reservee aux joueurs.", NamedTextColor.RED));
            return true;
        }

        player.openInventory(CosmeticsMenuFactory.buildMainMenu(player));
        return true;
    }
}
