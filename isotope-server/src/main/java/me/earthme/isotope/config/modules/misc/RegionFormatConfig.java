package me.earthme.isotope.config.modules.misc;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.mojang.logging.LogUtils;
import me.earthme.isotope.config.ConfigInfo;
import me.earthme.isotope.config.DoNotLoad;
import me.earthme.isotope.config.EnumConfigCategory;
import me.earthme.isotope.config.IConfigModule;
import org.slf4j.Logger;
import org.purpurmc.purpur.region.RegionFileFormat;

public class RegionFormatConfig implements IConfigModule {
    @ConfigInfo(baseName = "region_format")
    public static String regionFormatTypeName = "MCA";
    @DoNotLoad
    public static RegionFileFormat regionFormatType = RegionFileFormat.LINEAR;
    @ConfigInfo(baseName = "linear_compress_level")
    public static int linearCompressionLevel = 1;
    @ConfigInfo(baseName = "flush_every_seconds")
    public static int linearFlushFrequency = 5;
    @ConfigInfo(baseName = "linear_crash_on_broken_symlink")
    public static boolean linearCrashOnBrokenSymlink = true;

    @DoNotLoad
    private static final Logger logger = LogUtils.getLogger();

    @Override
    public EnumConfigCategory getCategory() {
        return EnumConfigCategory.MISC;
    }

    @Override
    public String getBaseName() {
        return "region_format_settings";
    }

    @Override
    public void onLoaded(CommentedFileConfig configInstance) {
        regionFormatType = RegionFileFormat.fromName(regionFormatTypeName);
        if (regionFormatType == RegionFileFormat.UNKNOWN){
            logger.error("Unknown region file type {} !Falling back to MCA file.", regionFormatTypeName);
            regionFormatType = RegionFileFormat.MCA;
        }

        if (linearCompressionLevel > 23 || linearCompressionLevel < 1) {
            logger.error("Linear region compression level should be between 1 and 22 in config: {}", linearCompressionLevel);
            logger.error("Falling back to compression level 1.");
            linearCompressionLevel = 1;
        }

    }
}
