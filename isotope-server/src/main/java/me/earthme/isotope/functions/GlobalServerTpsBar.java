package me.earthme.isotope.functions;

import io.papermc.paper.threadedregions.ThreadedRegionizer;
import io.papermc.paper.threadedregions.TickData;
import io.papermc.paper.threadedregions.TickRegions;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import me.earthme.isotope.config.modules.misc.TpsBarConfig;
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

import java.util.*;
import java.util.concurrent.TimeUnit;

public class GlobalServerTpsBar {
    protected static final MinecraftInternalPlugin NULL_PLUGIN = new MinecraftInternalPlugin();
    protected static final Map<UUID,BossBar> uuid2Bossbars = new HashMap<>();
    protected static volatile ScheduledTask tpsbarTask = null;
    private static final Logger logger = LogManager.getLogger();

    public static void init(){
        cancelBarUpdateTask();

        Bukkit.getGlobalRegionScheduler().runAtFixedRate(NULL_PLUGIN,c -> {
            tpsbarTask = c;
            try {
                update();
            }catch (Exception e){
                logger.error(e);
            }
        },1,TpsBarConfig.updateInterval);
    }

    public static void removeAllBars(){
        for (Map.Entry<UUID,BossBar> barEntry : uuid2Bossbars.entrySet()){
            final UUID playerUUID = barEntry.getKey();
            final BossBar tpsBar = barEntry.getValue();

            final Player targetPlayer = Bukkit.getPlayer(playerUUID);{
                if (targetPlayer != null){
                    targetPlayer.hideBossBar(tpsBar);
                }
            }
        }

        uuid2Bossbars.clear();
    }

    public static void cancelBarUpdateTask(){
        removeAllBars();

        if (tpsbarTask == null || tpsbarTask.isCancelled()){
            return;
        }

        tpsbarTask.cancel();
    }

    public static boolean isPlayerVisible(Player player){
        return ((CraftPlayer) player).getHandle().isTpsBarVisible;
    }

    public static void setVisibilityForPlayer(Player target,boolean canSee){
        ((CraftPlayer) target).getHandle().isTpsBarVisible = canSee;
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
        for (Player apiPlayer : Bukkit.getOnlinePlayers()){
            final ServerPlayer nmsPlayer = ((CraftPlayer) apiPlayer).getHandle();
            final ThreadedRegionizer.ThreadedRegion<TickRegions.TickRegionData, TickRegions.TickRegionSectionData> region = ((ServerLevel) nmsPlayer.level()).regioniser.getRegionAtUnsynchronised(nmsPlayer.sectionX,nmsPlayer.sectionZ);

            if (region == null){
                continue;
            }

            final TickData.TickReportData reportData = region.getData().getRegionSchedulingHandle().getTickReport5s(System.nanoTime());

            BossBar targetBossbar = uuid2Bossbars.get(nmsPlayer.getUUID());

            if (targetBossbar == null && isPlayerVisible(apiPlayer)){
                targetBossbar = BossBar.bossBar(Component.text(""),0.0F, BossBar.Color.valueOf(TpsBarConfig.tpsColors.get(3)), BossBar.Overlay.NOTCHED_20);
                uuid2Bossbars.put(nmsPlayer.getUUID(),targetBossbar);
                apiPlayer.showBossBar(targetBossbar);
            }

            if (reportData != null && targetBossbar != null){
                final TickData.SegmentData tpsData = reportData.tpsData().segmentAll();
                final double mspt = reportData.timePerTickData().segmentAll().average() / 1.0E6;
                updateTpsBar(tpsData.average(),mspt,targetBossbar,apiPlayer);
            }
        }
    }

    private static void updateTpsBar(double tps, double mspt, @NotNull BossBar bar, @NotNull Player player){
        bar.name(MiniMessage.miniMessage().deserialize(
                TpsBarConfig.tpsBarFormat,
                Placeholder.component("tps",getTpsComponent(tps)),
                Placeholder.component("mspt",getMsptComponent(mspt)),
                Placeholder.component("ping",getPingComponent(player.getPing())),
                Placeholder.component("chunkhot",getChunkHotComponent(player.getNearbyChunkHot()))
        ));
        bar.color(barColorFromTps(tps));
        bar.progress((float) Math.min((float)1,Math.max(mspt / 50,0)));
    }

