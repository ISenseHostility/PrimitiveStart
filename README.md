# Primitive Start (Minecraft 1.20.1)

Makes the start of the game a bit more interesting: bone tools, punching trees no longer works, iron needs a
copper tool, and a bone -> reinforced -> plated tool progression.

Multiloader project built on [Balm](https://github.com/TwelveIterationMods/Balm). One code base, two jars:

| Jar                                     | Runs on                                    | Needs                       |
|-----------------------------------------|--------------------------------------------|-----------------------------|
| `primitivestart-forge-1.20.1-*.jar`     | Forge 47.1+ **and** NeoForge 1.20.1 (47.1) | Balm (Forge) 7.3.28+        |
| `primitivestart-fabric-1.20.1-*.jar`    | Fabric Loader 0.15+                        | Balm (Fabric) 7.3.28+, Fabric API |

NeoForge for 1.20.1 is a fork of Forge 47.1 that still loads Forge mods, so it uses the Forge jar
(Balm does not publish a separate NeoForge build for 1.20.1 either).

## Layout

- `common/` – all game logic, data and assets, written against vanilla + Balm only.
- `forge/` – Forge entrypoint (also used on NeoForge 1.20.1).
- `fabric/` – Fabric entrypoint and the Fabric-only mixins that make the bone shears count as shears
  (Forge does that through tool actions).
- `buildSrc/` – shared Gradle conventions (based on the MultiLoader-Template).

## Building

Gradle has to run on Java 21 (Fabric Loom requires it); the mod itself is compiled for Java 17.

```
./gradlew build
```

The jars end up in `forge/build/libs/` and `fabric/build/libs/`.

Dev runs: `./gradlew :forge:runClient`, `./gradlew :fabric:runClient` (and `runServer`).

## Config

`config/primitivestart-common.toml` on every loader, managed by Balm (the server value of the first two is synced to clients):
`requireAxeForLogs`, `enablePlucking`, `featherDropItem`, `enableBoneDrops`, `boneDropItem`,
`enableStickDrops`, `stickDropChance`.

## Tags

- `#primitivestart:feather_plucker`: items that pluck a feather from a chicken, on top of any shears.
- `#primitivestart:needs_copper_tool`: blocks that need a reinforced (copper) tool or better to drop anything. By
  default iron ores, raw iron blocks (they generate in iron ore veins) and the loaders' shared iron ore tags.
  On Forge the tool tiers are ranked in the `TierSortingRegistry` (bone next to wood, reinforced as `primitivestart:copper`
  between stone and iron, plated next to iron), so other mods' tools that use it, like Tinkers' Construct's, follow the
  same rule. A mixin keeps pickaxes and other diggers below iron away from these blocks on Fabric (and on Forge, for
  tiers nobody ranked); tools that decide what they can harvest themselves keep their own answer on both loaders.
- Recipes use `#primitivestart:bones`, `sticks`, `feathers`, `copper_ingots`, `gold_ingots`, `raw_coppers` and
  `raw_golds`. Each one holds the vanilla item plus the loaders' shared tags for it, so other mods' versions work too.
