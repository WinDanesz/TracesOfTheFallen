---
title: "Goblin Shaman"
sidebar_position: 11
---

**Goblin Shamans** are the spiritual leaders of the [Goblins](goblins.md) tribe. They avoid melee, keep their distance and cast spells. The colored feathers on a shaman's headdress decide which spells it knows.

## Spawning

Goblin Shamans do not spawn naturally. They are placed as persistent inhabitants of:

* **[Goblin Caverns](../../structures/goblin-cavern.md)**, standing next to the fire rune
* **[Goblin Warrens](../../structures/goblin-warren.md)**, standing next to the fire rune in the central Hall
* **Goblin camps in the [Ancient Vault](../../structures/ancient-vault.md)** (50% chance per camp)

## Drops

Goblin Shamans use the same `entities/goblin` loot table as the [Goblin Brood](goblin-brood.md).

## Behavior

Goblin Shamans have *30*⁽¹⁾ health, deal *2*⁽¹⁾ melee damage and move slowly (`0.18` movement speed). When a target comes within 9 blocks, they strafe away from it. Between fights they perform tribal dances. They can be swayed with a [Goblin Totem](../../unique-loot/goblin-totem.md) like other common goblins (see [Goblin Commanding](../../mechanics/goblin-commanding.md)).

### Feathers and schools

Each shaman spawns with 1-3 feathers. Each feather belongs to one of three schools of magic:

| Feather color | School |
| :--- | :--- |
| Blue | **Animism** |
| Green | **Soul Flame** |
| Red | **Pyromancy** |

A shaman's **mastery** in a school is the number of feathers it has of that school (0-3). A spell can only be cast with enough mastery in its school. All shamans also know **Support** spells, where the mastery is the total number of feathers.

Spells are only cast at targets the shaman can see within 16 blocks. Higher-tier spells have longer cooldowns.

### Spells

| Spell | School | Mastery | Effect |
| :--- | :--- | :---: | :--- |
| Reanimated Bones | Animism | 1 | Knocks back nearby enemies, then raises 3 [Goblin Skeletons](goblin-skeleton.md), or 1 [Tinybones](tinybones.md) (25% chance). Only cast while the shaman has fewer than 3 minions. |
| Summon Spectre | Animism | 2 | Summons a [Specter](../specter.md) that fights for the shaman, if it has none. |
| Seeking Orb | Animism | 3 | A slow homing orb that shocks nearby targets for *8*⁽¹⁾ damage. |
| Chill Pulse | Soul Flame | 1 | A frost burst dealing *5*⁽¹⁾ magic damage and Slowness II for 21 seconds to enemies within 6 blocks. |
| Lifesteal Will-O'-Wisp | Soul Flame | 2 | A homing wisp that deals *7*⁽¹⁾ damage and heals the shaman for half of it. |
| Void Slash | Soul Flame | 3 | A fast slash projectile dealing *12*⁽¹⁾ damage. |
| Heat Wave | Pyromancy | 1 | A fire burst dealing *3*⁽¹⁾ fire damage within 5 blocks and setting targets on fire for *4*⁽¹⁾ seconds. |
| Fireball | Pyromancy | 2 | A fire orb dealing *4*⁽¹⁾ damage and setting the target on fire for *4*⁽¹⁾ seconds. |
| Magma Blast | Pyromancy | 3 | A lobbed blast that explodes for *8*⁽¹⁾ damage, sets targets on fire for *5*⁽¹⁾ seconds and leaves a magma pool dealing *3*⁽¹⁾ damage on contact. |
| Bone Rattle | Support | 1 | Gives Speed I for 15 seconds to goblins within 12 blocks. |
| Blood Totem | Support | 2 | Places a Blood Totem that gives Strength I and Regeneration I to goblins within 15 blocks. |

Cooldowns per tier:

| Tier | Attack spells | Support spells |
| :--- | :--- | :--- |
| 1 | 3-5 seconds | 18-22 seconds |
| 2 | 8-10 seconds | 28-34 seconds |
| 3 | 12-15 seconds | - |

## History

| Version | Changes |
| :--- | :--- |
| **1.1.0** | Added Goblin Shamans. |

## Related Pages

* [Goblins](goblins.md)
* [Goblin Skeleton](goblin-skeleton.md)
* [Tinybones](tinybones.md)
* [Bone Rattle](../../items/bone-rattle.md)
* [Ancestral Claw Necklace](../../items/ancestral-claw-necklace.md)

1. ↑ Features and stats are configurable.
