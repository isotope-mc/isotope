package me.earthme.isotope.config.modules.optimizations;

import me.earthme.isotope.config.ConfigInfo;
import me.earthme.isotope.config.EnumConfigCategory;
import me.earthme.isotope.config.IConfigModule;

public class LoadChunksToActiveClimbingEntitiesConfig implements IConfigModule {
    @ConfigInfo(baseName = "allow")
    public static boolean allow = false;

    @Override
    public EnumConfigCategory getCategory() {
        return EnumConfigCategory.OPTIMIZATIONS;
    }

    @Override
    public String getBaseName() {
        return "load_chunks_to_active_climbing_entities";
    }
}
