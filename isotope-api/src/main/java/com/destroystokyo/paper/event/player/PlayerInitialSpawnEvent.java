package com.destroystokyo.paper.event.player;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.spigotmc.event.player.PlayerSpawnLocationEvent;

/**
 * @deprecated Use {@link PlayerSpawnLocationEvent}, Duplicate API
 */
@Deprecated(forRemoval = true) @ApiStatus.ScheduledForRemoval(inVersion = "1.21")
public class PlayerInitialSpawnEvent extends PlayerSpawnLocationEvent {

    @ApiStatus.Internal
    public PlayerInitialSpawnEvent(@NotNull Player player, @NotNull Location spawnLocation) {
        super(player, spawnLocation);
    }
}
