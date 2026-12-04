package me.earthme.isotope.config.modules.fixes;

import me.earthme.isotope.config.IConfigModule;
import me.earthme.isotope.config.flags.ConfigClassInfo;
import me.earthme.isotope.config.flags.ConfigInfo;
import me.earthme.isotope.config.flags.TransformedConfig;
import me.earthme.isotope.enums.EnumConfigCategory;

@ConfigClassInfo(category = EnumConfigCategory.FIXES, name = "item_multitask")
public class ItemMultitaskConfig implements IConfigModule {
    @TransformedConfig(name = "enabled", directory = {"function", "item_multitask"})
    @ConfigInfo(name = "enabled", comments = """
            Prevent the server from interrupting the state of items
            during block interactions or hotbar slot changes.""")
    public static boolean enabled = false;
}
