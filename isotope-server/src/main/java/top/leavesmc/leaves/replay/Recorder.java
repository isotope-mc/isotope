package top.leavesmc.leaves.replay;

import io.netty.channel.local.LocalChannel;
import net.minecraft.SharedConstants;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.RegistrySynchronization;
import net.minecraft.network.Connection;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.ClientboundDisconnectPacket;
import net.minecraft.network.protocol.common.ClientboundUpdateTagsPacket;
import net.minecraft.network.protocol.common.custom.BrandPayload;
import net.minecraft.network.protocol.configuration.ClientboundFinishConfigurationPacket;
import net.minecraft.network.protocol.configuration.ClientboundRegistryDataPacket;
import net.minecraft.network.protocol.configuration.ClientboundUpdateEnabledFeaturesPacket;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerChatPacket;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.login.ClientboundGameProfilePacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.RegistryLayer;
import net.minecraft.tags.TagNetworkSerialization;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.flag.FeatureFlags;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import java.io.File;
import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Recorder extends Connection {

    private static final Logger LOGGER = MinecraftServer.LOGGER;

    private final ReplayFile replayFile;
    private final ServerPhotographer photographer;
    private final RecorderOption recorderOption;
    private final RecordMetaData metaData;

    private final ExecutorService saveService = Executors.newSingleThreadExecutor();

    private boolean stopped = false;
    private boolean paused = false;
    private boolean resumeOnNextPacket = true;

    private long startTime;
    private long lastPacket;
    private long timeShift = 0;

    private boolean isSaved;
    private boolean isSaving;
    private ConnectionProtocol state = ConnectionProtocol.LOGIN;

    public Recorder(ServerPhotographer photographer, RecorderOption recorderOption, File replayFile) throws IOException {
        super(PacketFlow.CLIENTBOUND);

        this.photographer = photographer;
        this.recorderOption = recorderOption;
        this.metaData = new RecordMetaData();
        this.replayFile = new ReplayFile(replayFile);
        this.channel = new LocalChannel();
    }

    public void start() {
        startTime = System.currentTimeMillis();

        metaData.singleplayer = false;
        metaData.serverName = recorderOption.serverName;
        metaData.generator = "leaves";
        metaData.date = startTime;
        metaData.mcversion = SharedConstants.getCurrentVersion().getName();

        // TODO start event
        savePacket(new ClientboundGameProfilePacket(photographer.getGameProfile()), ConnectionProtocol.LOGIN);
        startConfiguration();

        if (recorderOption.forceWeather != null) {
            setWeather(recorderOption.forceWeather);
        }
    }

    public void startConfiguration() {
        state = ConnectionProtocol.CONFIGURATION;
        MinecraftServer server = MinecraftServer.getServer();
        savePacket(new ClientboundCustomPayloadPacket(new BrandPayload(server.getServerModName())), ConnectionProtocol.CONFIGURATION);
        LayeredRegistryAccess<RegistryLayer> layeredregistryaccess = server.registries();

        savePacket(new ClientboundUpdateEnabledFeaturesPacket(FeatureFlags.REGISTRY.toNames(server.getWorldData().enabledFeatures())), ConnectionProtocol.CONFIGURATION);
        savePacket(new ClientboundRegistryDataPacket((new RegistryAccess.ImmutableRegistryAccess(RegistrySynchronization.networkedRegistries(layeredregistryaccess))).freeze()), ConnectionProtocol.CONFIGURATION);
        savePacket(new ClientboundUpdateTagsPacket(TagNetworkSerialization.serializeTagsToNetwork(layeredregistryaccess)), ConnectionProtocol.CONFIGURATION);
        savePacket(new ClientboundFinishConfigurationPacket(), ConnectionProtocol.CONFIGURATION);
        state = ConnectionProtocol.PLAY;
    }

    @Override
    public void flushChannel() {
    }

    public void stop() {
        stopped = true;
    }

    public void pauseRecording() {
        resumeOnNextPacket = false;
        paused = true;
    }

    public void resumeRecording() {
        resumeOnNextPacket = true;
    }

    public void setWeather(RecorderOption.RecordWeather weather) {
        weather.getPackets().forEach(this::savePacket);
    }

    public long getRecordedTime() {
        final long base = System.currentTimeMillis() - startTime;
        return base - timeShift;
    }

    private synchronized long getCurrentTimeAndUpdate() {
        long now = getRecordedTime();
        if (paused) {
            if (resumeOnNextPacket) {
                paused = false;
            }
            timeShift += now - lastPacket;
            return lastPacket;
        }
        return lastPacket = now;
    }

    @Override
    public boolean isConnected() {
        return true;
    }

    @Override
    public void send(@NotNull Packet<?> packet, @Nullable PacketSendListener callbacks, boolean flush) {
        if (!stopped) {
            if (packet instanceof ClientboundBundlePacket packet1) {
                packet1.subPackets().forEach(subPacket -> {
                    send(subPacket, null);
                });
            }

            if (packet instanceof ClientboundAddEntityPacket packet1) {
                if (packet1.getType() == EntityType.PLAYER) {
                    metaData.players.add(packet1.getUUID());
                    saveMetadata();
                }
            }

            if (packet instanceof ClientboundDisconnectPacket) {
                return;
            }

            if (recorderOption.forceDayTime != -1 && packet instanceof ClientboundSetTimePacket packet1) {
                packet = new ClientboundSetTimePacket(packet1.getDayTime(), recorderOption.forceDayTime, false);
            }

            if (recorderOption.forceWeather != null && packet instanceof ClientboundGameEventPacket packet1) {
                ClientboundGameEventPacket.Type type = packet1.getEvent();
                if (type == ClientboundGameEventPacket.START_RAINING || type == ClientboundGameEventPacket.STOP_RAINING || type == ClientboundGameEventPacket.RAIN_LEVEL_CHANGE || type == ClientboundGameEventPacket.THUNDER_LEVEL_CHANGE) {
                    return;
                }
            }

            if (recorderOption.ignoreChat && (packet instanceof ClientboundSystemChatPacket || packet instanceof ClientboundPlayerChatPacket)) {
                return;
            }

            savePacket(packet);
        }
    }

    private void saveMetadata() {
        saveService.submit(() -> {
            try {
                replayFile.saveMetaData(metaData);
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }

    private void savePacket(Packet<?> packet) {
        this.savePacket(packet, state);
    }

    private void savePacket(Packet<?> packet, final ConnectionProtocol protocol) {
        try {
            final long timestamp = getCurrentTimeAndUpdate();
            saveService.submit(() -> {
                try {
                    replayFile.savePacket(timestamp, packet, protocol);
                } catch (Exception e) {
                    LOGGER.error("Error saving packet");
                    e.printStackTrace();
                }
            });
        } catch (Exception e) {
            LOGGER.error("Error saving packet");
            e.printStackTrace();
        }
    }

    public boolean isSaved() {
        return isSaved;
    }

    public CompletableFuture<Void> saveRecording(File dest, boolean save) {
        isSaved = true;
        if (!isSaving) {
            isSaving = true;
            metaData.duration = (int) lastPacket;
            return CompletableFuture.runAsync(() -> {
                saveMetadata();
                saveService.shutdown();
                boolean interrupted = false;
                try {
                    saveService.awaitTermination(10, TimeUnit.SECONDS);
                } catch (InterruptedException e) {
                    interrupted = true;
                }
                try {
                    if (save) {
                        replayFile.closeAndSave(dest);
                    } else {
                        replayFile.closeNotSave();
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                    throw new CompletionException(e);
                } finally {
                    if (interrupted) {
                        Thread.currentThread().interrupt();
                    }
                }
            }, runnable -> {
                final Thread thread = new Thread(runnable, "Recording file save thread");
                thread.start();
            });
        } else {
            LOGGER.warn("saveRecording() called twice");
            return CompletableFuture.supplyAsync(() -> {
                throw new IllegalStateException("saveRecording() called twice");
            });
        }
    }
}
