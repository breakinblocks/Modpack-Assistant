# Changelog

## 1.20.1-1.0.11

- Release JARs now exclude GameTest classes and test structures. The GameTest development run still loads the full suite.

## 1.20.1-1.0.10

- Added instance-wide datapacks and TOML policies for default selection, required packs and
  conflict priority. Local resource packs support required selection, ordered pins and
  per-pack compatibility overrides.

## 1.20.1-1.0.9

First release for Minecraft 1.20.1 and Forge 47.4, with the same commands as 1.21.1-1.0.9.

### Changed

- Item output from `/mpa print`, `/mpa hand` and `/mpa copy` uses item NBT, since 1.20.1 has no item
  components. Give strings look like `minecraft:diamond_pickaxe{Damage:7}`, the KubeJS formats use
  `Item.of(id, count, nbt)` and an `nbt` field, the CraftTweaker format uses `.withTag(...)`, and the
  JSON and CSV formats name the column `nbt`.
- Player captures through `ShowoffClient.capture(...)` take 1.20.1 item NBT for `equipment`
  (`{id: "minecraft:diamond_sword", Count: 1b}`).

## 1.21.1-1.0.9

### Added

- `/mpa chunkthroughput <radius> [x] [z]` generates every chunk within a circle of that many chunks
  around the given block position (or the player, or world spawn) and reports how many chunks per
  second the server generated, overall and per worker thread. Chunks that were already loaded are
  counted separately. The run shows progress and can be stopped with `/mpa cancel`. Radius goes up
  to 5000 chunks. Contributed by @Asbestosstar in breakinblocks/Modpack-Assistant#5.
- `/mpa showBarriers on` draws every barrier block as a see-through red cube with the barrier
  sign, with no faces between neighbouring barriers, so walls and floors read as one surface.
  `/mpa showBarriers off` hides them again. The setting is saved in the client config, starts off,
  and needs the mod on the client. Based on Show Barriers by Rylex
  (LegendaryRylex/showbarriers, MIT).

## 1.21.1-1.0.8

### Added

- `/mpa showoff player <name|UUID>` opens the showoff preview on a player model wearing that
  player's skin, including outer layers, slim arms and cape. Another name or UUID can be typed into
  the preview to switch skins.
- A Limbs panel in the player preview sets pitch, yaw and roll for the head, body, arms and legs,
  from -180 to 180 degrees each.
- An equipment popup in the player preview fills the armor and hand slots from a searchable item
  list. Equipment follows the limb pose and shows in screenshots.
- `ShowoffClient.capture(...)` renders a structure, entity or player straight to a PNG file
  without opening the preview, for client mods and tools that make images in bulk. Player
  captures use the ID `minecraft:mannequin`, take `profile`, `equipment` and `Pose` NBT, and wait
  for the skin to download. The README has the details.

## 1.21.1-1.0.7

### Added

- Yaw and Pitch sliders under the showoff preview set either angle on its own, in whole degrees.
  Scroll over a slider to step it by one degree.

### Changed

- A newly opened showoff preview keeps the yaw and pitch of the last one until the game is closed,
  whether they were set by a slider, a drag or `/mpa showoff angle`. Zoom and pan still reset.
  Reset view goes back to the default angle for later previews too. Scripts that need a known angle
  should send `angle` or `reset` after opening.
- The showoff preview area is a little shorter to make room for the sliders, so a screenshot taken
  without a size comes out slightly shorter.

## 1.21.1-1.0.6

### Fixed

- Sped up `/mpa findConflicts` on large packs.

## 1.21.1-1.0.5

### Added

- `/mpa showoff structure <template>`, `/mpa showoff file <name>` and `/mpa showoff entity <entity> [nbt]`
  open an isometric preview of a structure template, a structure file from the structure grab folder,
  or an entity, with drag to rotate, right-drag to pan, scroll to zoom, a 16 colour or transparent
  background, and a screenshot button that saves only the preview.
  `angle`, `zoom`, `pan`, `reset`, `background`, `screenshot` and `close` subcommands do the same
  from commands, so a script or MCP server can drive it through `/execute as <player>`. Needs the
  mod on the client.

### Changed

- `/mpa opsword` no longer puts Knockback on the sword.

### Fixed

- `/mpa copy` run by a fake player, such as a mod's automation, no longer fails with an error; it
  prints the click-to-copy text instead.

## 1.21.1-1.0.4

### Added

- `/mpa structureGrab <from> <to> [name]` saves a region of the world as a structure file, taking
  its corners the way `/fill` does, or from `pos1`/`pos2` corners set while walking a build.
  Writes both `.nbt` and `.snbt` into `modpackassistant/structures/`.

### Changed

- The short command alias is now `/mpa` instead of `/ma`, which clashed with Mystical Agriculture.

## 1.21.1-1.0.3

### Changed

- Changed `/ma copy` output to use a quantity of 1 by default while retaining larger stack counts and
  item components ([#1](https://github.com/breakinblocks/Modpack-Assistant/issues/1)).

### Fixed

- Prevented read-only region scans from generating chunks and set a bounds for block-search results.
- Added loot-table dependency validation before simulation and excluded unsafe functions and global loot modifiers.
- Restored vanilla message fallbacks, argument suggestions, and lowercase aliases.
- Corrected shapeless matching, mirrored shaped recipes, and shaped/shapeless conflict detection.
- Made recipe comparisons, entity removal, and structure-loot testing bounded and cancellable.
- Corrected spawn simulation to honor declared pack sizes and recheck loaded chunks during simulation.
- Added rejection of oversized clipboard exports before network encoding.
- Required safe supported dimension-teleport destinations without clearing blocks.
- Preserved component mining drops and prevented report-file overwrites.

## 1.21.1-1.0.2

### Added

- Added `/ma locateBlock <block> <chunk_radius>` to find every placement of a block across a chunk region,
  list the nearest ten in chat with click-to-teleport coordinates, and write the full list to
  `logs/modpackassistant/blocks/`. Handy for checking that a worldgen feature is actually placing.

## 1.21.1-1.0.1

### Fixed

- Corrected `/ma testStructureLoot` to take the structure as a registry key argument, matching vanilla `/place structure`.

## 1.21.1-1.0.0

Initial Release
