package me.earthme.isotope.config.modules.fixes;

import me.earthme.isotope.config.ConfigInfo;
import me.earthme.isotope.config.EnumConfigCategory;
import me.earthme.isotope.config.IConfigModule;

public class FoliaTeleportAsyncFixConfig implements IConfigModule {
    @ConfigInfo(baseName = "enabled", comments =
            "A fix which fixed some bugs of teleportAsync " +
            "that caused by plugins(such as Residence)")
    public static boolean enabled = false;
    @ConfigInfo(baseName = "throw_on_detected")
    public static boolean throwOnDetected = true;

    @Override
    public EnumConfigCategory getCategory() {
        return EnumConfigCategory.FIXES;
    }

    @Override
    public String getBaseName() {
        return "folia.prevent_teleportasync_call_during_moving";
    }
}
