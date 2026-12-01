---
title: "Goblin Brood"
sidebar_position: 3
sidebar_image: "/img/screenshots/image39.png"
---

**Goblin Broods** are the most common hostile variant of [Goblins](goblins.md). They flank enemies, scale ladders, ride [Minecrawlers](../minecrawler.md), haul [Wrought Bombs](../../blocks/wrought-bomb.md), and can be temporarily allied with a [Goblin Totem](../../unique-loot/goblin-totem.md).

## Spawning

Goblin Broods appear in the following locations:

* Emerging from [Goblin Nests](../../blocks/goblin-nest.md) in groups of *2–4*⁽¹⁾ when a player comes within *5*⁽¹⁾ blocks
* Inside underground [Goblin Caverns](../../structures/goblin-cavern.md) and [Goblin Warrens](../../structures/goblin-warren.md)
* During an [Ambush](../../mechanics/ambush.md) triggered near an [Abandoned Tent](../../traces/abandoned-tent.md) (*1–3*⁽¹⁾ goblins) or [Bush Crate](../../traces/bush-crate.md) (*50%*⁽¹⁾ chance), often accompanied by a [Goblin Wayfarer](goblin-wayfarer.md)

## Drops

When killed, Goblin Broods drop any picked-up gear and common goblin items (from `entities/goblin`).

<details>
<summary>Click to view full loot table</summary>

<br>

Rolls **1–2** times per kill. Each level of **Looting** adds **0–1** extra item per roll.

| Item | Quantity | Weight | Notes |
| :--- | :--- | :--- | :--- |
| Stick | 0–3 | 25 | |
| Feather | 0–2 | 20 | |
| Iron Nugget | 1–4 | 18 | |
| Raw Chicken | 1–2 | 15 | |
| Raw Rabbit | 0–2 | 12 | |
| Leather | 0–2 | 12 | |
| Fermented Spider Eye | 0–1 | 8 | |
| Flint and Steel | 1 | 5 | 25%–75% durability |
| Rabbit Hide | 0–1 | 3 | |

</details>

## Behavior

Goblin Broods are weak melee attackers (1.0-block step height, 32-block follow range) with configurable health and damage⁽¹⁾. They have a 70% chance to spawn holding a [Crooked Bone](../../equipment/crooked-bone.md). In combat, they circle behind targets, climb ladders, and ride Minecrawlers.

They pick up dropped weapons and helmets (not visible yet), always prioritizing [Goblin Totems](../../unique-loot/goblin-totem.md) in their offhand. Holding a totem makes them permanently hostile and immune to player totems.

They pick up unlit [Wrought Bombs](../../blocks/wrought-bomb.md) items, entities, or blocks within 8 blocks to carry overhead, and also accept bombs from a [Goblin Engineer](goblin-engineer.md) to plant against walls. When a nearby bomb is lit, any brood not carrying one flees.

They can be temporarily allied using a [Goblin Totem](../../unique-loot/goblin-totem.md) (see [Goblin Commanding](../../mechanics/goblin-commanding.md)).

## Lore

<details>
<summary>Click to expand Goblin Brood Lore</summary>

<br>

*Note: While this lore applies to Traces of the Fallen, it is based primarily on Rebirth of the Night's (RotN) lore.*

> <span style="font-family: Georgia, 'Times New Roman', serif;"><em>Goblin Broods are young goblins under two years old, raised in hidden burrows or surface camps. Timid alone unless backed by numbers or older goblins, they learn quickly and should never be mistaken for helpless children.</em></span>

</details>

## Trivia

These were originally THE goblin available in the mod for the first release.

## History

| Version | Changes |
| :--- | :--- |
| **1.0.0** | Added Goblins (later renamed to Goblin Broods). |
| **1.1.0** | Renamed to Goblin Brood. Added spawning from [Goblin Nest](../../blocks/goblin-nest.md), in [Goblin Cavern](../../structures/goblin-cavern.md), and [Goblin Warren](../../structures/goblin-warren.md), [Minecrawler](../minecrawler.md) riding, and [Wrought Bomb](../../blocks/wrought-bomb.md) carrying/breaching behavior. |

*See also: [Goblins](goblins.md)*

1. ↑ Features and stats are configurable.
