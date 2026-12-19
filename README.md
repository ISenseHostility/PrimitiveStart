# Primitive Start (Minecraft 1.21.1)

Makes the start of the game a bit more interesting: bone tools, punching trees no longer works, iron needs a
copper tool, and a bone -> reinforced -> plated tool progression.

Multiloader project built on [Balm](https://github.com/TwelveIterationMods/Balm). One code base, three jars:

| Jar                                     | Runs on                   | Needs                                |
|-----------------------------------------|---------------------------|--------------------------------------|
| `primitivestart-neoforge-1.21.1-*.jar`  | NeoForge 21.1+            | Balm (NeoForge) 21.0.39+             |
| `primitivestart-forge-1.21.1-*.jar`     | Forge 52+                 | Balm (Forge) 21.0.43+                |
| `primitivestart-fabric-1.21.1-*.jar`    | Fabric Loader 0.16+       | Balm (Fabric) 21.0.39+, Fabric API   |

## Layout

- `common/` – all game logic, data and assets, written against vanilla + Balm only.
- `neoforge/`, `forge/` – loader entrypoints.
- `fabric/` – Fabric entrypoint and the Fabric-only mixins that make the bone shears count as shears
  (NeoForge and Forge do that through tool actions).
- `buildSrc/` – shared Gradle conventions (based on the MultiLoader-Template).

## Building

Gradle has to run on Java 21.

```
./gradlew build
```

The jars end up in `neoforge/build/libs/`, `forge/build/libs/` and `fabric/build/libs/`.

Dev runs: `./gradlew :neoforge:runClient`, `./gradlew :forge:runClient`, `./gradlew :fabric:runClient`
(and `runServer`).

The build compiles against Balm 21.0.63. Newer Balm builds are made with a Fabric Loom that needs Gradle 9, and
ForgeGradle 6 (used for the Forge project) does not run on Gradle 9. This only affects the build: players can use
the latest Balm.

## Config

`config/primitivestart-common.toml` on every loader, managed by Balm (the server value of the first two is synced to clients):
`requireAxeForLogs`, `enablePlucking`, `featherDropItem`, `enableBoneDrops`, `boneDropItem`,
`enableStickDrops`, `stickDropChance`.

## Tags

- `#primitivestart:feather_plucker`: items that pluck a feather from a chicken, on top of any shears.
- `#primitivestart:needs_copper_tool`: blocks that need a reinforced (copper) tool or better to drop anything. By
  default iron ores, raw iron blocks (they generate in iron ore veins) and the loaders' shared iron ore tags.
- Recipes use `#primitivestart:bones`, `sticks`, `feathers`, `copper_ingots`, `gold_ingots`, `raw_coppers` and
  `raw_golds`. Each one holds the vanilla item plus the loaders' shared tags for it, so other mods' versions work too.
