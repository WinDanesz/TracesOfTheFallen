---
title: "Haunting"
sidebar_position: 1
---

**Haunting** is a hidden karma system. Every player has a haunting level from 0 to 100 that rises when they disturb the dead and falls when they treat the dead with respect. A high haunting level attracts [Specters](../mobs/specter.md) and, later, [Specter Graspers](../mobs/specter-grasper.md).

## Raising haunting

| Action | Haunting |
| :--- | :---: |
| Breaking a [Lost Corpse (Skeleton)](../traces/lost-corpse-skeleton.md) | +3⁽¹⁾ |
| Digging up a [Grave Marker](../traces/grave-marker.md) | +2⁽¹⁾ |
| Wearing a [Veiled Mask](../unique-loot/veiled-mask.md) | +1 every 3 seconds⁽¹⁾ |

The first time your haunting rises above 0 you get the advancement *Haunted*.

## Lowering haunting

| Action | Haunting |
| :--- | :---: |
| Burying an exposed [Lost Corpse (Skeleton)](../traces/lost-corpse-skeleton.md) with a shovel | -3⁽¹⁾ |
| Placing a flower on a [Grave Marker](../traces/grave-marker.md) | -2⁽¹⁾ |
| Killing a haunting mob with a golden sword, pickaxe, axe, shovel or hoe | -1⁽¹⁾ (costs the tool 5 durability) |
| Staying near a [Dreamcatcher](../blocks/dreamcatcher.md) | Slowly lowers it, faster at night, but not below 20 |

Burying corpses, placing flowers and reading a [Bundle of Lost Letters](../unique-loot/bundle-of-lost-letters.md) also give [Bliss](../effects/bliss.md).

## Haunting spawns

Above a haunting level of 50, a haunting mob may appear near you at random: every second there is a 1 in 20 chance, as long as no other Specter is within 30 blocks. It appears within a few blocks of you and attacks right away.

| Haunting level | What appears |
| :--- | :--- |
| 51-84 | [Specter](../mobs/specter.md) |
| 85-94 | [Specter](../mobs/specter.md) or [Specter Grasper](../mobs/specter-grasper.md) (50% each) |
| 95-100 | [Specter Grasper](../mobs/specter-grasper.md) |

Haunting spawns do not happen in Peaceful or in Creative mode. They also pause:

* for 5 minutes after a Specter Grasper appears
* for 10 minutes after you kill a Specter Grasper
* for *20*⁽¹⁾ minutes after a haunting mob kills you
* while you stand within *2*⁽¹⁾ blocks of a [Subtorch](../blocks/subtorch.md)

## Protection

* **[Subtorch](../blocks/subtorch.md):** blocks haunting spawns while you stand next to it.
* **[Dreamcatcher](../blocks/dreamcatcher.md):** slowly lowers your haunting while you are nearby.
* **[Serenity](../effects/serenity.md):** Specters do not target players who have Serenity. Burning [Incense](../items/incense.md) gives it.

## Reading your haunting

* The **[Lost Woods](../paintings/lost-woods.md)** (In the Woods) painting changes at haunting levels 20, 40 and 70, and the player on it fades as haunting rises.
* The **[Resting Mischief](../paintings/resting-mischief.md)** painting changes at haunting levels 20 and 40.
* An **[Armillary](../unique-loot/armillary.md)** spins uncontrollably when used by a player with a haunting level of 50 or more.

## Commands

Operators can read and set a player's haunting:

* `/gethauntingprogress <player>`
* `/sethauntingprogress <player> <progress>`

## History

| Version | Changes |
| :--- | :--- |
| **1.0.0** | Added Haunting. |
| **1.1.0** | Added Specter Graspers, the spawn pauses, golden-tool kills, the Subtorch and the Dreamcatcher. |

## Related Pages

* [Specter](../mobs/specter.md)
* [Specter Grasper](../mobs/specter-grasper.md)
* [Bliss](../effects/bliss.md)
* [Subtorch](../blocks/subtorch.md)
* [Dreamcatcher](../blocks/dreamcatcher.md)

1. ↑ Features and stats are configurable.
