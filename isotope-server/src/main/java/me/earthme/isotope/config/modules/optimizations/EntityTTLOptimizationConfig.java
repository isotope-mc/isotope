package me.earthme.isotope.config.modules.optimizations;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import me.earthme.isotope.config.EnumConfigCategory;
import me.earthme.isotope.config.IConfigModule;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;

import java.util.Locale;

public class EntityTTLOptimizationConfig implements IConfigModule {
    @Override
    public EnumConfigCategory getCategory() {
        return EnumConfigCategory.OPTIMIZATIONS;
    }

    @Override
    public String getBaseName() {
        return "entity_time_outs";
    }

    @Override
    public void onLoaded(CommentedFileConfig config) {
        // Set some defaults
        this.get("optimizations.entity_timeouts.SNOWBALL", -1,config);
        this.get("optimizations.entity_timeouts.LLAMA_SPIT", -1,config);
        config.setComment("optimizations.entity_timeouts",
                """
                        These values define a entity's maximum lifespan. If an
                        entity is in this list and it has survived for longer than
                        that number of ticks, then it will be removed. Setting a value to
                        -1 disables this feature.""");
        for (EntityType<?> entityType : BuiltInRegistries.ENTITY_TYPE) {
            String type = EntityType.getKey(entityType).getPath().toUpperCase(Locale.ROOT);
            entityType.ttl = this.get("optimizations.entity_timeouts." + type, -1,config);
        }
    }
}
