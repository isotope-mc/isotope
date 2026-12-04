package me.earthme.isotope.config.modules.misc;

import me.earthme.isotope.config.IConfigModule;
import me.earthme.isotope.config.flags.ConfigClassInfo;
import me.earthme.isotope.config.flags.ConfigInfo;
import me.earthme.isotope.enums.EnumConfigCategory;

@ConfigClassInfo(category = EnumConfigCategory.MISC, name = "verify_publickey_only_in_online_mode", comments = "Only verify the public key in online mode, could be useful when using plugins like MultiLogin with custom auth server configured")
public class PublickeyVerifyConfig implements IConfigModule {
    @ConfigInfo(name = "enabled")
    public static boolean enabled = false;
}