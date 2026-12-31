# 7.2.0 - Minecraft 26.1.2: config options take effect

Entries for the CHANGELOG.md section 7.2.0:

* **Config options take effect.** The default preset `balanced` overrode every option it governs (survival reach and block
  limits, survival replace, breaking costs and pacing), so editing them did nothing (issue #9). The default of `Preset.preset`
  is now `custom`, where each option counts and whose defaults are the balanced values.
* **Old config files are migrated** once. The preset `balanced` becomes `custom`, values still at an old default move to the
  current default, and values you had edited by hand are kept and now count. `casual` and other presets stay as they are.
* **New options.** `BuildingUpgrades.maxBlocksTier1`-`4` and `maxBlocksOmega` (common config; default 32, 64, 128, 256, 2048)
  set the blocks per Sophisticated Backpacks Building Upgrade (NeoForge on this Minecraft version). `Validation.maxModifiers`
  (server config; default 8) limits the number of modifiers.
* **Edits while the server runs** of the server config now reach the connected players on Forge (NeoForge already did this).
* **Broken config files.** On Forge a config file that is not valid TOML no longer stops the game: it is renamed to `.bak`
  and a new one with the defaults is written.
* Fabric: edits of the common config are now read at the next server or world start, like those of the server config.

Jars:

* `effortlessbuildingexpanded-fabric-26.1.2-7.2.0.jar`
* `effortlessbuildingexpanded-forge-26.1.2-7.2.0.jar`
* `effortlessbuildingexpanded-neoforge-26.1-7.2.0.jar`
* `effortlessbuildingexpanded-neoforge-26.1.2-7.2.0.jar`
