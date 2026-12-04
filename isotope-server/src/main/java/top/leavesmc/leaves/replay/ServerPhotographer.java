package top.leavesmc.leaves.replay;

import com.mojang.authlib.GameProfile;
import io.papermc.paper.threadedregions.TickRegionScheduler;
import me.earthme.isotope.utils.NullStatsCounter;
import net.minecraft.network.Connection;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.stats.ServerStatsCounter;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.craftbukkit.CraftWorld;
import org.jetbrains.annotations.NotNull;
import top.leavesmc.leaves.entity.CraftPhotographer;
import top.leavesmc.leaves.entity.Photographer;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;

public class ServerPhotographer extends ServerPlayer {

    private static final List<ServerPhotographer> photographers = new CopyOnWriteArrayList<>();

    public PhotographerCreateState createState;
    private ServerPlayer followPlayer;
    public Recorder recorder;
    private File saveFile;
    private Vec3 lastPos;

    private final ServerStatsCounter stats;

    private ServerPhotographer(MinecraftServer server, ServerLevel world, GameProfile profile) {
        super(server, world, profile, ClientInformation.createDefault());
        this.gameMode = new ServerPhotographerGameMode(this);
        this.followPlayer = null;
        this.stats = new NullStatsCounter(server);
        this.lastPos = this.position();
    }

    public static boolean isCreateLegal(@NotNull String name) {
        if (!name.matches("^[a-zA-Z0-9_]{4,16}$")) {
            return false;
        }

        if (Bukkit.getPlayer(name) != null) {
            return false;
        }

        return true;
    }

    public static ServerPhotographer createPhotographer(@NotNull PhotographerCreateState state) throws IOException {
        if (!isCreateLegal(state.id)) {
            return null;
        }

        MinecraftServer server = MinecraftServer.getServer();

        ServerLevel world = ((CraftWorld) state.loc.getWorld()).getHandle();
        GameProfile profile = new GameProfile(UUID.randomUUID(), state.id);

        ServerPhotographer photographer = new ServerPhotographer(server, world, profile);
        photographer.recorder = new Recorder(photographer, state.option, new File("replay", state.id));
        photographer.saveFile = new File("replay", state.id + ".mcpr");
        photographer.createState = state;

        photographer.recorder.start();
        MinecraftServer.getServer().getPlayerList().placeNewPhotographer(photographer.recorder, photographer, world, state.loc);
        photographer.serverLevel().chunkSource.move(photographer);
        photographer.setInvisible(true);
        photographers.add(photographer);

        MinecraftServer.LOGGER.info("Photographer " + state.id + " created");

        // TODO record distance

        return photographer;
    }

    @Override
    public void tick() {
        super.tick();
        super.doTick();

        if (TickRegionScheduler.getCurrentRegion().getData().getCurrentTick() % 10 == 0) {
            connection.resetPosition();
            this.serverLevel().chunkSource.move(this);
        }

        CompletableFuture<Boolean> teleportAction = null;
        boolean shouldUpdateCameraAfterTeleportation;

        if (this.followPlayer != null) {
            if (this.getCamera() == this || this.getCamera().level() != this.level()) {
                teleportAction = this.getBukkitPlayer().teleportAsync(this.getCamera().getBukkitEntity().getLocation());
                shouldUpdateCameraAfterTeleportation = true;
            } else {
                shouldUpdateCameraAfterTeleportation = false;
            }

            if (lastPos.distanceToSqr(this.position()) > 1024D) {
                teleportAction = this.getBukkitPlayer().teleportAsync(this.getCamera().getBukkitEntity().getLocation());
            }
        } else {
            shouldUpdateCameraAfterTeleportation = false;
        }

        if (teleportAction != null){
            teleportAction.whenComplete((result,ex) -> {
                if (shouldUpdateCameraAfterTeleportation){
                    this.setCamera(followPlayer);
                }

                lastPos = this.position();
            });
            return;
        }
        lastPos = this.position();
    }

    @Override
    public void die(@NotNull DamageSource damageSource) {
        super.die(damageSource);
        remove(true);
    }

    @Override
    public boolean isInvulnerableTo(@NotNull DamageSource damageSource) {
        return true;
    }

    @Override
    public boolean hurt(@NotNull DamageSource source, float amount) {
        return false;
    }

    @Override
    public void setHealth(float health) {
    }

    @NotNull
    @Override
    public ServerStatsCounter getStats() {
        return stats;
    }

    public void remove(boolean async) {
        this.remove(async, true);
    }

    public void remove(boolean async, boolean save) {
        super.remove(RemovalReason.KILLED);
        photographers.remove(this);
        this.recorder.stop();
        this.server.getPlayerList().removePhotographer(this).thenAccept(nullResult -> {
            MinecraftServer.LOGGER.info("Photographer " + createState.id + " removed");
            if (save && !recorder.isSaved()) {
                CompletableFuture<Void> future = recorder.saveRecording(saveFile, save);
                if (!async) {
                    future.join();
                }
            }
        });
    }

    public void setFollowPlayer(ServerPlayer followPlayer) {
        this.setCamera(followPlayer);
        this.followPlayer = followPlayer;
    }

    public void setSaveFile(File saveFile) {
        this.saveFile = saveFile;
    }

    public void pauseRecording() {
        this.recorder.pauseRecording();
    }

    public void resumeRecording() {
        this.recorder.resumeRecording();
    }

    public static ServerPhotographer getPhotographer(String id) {
        for (ServerPhotographer photographer : photographers) {
            if (photographer.createState.id.equals(id)) {
                return photographer;
            }
        }
        return null;
    }

    public static ServerPhotographer getPhotographer(UUID uuid) {
        for (ServerPhotographer photographer : photographers) {
            if (photographer.getUUID().equals(uuid)) {
                return photographer;
            }
        }
        return null;
    }

    public static List<ServerPhotographer> getPhotographers() {
        return photographers;
    }

    public Photographer getBukkitPlayer() {
        return getBukkitEntity();
    }

    @Override
    @NotNull
    public CraftPhotographer getBukkitEntity() {
        return (CraftPhotographer) super.getBukkitEntity();
    }

    public static class PhotographerCreateState {

        public RecorderOption option;
        public Location loc;
        public final String id;

        public PhotographerCreateState(Location loc, String id, RecorderOption option) {
            this.loc = loc;
            this.id = id;
            this.option = option;
        }

        public ServerPhotographer createSync() {
            try {
                return createPhotographer(this);
            } catch (IOException e) {
                e.printStackTrace();
            }
            return null;
        }
    }
}
