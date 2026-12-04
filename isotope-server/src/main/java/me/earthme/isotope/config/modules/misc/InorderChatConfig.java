package me.earthme.isotope.config.modules.misc;

import me.earthme.isotope.config.IConfigModule;
import me.earthme.isotope.config.flags.ConfigClassInfo;
import me.earthme.isotope.config.flags.ConfigInfo;
import me.earthme.isotope.enums.EnumConfigCategory;

@ConfigClassInfo(category = EnumConfigCategory.MISC, name = "mojang_out_of_order_chat_check")
public class InorderChatConfig implements IConfigModule {
    @ConfigInfo(name = "enabled")
    public static boolean enabled = true;
}