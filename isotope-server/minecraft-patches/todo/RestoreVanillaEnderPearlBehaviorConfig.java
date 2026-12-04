package me.earthme.isotope.config.modules.fixes;

import me.earthme.isotope.config.IConfigModule;
import me.earthme.isotope.config.flags.ConfigClassInfo;
import me.earthme.isotope.config.flags.ConfigInfo;
import me.earthme.isotope.enums.EnumConfigCategory;

@ConfigClassInfo(category = EnumConfigCategory.FIXES, name = "restore_Vanilla_EnderPearl_Behavior")
public class RestoreVanillaEnderPearlBehaviorConfig implements IConfigModule {
    @ConfigInfo(name = "enabled" , comments = "Restore Vanilla ender pearl behavior")
    public static boolean enabled = true;
}
