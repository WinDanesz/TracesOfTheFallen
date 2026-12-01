---
title: "Goblin Brute"
sidebar_position: 9
---

**Goblin Brutes** are the muscle of the [Goblins](goblins.md) tribe: hard hitters that fly into bursts of rage in combat. Once a brute has tasted blood, no [Goblin Totem](../../unique-loot/goblin-totem.md) can sway it.

## Spawning

Goblin Brutes do not spawn naturally. They are placed as persistent inhabitants of:

* **[Goblin Caverns](../../structures/goblin-cavern.md)**, as part of the garrison alongside a [Goblin Shaman](goblin-shaman.md) and a [Goblin Trapper](goblin-trapper.md)
* **[Goblin Warrens](../../structures/goblin-warren.md)**, guarding the idol vault together with a [Goblin Warrior](goblin-warrior.md)

## Drops

Goblin Brutes use the same `entities/goblin` loot table as the [Goblin Brood](goblin-brood.md), and can drop their weapon.

## Behavior

Goblin Brutes have *12*⁽¹⁾ health but deal *6*⁽¹⁾ damage, more than any other common goblin. Each spawns holding either a Stone Axe or a [Primitive Mace](../../equipment/primitive-mace.md) (50% each).

### Rage

When a brute has a living target, it enters a rage for 4 seconds: it shows angry particles and its movement speed rises from `0.2` to `0.28`. After the rage ends, it needs 30 seconds before it can rage again.

### Tasting blood

A brute that takes damage or hits something "tastes blood" and becomes permanently immune to [Goblin Totems](../../unique-loot/goblin-totem.md). This is saved with the mob, so a brute that has fought once can never be allied again. An untouched brute can still be swayed (see [Goblin Commanding](../../mechanics/goblin-commanding.md)).

## History

| Version | Changes |
| :--- | :--- |
| **1.1.0** | Added Goblin Brutes. |

## Related Pages

* [Goblins](goblins.md)
* [Primitive Mace](../../equipment/primitive-mace.md)
* [Goblin Commanding](../../mechanics/goblin-commanding.md)

1. ↑ Features and stats are configurable.
