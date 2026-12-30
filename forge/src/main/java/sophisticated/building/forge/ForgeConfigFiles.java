package sophisticated.building.forge;

import com.electronwill.nightconfig.toml.TomlFormat;
import sophisticated.building.SophisticatedBuilding;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Forge stops the game on a config file that is not valid TOML. Such a file of the mod is renamed to `.bak` before
 * Forge loads it, so a new one with the defaults is written.
 */
public final class ForgeConfigFiles {
    private ForgeConfigFiles() {
    }

    public static void setAsideBroken(Path directory) {
        for (String type : new String[]{"common", "server", "client"}) {
            Path file = directory.resolve(SophisticatedBuilding.MODID + "-" + type + ".toml");
            if (!Files.isRegularFile(file)) continue;
            try {
                try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                    TomlFormat.instance().createParser().parse(reader);
                    continue;
                } catch (RuntimeException e) {
                    SophisticatedBuilding.logger.error("Config file {} is not valid TOML, using defaults; the old file is kept as .bak: {}", file, e.toString());
                }
                Files.move(file, file.resolveSibling(file.getFileName() + ".bak"), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                SophisticatedBuilding.logger.error("Could not check config file {}: {}", file, e.toString());
            }
        }
    }
}
