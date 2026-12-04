package me.earthme.isotope.config.modules.misc;

import me.earthme.isotope.config.ConfigInfo;
import me.earthme.isotope.config.EnumConfigCategory;
import me.earthme.isotope.config.IConfigModule;

public class OfflineModeWarningConfig implements IConfigModule {
    @ConfigInfo(baseName = "enabled")
    public static boolean enabled = true;

    @Override
    public EnumConfigCategory getCategory() {
        return EnumConfigCategory.MISC;
    }

    @Override
    public String getBaseName() {
        return "warn_on_offline_mode";
    }
}
