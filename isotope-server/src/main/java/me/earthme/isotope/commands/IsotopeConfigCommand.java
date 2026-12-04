package me.earthme.isotope.commands;

import me.earthme.isotope.config.IsotopeConfig;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class IsotopeConfigCommand extends Command {
    public IsotopeConfigCommand(){
        super("isotopeconfig");
        this.setPermission("isotope.commands.isotopeconfig");
        this.setDescription("Manage config file");
        this.setUsage("/isotopeconfig");
    }

    @Override
    public @NotNull List<String> tabComplete(@NotNull CommandSender sender, @NotNull String alias, @NotNull String[] args, @Nullable Location location) throws IllegalArgumentException {
        final List<String> result = new ArrayList<>();

        if (args.length == 1){
            result.add("reload");
        }

        return result;
    }

    @Override
    public boolean execute(@NotNull CommandSender sender, @NotNull String commandLabel, @NotNull String[] args) {
        if (!this.testPermission(sender)){
            sender.sendMessage(Component
                    .text("No permission to execute this command!")
                    .color(TextColor.color(255,0,0))
            );
        }

        if (args.length < 1){
            sender.sendMessage(
                    Component
                            .text("Wrong use!\n")
                            .color(TextColor.color(255,0,0))
            );
            return true;
        }

        switch (args[0]){
            case "reload" -> {
                IsotopeConfig.reloadAsync().thenAccept(nullValue -> sender.sendMessage(
                        Component
                                .text("Reloaded config file!")
                                .color(TextColor.color(0,255,0))
                ));
            }

            default -> sender.sendMessage(
                    Component
                            .text("Unknown action!\n")
                            .color(TextColor.color(255,0,0))
            );
        }

        return true;
    }
}
