package com.tututte.cosmetics.commands;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class HatCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("Cette commande est reservee aux joueurs.", NamedTextColor.RED));
            return true;
        }

        if (!player.hasPermission("cosmetics.hat")) {
            player.sendMessage(Component.text("Tu n'as pas la permission d'utiliser cette commande.", NamedTextColor.RED));
            return true;
        }

        ItemStack handItem = player.getInventory().getItemInMainHand();
        if (handItem.getType() == Material.AIR) {
            player.sendMessage(Component.text("Tu dois tenir un item en main pour l'utiliser comme chapeau.", NamedTextColor.RED));
            return true;
        }

        ItemStack currentHelmet = player.getInventory().getHelmet();
        ItemStack newHat = handItem.clone();
        newHat.setAmount(1);

        player.getInventory().setHelmet(newHat);

        // Si un seul item en main, on le retire ; sinon on decremente juste la stack
        if (handItem.getAmount() <= 1) {
            player.getInventory().setItemInMainHand(currentHelmet);
        } else {
            handItem.setAmount(handItem.getAmount() - 1);
            if (currentHelmet != null && currentHelmet.getType() != Material.AIR) {
                player.getInventory().addItem(currentHelmet);
            }
        }

        player.sendMessage(Component.text("Chapeau equipe !", NamedTextColor.GREEN));
        return true;
    }
}