    private static @NotNull Component getPingComponent(int ping){
        final BossBar.Color colorBukkit = barColorFromPing(ping);
        final String colorString = colorBukkit.name();

        final String content = "<%s><text></%s>";
        final String replaced = String.format(content,colorString,colorString);

        return MiniMessage.miniMessage().deserialize(replaced,Placeholder.parsed("text", String.valueOf(ping)));
    }

    private static BossBar.Color barColorFromPing(int ping){
        if (ping == -1){
            return BossBar.Color.valueOf(TpsBarConfig.pingColors.get(3));
        }

        if (ping <= 80){
            return BossBar.Color.valueOf(TpsBarConfig.pingColors.get(0));
        }

        if (ping <= 160){
            return BossBar.Color.valueOf(TpsBarConfig.pingColors.get(1));
        }

        return BossBar.Color.valueOf(TpsBarConfig.pingColors.get(2));
    }

    private static @NotNull Component getMsptComponent(double mspt){
        final BossBar.Color colorBukkit = barColorFromMspt(mspt);
        final String colorString = colorBukkit.name();

        final String content = "<%s><text></%s>";
        final String replaced = String.format(content,colorString,colorString);

        return MiniMessage.miniMessage().deserialize(replaced,Placeholder.parsed("text", String.format("%.2f", mspt)));
    }

    private static @NotNull Component getChunkHotComponent(long chunkHot){
        final BossBar.Color colorBukkit = barColorFromChunkHot(chunkHot);
        final String colorString = colorBukkit.name();

        final String content = "<%s><text></%s>";
        final String replaced = String.format(content,colorString,colorString);

        return MiniMessage.miniMessage().deserialize(replaced,Placeholder.parsed("text", String.valueOf(chunkHot)));
    }

    private static BossBar.Color barColorFromChunkHot(long chunkHot){
        if (chunkHot == -1){
            return BossBar.Color.valueOf(TpsBarConfig.chunkHotColors.get(3));
        }

        if (chunkHot <= 300000L){
            return BossBar.Color.valueOf(TpsBarConfig.chunkHotColors.get(0));
        }

        if (chunkHot <= 500000L){
            return BossBar.Color.valueOf(TpsBarConfig.chunkHotColors.get(1));
        }

        return BossBar.Color.valueOf(TpsBarConfig.chunkHotColors.get(2));
    }

    private static BossBar.Color barColorFromMspt(double mspt){
        if (mspt == -1){
            return BossBar.Color.valueOf(TpsBarConfig.tpsColors.get(3));
        }

        if (mspt <= 25){
            return BossBar.Color.valueOf(TpsBarConfig.tpsColors.get(0));
        }

        if (mspt <= 50){
            return BossBar.Color.valueOf(TpsBarConfig.tpsColors.get(1));
        }

        return BossBar.Color.valueOf(TpsBarConfig.tpsColors.get(2));
    }

    private static @NotNull Component getTpsComponent(double tps){
        final BossBar.Color colorBukkit = barColorFromTps(tps);
        final String colorString = colorBukkit.name();

        final String content = "<%s><text></%s>";
        final String replaced = String.format(content,colorString,colorString);

        return MiniMessage.miniMessage().deserialize(replaced,Placeholder.parsed("text", String.format("%.2f", tps)));
    }

    private static BossBar.Color barColorFromTps(double tps){
        if (tps == -1){
            return BossBar.Color.valueOf(TpsBarConfig.tpsColors.get(3));
        }

        if (tps >= 18){
            return BossBar.Color.valueOf(TpsBarConfig.tpsColors.get(0));
        }

        if (tps >= 15){
            return BossBar.Color.valueOf(TpsBarConfig.tpsColors.get(1));
        }

        return BossBar.Color.valueOf(TpsBarConfig.tpsColors.get(2));
    }
}
