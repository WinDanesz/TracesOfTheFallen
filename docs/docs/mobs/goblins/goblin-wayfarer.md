---
title: "Goblin Wayfarer"
sidebar_position: 4
sidebar_image: "https://github.com/user-attachments/assets/c347388f-cfe7-4888-a144-da0624412910"
---

**Goblin Wayfarers** are the often nomadic, adult melee fighters of the [Goblins](goblins.md) tribe. They fight with a Stone Sword and can be temporarily allied using a [Goblin Totem](../../unique-loot/goblin-totem.md).

## Spawning

Goblin Wayfarers do not spawn naturally in biomes or inside underground [Goblin Caverns](../../structures/goblin-cavern.md) and [Goblin Warrens](../../structures/goblin-warren.md). Instead, they spawn on the surface as part of an [Ambush](../../mechanics/ambush.md) when a player approaches a [Bush Crate](../../traces/bush-crate.md) (*50%*⁽¹⁾ chance) or [Abandoned Tent](../../traces/abandoned-tent.md), often leading a group of [Goblin Broods](goblin-brood.md).

## Drops

When killed, Goblin Wayfarers roll *1–2* times on the `entities/goblin` loot table:

* *0–3* Stick (weight: 25)
* *0–2* Feather (weight: 20)
* *1–4* Iron Nugget (weight: 18)
* *1–2* Raw Chicken (weight: 15)
* *0–2* Raw Rabbit (weight: 12)
* *0–2* Leather (weight: 12)
* *0–1* Fermented Spider Eye (weight: 8)
* *1* Flint and Steel at 25%–75% durability (weight: 5)
* *0–1* Rabbit Hide (weight: 3)

Each level of Looting can add *0–1* extra item per roll. They also have a standard chance to drop their equipped Stone Sword.

## Behavior

Goblin Wayfarers are melee fighters (`0.2` movement speed and `32`-block follow range) with configurable maximum health and attack damage⁽¹⁾. They always spawn equipped with a Stone Sword in their mainhand.

Inheriting their AI from [Goblin Broods](goblin-brood.md), Goblin Wayfarers circle around targets to strike from behind, climb ladders, ride [Minecrawlers](../minecrawler.md) as mounts, and flee when a nearby [Wrought Bomb](../../blocks/wrought-bomb.md)'s fuse is lit. Unlike Goblin Broods, they do not pick up dropped items or armor off the ground, nor do they carry or deliver Wrought Bombs.

### Goblin Commanding

*Main page: [Goblin Commanding](../../mechanics/goblin-commanding.md)*

Goblin Wayfarers are susceptible to [Goblin Totems](../../unique-loot/goblin-totem.md) and become allied when within 16 blocks of a player holding an active totem. If the player unequips or deactivates the totem for 1 second, the wayfarer turns neutral for 3 seconds before becoming hostile again.

If the number of goblins within a 32×16×32 area reaches *6*⁽¹⁾, they break any totem alliance and turn hostile.

## Lore

<details>
<summary>Click to expand Goblin Wayfarer Lore</summary>

<br>

*Note: While this lore applies to Traces of the Fallen, it is based primarily on Rebirth of the Night's (RotN) lore.*

> <span style="font-family: Georgia, 'Times New Roman', serif;"><em>Goblin Wayfarers are young adult goblins, typically between two to three years oldm who leave the safety of secluded burrows and underground warrens to scout, scavenge, and raid across the surface. Bolder and better armed than young broods, wayfarers frequently lead small raiding parties or guard surface camps while searching for food and ancient brass relics to bring back to their tribe.</em></span>

</details>

## History

| Version | Changes |
| :--- | :--- |
| **1.1.0** | Added Goblin Wayfarers. |

## Related Pages

* [Goblins](goblins.md)
* [Goblin Brood](goblin-brood.md)
* [Goblin Commanding](../../mechanics/goblin-commanding.md)
* [Goblin Totem](../../unique-loot/goblin-totem.md)
* [Bush Crate](../../traces/bush-crate.md)
* [Abandoned Tent](../../traces/abandoned-tent.md)
* [Ambush](../../mechanics/ambush.md)

1. ↑ Features and stats are configurable.
