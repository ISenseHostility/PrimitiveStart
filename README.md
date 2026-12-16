# Primitive Start (Minecraft 26.x)

Makes the start of the game a bit more interesting: bone tools, punching trees no longer works, iron needs a
copper tool, and a bone -> reinforced -> plated tool progression.

Multiloader project built on [Balm](https://github.com/TwelveIterationMods/Balm). One code base, one jar per loader
and Minecraft target:

| Target | Minecraft              | Jars                                                                 |
|--------|------------------------|----------------------------------------------------------------------|
| 26.1   | 26.1, 26.1.1, 26.1.2   | `primitivestart-{fabric,neoforge,forge}-26.1.x-*.jar`                |
| 26.2   | 26.2                   | `primitivestart-{fabric,neoforge}-26.2-*.jar` (no Balm for Forge 26.2) |
| 26.3   | 26.3                   | `primitivestart-{fabric,neoforge,forge}-26.3-*.jar`                  |
| 26.4   | 26.4                   | `primitivestart-{fabric,neoforge,forge}-26.4-*.jar`                  |

Every jar needs Balm for its loader and Minecraft version (the Fabric jars also need Fabric API). The minimum
loader and Balm versions are in `versions/<target>.properties`.

Forge notes, both about Balm rather than this mod:

- 26.1: Balm for Forge 26.1.0.x bundles a broken Kuma API and can't start, so on Forge the 26.1 jar needs
  Minecraft 26.1.1 or 26.1.2 (Forge 63.0.1+, Balm 26.1.1.1+). Fabric and NeoForge run on 26.1 as well.
  The Forge dev runs for `-Pmc=26.1` use Forge for 26.1 and hit the same problem.
- 26.3 and 26.4: Balm for Forge asks Forge for a registry entry's holder before the entry is registered, which
  crashes any Balm mod that registers content. The Forge jars carry a small mixin
  (`forge/src/from_26.3`) that hands Balm a holder that resolves once the entry exists.

## Layout

- `common/` – all game logic, data and assets, written against vanilla + Balm only.
- `neoforge/`, `forge/` – loader entrypoints.
- `fabric/` – Fabric entrypoint and the Fabric-only mixins that make the bone shears count as shears
  (NeoForge and Forge do that through tool actions).
- `versions/` – one properties file per Minecraft target: Minecraft, loader and Balm versions, pack formats.
- `buildSrc/` – shared Gradle conventions (based on the MultiLoader-Template).

### Version specific code

Where Minecraft changed an API the mod uses, a project has `src/before_<version>` and `src/from_<version>`
folders next to `src/main` (each with `java/` and `resources/`). The build adds the one that matches the target:

- `26.2`: `ItemPredicate` moved to another package and the sulfur cube (shearable) was added (Fabric mixins).
- `26.3`: axes, shovels and hoes became plain items, furnace fuel became an item component, loot tables use a
  single `condition`, NeoForge replaced its `furnace_fuels` data map with a `flammable` one, and the Forge
  workaround for Balm's registry holders (see above).
- `26.4`: dispenser behaviours became an item component.

The boundaries are listed in `buildSrc/src/main/groovy/multiloader-common.gradle`. Advancements are written in the
26.1 format; the build renames `recipe` to `recipes` in their `recipe_unlocked` criteria for 26.3 and later.

## Building

Gradle has to run on Java 25.

```
./gradlew build -Pmc=26.4
```

`-Pmc` picks the target (default: `mc` in `gradle.properties`). The jars end up in `neoforge/build/libs/`,
`forge/build/libs/` and `fabric/build/libs/`. `./build-all.sh` builds every target and collects the jars in
`build/release/`.

Dev runs: `./gradlew :neoforge:runClient -Pmc=26.4`, `./gradlew :forge:runClient -Pmc=26.4`,
`./gradlew :fabric:runClient -Pmc=26.4` (and `runServer`).

## Config

Managed by Balm: `config/primitivestart-common.toml` (on NeoForge 26.3 and newer: `config/primitivestart-local.toml`;
the server value of the first two is synced to clients):
`requireAxeForLogs`, `enablePlucking`, `featherDropItem`, `enableBoneDrops`, `boneDropItem`,
`enableStickDrops`, `stickDropChance`.

## Tags

- `#primitivestart:feather_plucker`: items that pluck a feather from a chicken, on top of any shears.
- `#primitivestart:needs_copper_tool`: blocks that need a reinforced (copper) tool or better to drop anything.
- Recipes use `#primitivestart:bones`, `sticks`, `feathers`, `copper_ingots`, `gold_ingots`, `raw_coppers` and
  `raw_golds`. Each one holds the vanilla item plus the loaders' shared tags for it, so other mods' versions work too.
