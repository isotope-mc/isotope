package me.earthme.isotope.utils;

import com.google.common.collect.Maps;
import io.papermc.paper.threadedregions.ThreadedRegionizer;
import io.papermc.paper.threadedregions.TickRegionScheduler;
import io.papermc.paper.util.StacktraceDeobfuscator;
import me.earthme.isotope.config.modules.misc.WatchdogConfig;
import net.minecraft.server.MinecraftServer;
import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class IsotopeWatchDog {
    private static final Object keepaliveDataLock = new Object();
    private static Pair<Thread,Long> globalRegionLastKeepalive = null;
    private static final Map<Thread,Pair<ThreadedRegionizer.ThreadedRegion<?,?>,Long>> otherTickRegionKeepalive = Maps.newHashMap();
    private static final Executor checkTimer = CompletableFuture.delayedExecutor(50, TimeUnit.MILLISECONDS,Executors.newSingleThreadExecutor());
    private static final Logger logger = MinecraftServer.LOGGER;
    private static int tickCount = 0;
    private static volatile boolean runScheduleNext = true;

    public static void boot(){
        if (!WatchdogConfig.enabled){
            return;
        }

        runCheck();
    }

    private static void scheduleCheck(){
        checkTimer.execute(IsotopeWatchDog::runCheck);
    }

    public static void stopTicking(){
        runScheduleNext = false;
    }

    private static void runCheck(){
        try {
            if (MinecraftServer.getServer().isStopped() || !runScheduleNext){
                return;
            }

            tickCount++;

            final List<Pair<Thread,Long>> threadsToWarn = new ArrayList<>();
            final long currentTimeNano = System.nanoTime();
            boolean shouldStopServer = false;

            synchronized (keepaliveDataLock){
                if (globalRegionLastKeepalive != null){
                    final Thread lastGlobalRegionThread = globalRegionLastKeepalive.getLeft();
                    final long lastTicked = globalRegionLastKeepalive.getRight();

                    final long timeEscaped = currentTimeNano - lastTicked;

                    if (timeEscaped >= WatchdogConfig.warnPeriodTicks * 50 * 1000 * 1000){
                        threadsToWarn.add(Pair.of(lastGlobalRegionThread,timeEscaped));
                    }
                }

                for (Map.Entry<Thread,Pair<ThreadedRegionizer.ThreadedRegion<?,?>,Long>> tickData : otherTickRegionKeepalive.entrySet()){
                    final Thread targetThread = tickData.getKey();
                    final Pair<ThreadedRegionizer.ThreadedRegion<?, ?>, Long> keepaliveData = tickData.getValue();
                    final long lastKeepalive = keepaliveData.getRight();

                    final long timeEscaped = currentTimeNano - lastKeepalive;

                    if (timeEscaped >= WatchdogConfig.warnPeriodTicks * 50 * 1000 * 1000){
                        threadsToWarn.add(Pair.of(targetThread,timeEscaped));
                    }
                }

                for(Pair<Thread,Long> warnInfo : threadsToWarn){
                    final Thread targetThread = warnInfo.getLeft();
                    final long timeEscaped = warnInfo.getRight();

                    final ThreadedRegionizer.ThreadedRegion<?,?> targetRegion = targetThread == globalRegionLastKeepalive.getKey() ? null : otherTickRegionKeepalive.get(targetThread).getLeft();

                    if (tickCount % WatchdogConfig.warnPeriodTicks == 0){
                        dumpSingleRegion(targetThread,targetRegion,timeEscaped);
                    }

                    if (timeEscaped > WatchdogConfig.timeOutTicks * 50 * 1000 * 1000){
                        shouldStopServer = true;
                        runScheduleNext = false;
                    }
                }

                if (shouldStopServer){
                    MinecraftServer.getServer().stopServer();
                }
            }
        }finally {
            if (runScheduleNext){
                scheduleCheck();
            }
        }
    }

    private static void dumpSingleRegion(@NotNull Thread thread, @Nullable ThreadedRegionizer.ThreadedRegion<?,?> region,long timeEscaped){
        final StringBuilder messageBuilder = new StringBuilder();
        messageBuilder.append("====================================").append("\n");
        messageBuilder.append("There is a single region that has no responding in " + TimeUnit.NANOSECONDS.toSeconds(timeEscaped) + " seconds!").append("\n");
        messageBuilder.append("If you believe this is a bug,please send it to github issue after checking your plugins!").append("\n");
        messageBuilder.append("Tick Region: ").append(region == null ? "Global Region" : "ChunkX(Center): " + region.getCenterChunk().x + " ChunkZ(Center): " + region.getCenterChunk().z).append("\n");
        messageBuilder.append("Thread Name: ").append(thread.getName()).append("\n");
        messageBuilder.append("Thread Id: ").append(thread.getId()).append("\n");

        final ThreadInfo targetThreadInfo = ManagementFactory.getThreadMXBean().getThreadInfo(thread.getId());

        messageBuilder.append("Is Suspend: ").append(targetThreadInfo.isSuspended()).append("\n");
        messageBuilder.append("Thread State: ").append(targetThreadInfo.getThreadState()).append("\n");
        messageBuilder.append("Thread Priority: ").append(targetThreadInfo.getPriority()).append("\n");
        messageBuilder.append("Thread Stack Trace:").append("\n");

        for (StackTraceElement stackTraceElement : StacktraceDeobfuscator.INSTANCE.deobfuscateStacktrace(thread.getStackTrace())){
            messageBuilder.append("\t\t").append(stackTraceElement).append("\n");
        }

        messageBuilder.append("\n");
        messageBuilder.append("====================================");

        logger.error(messageBuilder.toString());
    }

    public static void globalRegionHeartBeat(){
        if (!WatchdogConfig.enabled){
            return;
        }

        synchronized (keepaliveDataLock){
            globalRegionLastKeepalive = Pair.of(Thread.currentThread(),System.nanoTime());
        }
    }

    public static void tickRegionHeartBeat(){
        if (!WatchdogConfig.enabled){
            return;
        }

        final ThreadedRegionizer.ThreadedRegion<?,?> currentRegion = TickRegionScheduler.getCurrentRegion();

        if (currentRegion == null) {
            return;
        }

        synchronized (keepaliveDataLock){
            if (!otherTickRegionKeepalive.containsKey(Thread.currentThread())){
                otherTickRegionKeepalive.put(Thread.currentThread(),Pair.of(currentRegion,System.nanoTime()));
                return;
            }

            otherTickRegionKeepalive.replace(Thread.currentThread(),Pair.of(currentRegion,System.nanoTime()));
        }
    }

    public static void releaseTickRegion(){
        if (!WatchdogConfig.enabled){
            return;
        }

        synchronized (keepaliveDataLock){
            otherTickRegionKeepalive.remove(Thread.currentThread());
        }
    }
}