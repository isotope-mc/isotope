package me.earthme.isotope.config.modules.fixes;

import me.earthme.isotope.config.ConfigInfo;
import me.earthme.isotope.config.EnumConfigCategory;
import me.earthme.isotope.config.IConfigModule;

public class VoidTradingFixConfig implements IConfigModule {
    @ConfigInfo(baseName = "enabled")
    public static boolean enabled = false;

    @Override
    public EnumConfigCategory getCategory() {
        return EnumConfigCategory.FIXES;
    }

    @Override
    public String getBaseName() {
        return "allow_void_trading";
    }
}
