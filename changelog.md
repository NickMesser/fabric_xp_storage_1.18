###0.6.0
    Updated to Minecraft 26.1.2 (Fabric and NeoForge, requires Java 25).
    Moved to Mojang's official mappings, 26.x is unobfuscated.
    Hover text now renders through the vanilla nametag pipeline.
    Glint and the xp remover model switch are data components now.
    Recipes converted to the 26.1 ingredient format.
    The Patchouli handbook waits for a Patchouli 26.x release, the
    integration is in place and activates automatically once it exists.

###0.5.0
    Updated to Minecraft 1.21.1.
    Now available for NeoForge as well as Fabric, restructured on the Architectury API.
    Item nbt moved to data components (obelisk keeps its stored xp and lock, xp remover keeps its mode).
    Fluid pipes connect through the Fabric transfer api or the NeoForge fluid capability.

###0.4.11-r
    Updated to Minecraft 1.20.1.
    Fixed the xp text above the Obelisk not updating, chunk glitches and ghost blocks.
    Fixed the Handbook not opening with newer Patchouli versions.
    Fixed water not flowing correctly around waterlogged Obelisks.

###0.4.10-r
    XP Rod recipe changed from smithing to shapless crafting.
    Added changelog file.