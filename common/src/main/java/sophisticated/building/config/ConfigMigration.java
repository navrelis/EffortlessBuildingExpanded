package sophisticated.building.config;

import sophisticated.building.CommonConfig;
import sophisticated.building.ServerConfig;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.platform.Services;
import sophisticated.building.utilities.BalancePreset;

import java.util.List;

/**
 * Files written by older versions hold old defaults as if the player had chosen them. A value that still equals the old
 * default is moved to the new default, once:
 * <ul>
 * <li>before 7.0.0: the creative build limits.</li>
 * <li>before format 8: the 6.0 values of the options a preset governs, which every version with presets ignored. Up to
 * then the default preset was balanced, so a hand-edited value did nothing; the preset is now custom, where each
 * option counts and whose defaults are the balanced values.</li>
 * </ul>
 */
public final class ConfigMigration {

    private static boolean done = false;

    private ConfigMigration() {
    }

    /** The config version that holds the 7.0.0 defaults. */
    public static final int VERSION = 8;
    private static final int CREATIVE_LIMITS_VERSION = 7;

    /**
     * The value to use: the new default when the file is older than {@code version} and {@code stored} is the old
     * default, else {@code stored} (a newer file keeps what the admin chose, whatever it is).
     */
    public static <T> T migrated(T stored, T oldDefault, T newDefault, int fileVersion, int version) {
        return fileVersion < version && stored.equals(oldDefault) ? newDefault : stored;
    }

    /**
     * Whether the stored values of the options a preset governs are the admin's: only then were they in force. Before
     * 7.0.0 there was no preset option (loading fills in the default), so those files never count.
     */
    public static boolean choseCustom(int serverFileVersion, String preset) {
        return serverFileVersion == CREATIVE_LIMITS_VERSION && BalancePreset.byName(preset).isCustom();
    }

    /** Once per server run, before the config is sent to players. */
    public static void run() {
        if (done) return;
        done = true;
        int common = CommonConfig.configVersion.get();
        int server = ServerConfig.configVersion.get();
        boolean custom = choseCustom(server, ServerConfig.preset.preset.get());
        if (common < VERSION) {
            migrate(CommonConfig.maxBlocksPlacedAtOnce.creative, 10000, common, CREATIVE_LIMITS_VERSION);
            migrate(CommonConfig.maxBlocksPerAxis.creative, 1000, common, CREATIVE_LIMITS_VERSION);
            if (!custom) {
                migrateLevels(CommonConfig.reach.levels(), common, 0, 8, 16, 32);
                migrateLevels(CommonConfig.maxBlocksPlacedAtOnce.levels(), common, 128, 256, 512, 2048);
                migrateLevels(CommonConfig.maxBlocksPerAxis.levels(), common, 8, 16, 24, 32);
                migrateLevels(CommonConfig.maxMirrorRadius.levels(), common, 16, 32, 48, 64);
            }
            CommonConfig.configVersion.set(VERSION);
            Services.CONFIG.save(CommonConfig.spec);
        }
        if (server < VERSION) {
            migrate(ServerConfig.validation.maxBlocksPlacedAtOnce, 10000, server, CREATIVE_LIMITS_VERSION);
            if (!custom) {
                migrate(option(ServerConfig.survivalReplace.enabled), false, server, VERSION);
                migrate(option(ServerConfig.balancedBreaking.durabilityMultiplier), 2.0, server, VERSION);
                migrate(option(ServerConfig.balancedBreaking.exhaustionPerBlock), 0.02, server, VERSION);
                migrate(option(ServerConfig.balancedBreaking.minFoodLevel), 7, server, VERSION);
            }
            if (ServerConfig.currentPreset() == BalancePreset.BALANCED) {
                ServerConfig.preset.preset.set(BalancePreset.CUSTOM.id());
            }
            ServerConfig.configVersion.set(VERSION);
            Services.CONFIG.save(ServerConfig.spec);
        }
    }

    /** The option's own key, not the value the preset gives it. */
    private static <T> ConfigValue<T> option(ConfigValue<T> value) {
        return value instanceof PresetValue ? ((PresetValue<T>) value).option() : value;
    }

    private static void migrateLevels(List<ConfigValue<Integer>> levels, int fileVersion, int... oldDefaults) {
        for (int i = 0; i < oldDefaults.length; i++) {
            migrate(option(levels.get(i)), oldDefaults[i], fileVersion, VERSION);
        }
    }

    public static void onServerStopped() {
        done = false;
    }

    private static <T> void migrate(ConfigValue<T> value, T oldDefault, int fileVersion, int version) {
        T stored = value.get();
        T updated = migrated(stored, oldDefault, value.getDefault(), fileVersion, version);
        if (updated.equals(stored)) return;
        value.set(updated);
        SophisticatedBuilding.logger.info("Config {} was the old default {}, now the new default {}", value.getPath(), stored, updated);
    }
}
