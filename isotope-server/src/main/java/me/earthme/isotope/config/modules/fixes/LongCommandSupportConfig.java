package me.earthme.isotope.config.modules.fixes;

import me.earthme.isotope.config.flags.ConfigClassInfo;
import me.earthme.isotope.config.flags.ConfigInfo;
import me.earthme.isotope.enums.EnumConfigCategory;

@ConfigClassInfo(category = EnumConfigCategory.FIXES, name = "long_command_support")
public class LongCommandSupportConfig {
    @ConfigInfo(name = "enabled", comments = """
            Some long commands can be run through the dialog command,
            but paper has prohibited it.
            Enable this to fix this problem.""")
    public static boolean enabled = true;
}
