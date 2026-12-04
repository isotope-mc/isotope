package me.earthme.isotope.functions;

import io.papermc.paper.threadedregions.ThreadedRegionizer;
import io.papermc.paper.threadedregions.TickRegions;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import me.earthme.isotope.config.modules.misc.MembarConfig;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.craftbukkit.scheduler.MinecraftInternalPlugin;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryUsage;
import java.util.*;

public class GlobalServerMemoryBar {
    protected static final MinecraftInternalPlugin NULL_PLUGIN = new MinecraftInternalPlugin();
    protected static final Map<UUID, BossBar> uuid2Bossbars = new HashMap<>();
    protected static volatile ScheduledTask membarTask = null;
    private static final Logger logger = LogManager.getLogger();

    public static void init(){
        cancelBarUpdateTask();

        Bukkit.getGlobalRegionScheduler().runAtFixedRate(NULL_PLUGIN, c -> {
            membarTask = c;
            try {
                update();
            }catch (Exception e){
                logger.error(e);
            }
        },1, MembarConfig.updateInterval);
    }

    public static void removeAllBars(){
        for (Map.Entry<UUID,BossBar> barEntry : uuid2Bossbars.entrySet()){
            final UUID playerUUID = barEntry.getKey();
            final BossBar memBar = barEntry.getValue();

            final Player targetPlayer = Bukkit.getPlayer(playerUUID);{
                if (targetPlayer != null){
                    targetPlayer.hideBossBar(memBar);
                }
            }
        }

        uuid2Bossbars.clear();
    }

    public static void cancelBarUpdateTask(){
        removeAllBars();

        if (membarTask == null || membarTask.isCancelled()){
            return;
        }

        membarTask.cancel();
    }

    public static boolean isPlayerVisible(Player player){
        return ((CraftPlayer) player).getHandle().isMemBarVisible;
    }

    public static void setVisibilityForPlayer(Player target,boolean canSee){
        ((CraftPlayer) target).getHandle().isMemBarVisible = canSee;
    }

    private static void update(){
        updateBarValues();
        cleanUpPlayers();
    }

    private static void cleanUpPlayers(){
        final List<UUID> toRemove = new ArrayList<>();

        for (Map.Entry<UUID,BossBar> bossBarEntry : uuid2Bossbars.entrySet()){
            final UUID uuid = bossBarEntry.getKey();
            boolean shouldRemove = true;

            final Player target = Bukkit.getPlayer(uuid);
            if (target != null){
                shouldRemove = !isPlayerVisible(target);
            }

            if (shouldRemove){
                toRemove.add(uuid);
            }
        }

        for (UUID uuid : toRemove){
            final BossBar removed =  uuid2Bossbars.remove(uuid);
            if (removed != null){
                final Player targetPlayer = Bukkit.getPlayer(uuid);
                if (targetPlayer != null){
                    targetPlayer.hideBossBar(removed);
                }
            }
        }
    }

    private static void updateBarValues(){
        MemoryUsage heap = ManagementFactory.getMemoryMXBean().getHeapMemoryUsage();

        long used = heap.getUsed();
        long xmx = heap.getMax();



        for (Player apiPlayer : Bukkit.getOnlinePlayers()){
            final ServerPlayer nmsPlayer = ((CraftPlayer) apiPlayer).getHandle();
            final ThreadedRegionizer.ThreadedRegion<TickRegions.TickRegionData, TickRegions.TickRegionSectionData> region = ((ServerLevel) nmsPlayer.level()).regioniser.getRegionAtUnsynchronised(nmsPlayer.sectionX,nmsPlayer.sectionZ);

            if (region == null){
                continue;
            }

            BossBar targetBossbar = uuid2Bossbars.get(nmsPlayer.getUUID());

            if (targetBossbar == null && isPlayerVisible(apiPlayer)){
                targetBossbar = BossBar.bossBar(Component.text(""),0.0F, BossBar.Color.valueOf(MembarConfig.memColors.get(3)), BossBar.Overlay.NOTCHED_20);
                uuid2Bossbars.put(nmsPlayer.getUUID(),targetBossbar);
                apiPlayer.showBossBar(targetBossbar);
            }

            if (targetBossbar != null){
                updateMembar(targetBossbar,used,xmx);
            }
        }
    }

    private static void updateMembar(@NotNull BossBar bar, long used, long xmx){
        double percent = Math.max(Math.min((float) used / xmx, 1.0F), 0.0F);
        bar.name(MiniMessage.miniMessage().deserialize(
                MembarConfig.memBarFormat,
                Placeholder.component("used", getMemoryComponent(used,xmx)),
                Placeholder.component("available",getMaxMemComponent(xmx))
        ));
        bar.color(barColorFromMemory(percent));
        bar.progress((float) percent);
    }

    private static @NotNull Component getMaxMemComponent(double max){
        final BossBar.Color colorBukkit = BossBar.Color.GREEN;
        final String colorString = colorBukkit.name();

        final String content = "<%s><text></%s>";
        final String replaced = String.format(content,colorString,colorString);

        return MiniMessage.miniMessage().deserialize(replaced,Placeholder.parsed("text", String.format("%.2f", (double)max / (1024 * 1024))));
    }

    private static @NotNull Component getMemoryComponent(long used,long max){
        final BossBar.Color colorBukkit = barColorFromMemory(Math.max(Math.min((float) used / max, 1.0F), 0.0F));
        final String colorString = colorBukkit.name();

        final String content = "<%s><text></%s>";
        final String replaced = String.format(content,colorString,colorString);

        return MiniMessage.miniMessage().deserialize(replaced,Placeholder.parsed("text", String.format("%.2f", (double)used / (1024 * 1024))));
    }

    private static BossBar.Color barColorFromMemory(double memPercent){
        if (memPercent == -1){
            return BossBar.Color.valueOf(MembarConfig.memColors.get(3));
        }

        if (memPercent <= 50){
            return BossBar.Color.valueOf(MembarConfig.memColors.get(0));
        }

        if (memPercent <= 70){
            return BossBar.Color.valueOf(MembarConfig.memColors.get(1));
        }

        return BossBar.Color.valueOf(MembarConfig.memColors.get(2));
    }
}
