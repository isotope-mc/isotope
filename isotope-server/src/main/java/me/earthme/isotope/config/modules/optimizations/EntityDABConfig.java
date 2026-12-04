package me.earthme.isotope.config.modules.optimizations;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import me.earthme.isotope.config.ConfigInfo;
import me.earthme.isotope.config.DoNotLoad;
import me.earthme.isotope.config.EnumConfigCategory;
import me.earthme.isotope.config.IConfigModule;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.EntityType;
import java.util.Collections;
import java.util.List;

public class EntityDABConfig implements IConfigModule {
    @ConfigInfo(baseName = "enabled")
    public static boolean dearEnabled = false;
    @ConfigInfo(baseName = "start_distance",comments =
            "This value determines how far away an entity has to be\n" +
                    " from the player to start being effected by DEAR."
    )
    public static int startDistance = 12;
    @DoNotLoad
    public static int startDistanceSquared;
    @ConfigInfo(baseName = "max-tick-freq",comments =
            "This value defines how often in ticks, the furthest entity\n"+
                    "will get their pathfinders and behaviors ticked. 20 = 1s")
    public static int maximumActivationPrio = 20;
    @ConfigInfo(baseName = "activation-dist-mod",comments =
                                """
                                This value defines how much distance modifies an entity's
                                tick frequency. freq = (distanceToPlayer^2) / (2^value)
                                If you want further away entities to tick less often, use 7.
                                If you want further away entities to tick more often, try 9.""")
    public static int activationDistanceMod;
    @ConfigInfo(baseName = "blacklisted-entities")
    public static List<String> blackedEntities = Collections.emptyList();

    @Override
    public EnumConfigCategory getCategory() {
        return EnumConfigCategory.OPTIMIZATIONS;
    }

    @Override
    public String getBaseName() {
        return "dab";
    }

    @Override
    public void onLoaded(CommentedFileConfig config) {
        for (EntityType<?> entityType : BuiltInRegistries.ENTITY_TYPE) {
            entityType.dabEnabled = true; // reset all, before setting the ones to true
        }

        blackedEntities.forEach(name -> EntityType.byString(name).ifPresentOrElse(entityType -> {
                    entityType.dabEnabled = false;
                    }, () -> MinecraftServer.LOGGER.warn("Unknown entity \"" + name + "\"")));

        config.setComment("optimizations.dab", "Optimizes entity brains when\n" + "they're far away from the player");
    }
}
