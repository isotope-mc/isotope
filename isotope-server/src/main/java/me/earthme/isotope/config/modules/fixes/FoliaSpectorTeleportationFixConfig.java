package me.earthme.isotope.config.modules.fixes;

import me.earthme.isotope.config.ConfigInfo;
import me.earthme.isotope.config.EnumConfigCategory;
import me.earthme.isotope.config.IConfigModule;

public class FoliaSpectorTeleportationFixConfig implements IConfigModule {
    @ConfigInfo(baseName = "enabled", comments =
            """
                    The teleportation of spector players would call absMoveTo directly.\s
                    And when the camera teleported to another region,this would call absMoveTo\s
                     to let the spector player move to another region without any checks, which \s
                    would trigger the async catcher and crash the server""")
    public static boolean fixSpectorTeleportFolia = false;

    @Override
    public EnumConfigCategory getCategory() {
        return EnumConfigCategory.FIXES;
    }

    @Override
    public String getBaseName() {
        return "folia.fix_spector_teleportation";
    }
}
