package me.earthme.isotope.config.modules.misc;

import me.earthme.isotope.config.ConfigInfo;
import me.earthme.isotope.config.EnumConfigCategory;
import me.earthme.isotope.config.HotReloadUnsupported;
import me.earthme.isotope.config.IConfigModule;

public class WatchdogConfig implements IConfigModule {

    @HotReloadUnsupported
    @ConfigInfo(baseName = "enabled")
    public static boolean enabled = false;
    @ConfigInfo(baseName = "warn_period_ticks")
    public static long warnPeriodTicks = 5 * 20;
    @ConfigInfo(baseName = "timeout_ticks")
    public static long timeOutTicks = 30 * 20;

    @Override
    public EnumConfigCategory getCategory() {
        return EnumConfigCategory.MISC;
    }

    @Override
    public String getBaseName() {
        return "watchdog";
    }
}
