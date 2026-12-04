package me.earthme.isotope.commands;

import me.earthme.isotope.config.modules.misc.TpsBarConfig;
import me.earthme.isotope.functions.GlobalServerTpsBar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.util.RGBLike;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class TpsBarCommand extends Command {
    public TpsBarCommand(@NotNull String name) {
        super(name);
        this.setPermission("isotope.commands.tpsbar");
        this.setDescription("Show the tps and mspt through a bossbar");
        this.setUsage("/tpsbar");
    }

    @Override
    public boolean execute(@NotNull CommandSender sender, @NotNull String commandLabel, @NotNull String[] args) {
        if (!testPermission(sender)){
            return true;
        }

        if (!TpsBarConfig.tpsbarEnabled){
            sender.sendMessage(Component.text("Tpsbar was already disabled!").color(TextColor.color(255,0,0)));
            return true;
        }

        if (!(sender instanceof Player player)){
            sender.sendMessage(Component.text("Only player can use this command!").color(TextColor.color(255,0,0)));
            return true;
        }

        if (GlobalServerTpsBar.isPlayerVisible(player)) {
            player.sendMessage(Component.text("Disabled tps bar").color(TextColor.color(0,255,0)));
            GlobalServerTpsBar.setVisibilityForPlayer(player,false);
            return true;
        }

        player.sendMessage(Component.text("Enabled tps bar").color(TextColor.color(0,255,0)));
        GlobalServerTpsBar.setVisibilityForPlayer(player,true);

        return true;
    }
}
