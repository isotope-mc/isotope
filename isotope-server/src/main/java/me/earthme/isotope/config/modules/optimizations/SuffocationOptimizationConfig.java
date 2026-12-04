package me.earthme.isotope.config.modules.optimizations;

import me.earthme.isotope.config.ConfigInfo;
import me.earthme.isotope.config.EnumConfigCategory;
import me.earthme.isotope.config.IConfigModule;

public class SuffocationOptimizationConfig implements IConfigModule {
    @ConfigInfo(baseName = "enabled")
    public static boolean enabled = false;

    @Override
    public EnumConfigCategory getCategory() {
        return EnumConfigCategory.OPTIMIZATIONS;
    }

    @Override
    public String getBaseName() {
        return "suffocation_optimization";
    }
}
