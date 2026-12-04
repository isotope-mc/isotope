package me.earthme.isotope.config.modules.optimizations;

import me.earthme.isotope.config.IConfigModule;
import me.earthme.isotope.config.flags.ConfigClassInfo;
import me.earthme.isotope.config.flags.ConfigInfo;
import me.earthme.isotope.enums.EnumConfigCategory;

@ConfigClassInfo(category = EnumConfigCategory.OPTIMIZATIONS, name = "end_dragon")
public class OptimizedDragonRespawnConfig implements IConfigModule {
    @ConfigInfo(name = "optimized_dragon_respawn")
    public static boolean optimizedRespawn = false;
}
