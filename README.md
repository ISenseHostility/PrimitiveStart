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

- `common/` – all game logic, data and assets, written against vanilla, Balm and the APIs of JEI, EMI and Jade.
- `neoforge/`, `forge/` – loader entrypoints.
- `fabric/` – Fabric entrypoint and the Fabric-only mixins that make the bone shears and the bone shield count as
  shears and a shield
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

`config/primitivestart-common.toml` on every loader, managed by Balm (the server values of `requireAxeForLogs` and
`enablePlucking` are synced to clients): `requireAxeForLogs`, `showLogHint`, `requireCopperForIron`, `showIronHint`,
`showCopperHint`, `enablePlucking`, `featherDropItem`, `featherRegrowSeconds`, `enableBoneDrops`, `boneDropItem`,
`boneDropCount`, `boneDropChance`, `boneDropLootingBonus`, `boneDropsRequirePlayerKill`, `enableStickDrops`,
`stickDropChance`, `primitiveBonusChest`.

`showLogHint` tells a player on the action bar, the first time they hit a log without an axe, that logs need one. Each
player sees it once per world (an entity tag, `primitivestart.log_hint_seen`, remembers it; remove the tag to see it
again).
`showIronHint` does the same (`primitivestart.iron_hint_seen`) for the first time they hit iron ore with a pickaxe that
can't mine it, and `showCopperHint` (`primitivestart.copper_hint_seen`) for copper ore.

Vanilla's tutorial popups, which a new installation shows, tell players to punch a tree and to make planks from it. While
logs need an axe and leaves drop sticks, mixins (`mixin.client`) make them point to leaves, sticks and Improvised Planks
instead, and those complete the steps too.

Turning `requireCopperForIron` off lets stone tools mine iron ore again. It works by loading
`#primitivestart:needs_copper_tool` as an empty tag, so a change counts after a restart of the game or server. Clients
get their tags from the server, so the server's value counts for everyone.

Plucking a chicken or another bird doesn't hurt it, but the feathers take `featherRegrowSeconds` (300) to grow back, and the
action bar says how long when you try too early. A dispenser with shears plucks the birds in front of it by the same rules, when there is
nothing else to shear (`ShearsDispenseItemBehaviorMixin`). An animal can drop up
to `boneDropCount` (2) extra bones, each with a chance of `boneDropChance` (50) percent, and every level of Looting on the
killer's weapon adds `boneDropLootingBonus` (1) more. With `boneDropsRequirePlayerKill` they only drop when a player killed
the animal. Baby animals never drop them.

With `primitiveBonusChest` on, the bonus chest of a new world uses the loot table `primitivestart:chests/bonus_chest`
(bones, sticks and food), because vanilla's always holds an axe. Vanilla's own table stays as it is.

## Tags

- `#primitivestart:needs_axe` (blocks): only drop for an axe. By default `#minecraft:logs`. A block also has to be in
  `#minecraft:mineable/axe`, because without that no axe could harvest it; the mod ignores it otherwise.
- `#primitivestart:drops_sticks` (blocks): have a chance to drop a stick. By default `#minecraft:leaves`.
- `#primitivestart:drops_extra_bones` (entity types): have a chance to drop extra bones. By default every vanilla animal
  except pets (wolves, cats and parrots) and hoglins, and most land animals of Autumnity, Critters and Companions, Ecologics,
  Environmental, Friends&Foes, [Let's Do] Meadow, [Let's Do] WilderNature, Naturalist, Promenade, The Aether, Upgrade
  Aquatic, Vanilla Backport and Wilder Wild. Others have to be added; any mob works.
- `#primitivestart:pluckable` (entity types): can be plucked, on top of chickens. By default the birds of other mods that
  drop feathers: the moa of The Aether, the turkey of Autumnity, the duck of Environmental, the penguin of
  Friends&Foes, the cassowary and turkey of [Let's Do] WilderNature, the duck, ostrich and turkey of Naturalist, the duck
  of Promenade, and the ostrich and penguin of Wilder Wild.
  Others have to be added; any mob works.
- `#primitivestart:feather_plucker`: items that pluck a feather from a bird in a player's hand, on top of any shears.
- The bone shears match every loot table that asks for `minecraft:shears`, also those of other mods
  (`ItemPredicateMixin`).
- `#primitivestart:needs_copper_tool`: blocks that need a reinforced (copper) tool or better to drop anything. By
  default iron ores, raw iron blocks (they generate in iron ore veins) and the loaders' shared iron ore tags.
- `#primitivestart:copper_pickaxes` (items): pickaxes of other mods that are only as good as stone, but mine the blocks
  above all the same. By default `minecraft:copper_pickaxe`, the one that Vanilla Backport and Copper Age Backport add.
- Reinforced and plated tools can't mine anything in `#minecraft:incorrect_for_iron_tool`, where other mods put blocks
  that are too hard for iron tools.
- Recipes use `#primitivestart:bones`, `sticks`, `feathers`, `copper_ingots`, `gold_ingots`, `raw_coppers`,
  `raw_golds` and `gold_nuggets`. Each one holds the vanilla item plus the loaders' shared tags for it, so other mods'
  versions work too.
- The mod's pickaxes are in `#minecraft:cluster_max_harvestables`, so they get all four shards from an amethyst cluster.
- The three shot arrows are in the entity type tag `#minecraft:arrows`, so Power and Punch work with them, and they
  break decorated pots and chorus flowers and count for the Take Aim advancement.

## Recipe viewers, Jade and creative tabs

JEI, REI and EMI show an info page for sticks, bones and feathers, since those come from leaves and animals instead of a
recipe, and for logs and iron, which need a certain tool. A page is only there while its drop or rule is turned on. With
EMI and JEI installed together, the pages are there once, because EMI skips the JEI plugins of mods that have an EMI
plugin. There is no REI or EMI for Forge 1.21.1.

Jade shows the first pickaxe from its own list that can mine a block, which would be the iron one for iron ore. The mod's
Jade plugin adds the reinforced pickaxe to that list, after the stone one.

Besides the mod's own creative tab, its items are in the vanilla tabs, each right after the vanilla item it compares to
(`VanillaTabPlacement`).

## Tiers and recipes

| | Bone | Reinforced | Plated |
| --- | :-: | :-: | :-: |
| Made from | Bones and sticks | Bone tool + raw copper (smithing) | Reinforced tool + gold ingot (smithing) |
| Durability | 95 | 190 | 375 |
| Sword damage | 4 | 5 | 6 |
| Arrow damage | 1.5 | 2 | 2.5 |
| Repaired with | Bones | Raw copper | Gold ingot |

The smithing upgrades keep enchantments, and the shears of each tier can be repaired with the same material. Arrows are
upgraded in a crafting table instead: 8 bone arrows around raw copper make 8 reinforced arrows, and 8 reinforced arrows
around a gold nugget make 8 plated ones. One Plating Upgrade recipe makes two templates, and a plated tool smelts or
blasts into a gold nugget. The reinforced and plated pickaxes say in their tooltip that they mine iron
ore, and the `primitivestart:guide` advancement tab walks through the start, from the first stick to a plated tool.

## Bone shield

3 bones and 4 planks make a shield with 120 durability (vanilla's has 336), repaired with bones. It blocks like vanilla's
and can't have a banner. Vanilla compares with `Items.SHIELD` in a few places, so mixins add the bone shield there: wearing
out and being disabled by an axe (`PlayerShieldMixin`, Fabric only) and an axe in the main hand leaving a log alone while
the other hand holds a shield (`AxeItemMixin`, every loader).
