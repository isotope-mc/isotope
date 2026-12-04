package me.earthme.isotope.config.modules.optimizations;

import me.earthme.isotope.config.IConfigModule;
import me.earthme.isotope.config.flags.ConfigClassInfo;
import me.earthme.isotope.config.flags.ConfigInfo;
import me.earthme.isotope.enums.EnumConfigCategory;

@ConfigClassInfo(category = EnumConfigCategory.OPTIMIZATIONS, name = "throttle_goal_selector_tick_in_inactive_tick", comments =
        "Throttles the AI goal selector in entity inactive ticks. \n" +
                "This can improve performance by a few percent, but has minor gameplay implications."
)
public class EntityGoalSelectorInactiveTickConfig implements IConfigModule {
    @ConfigInfo(name = "enabled")
    public static boolean enabled = false;
}