package me.earthme.isotope.config.modules.optimizations;

import me.earthme.isotope.config.IConfigModule;
import me.earthme.isotope.config.flags.ConfigClassInfo;
import me.earthme.isotope.config.flags.ConfigInfo;
import me.earthme.isotope.config.flags.HotReloadUnsupported;
import me.earthme.isotope.enums.EnumConfigCategory;

@ConfigClassInfo(category = EnumConfigCategory.OPTIMIZATIONS, name = "lithium_sleeping_block_entity")
public class LeavesSleepingBlockEntityConfig implements IConfigModule {
    @ConfigInfo(name = "enabled", comments = """
            Use sleeping blocking optimizations from lithium,\s
             on isotope the hopper optimizations of paper were totally removed and replaced by those of lithium\s
            and it's turned on by default""")
    @HotReloadUnsupported
    public static boolean enabled = true;
}
