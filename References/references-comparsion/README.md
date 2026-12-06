# Revision comparison

Only changed IDs with data in both revisions, limited to the data types retained in the supplied comparison. No
added/removed-only definitions or empty tables.

| Data&emsp;&emsp;&emsp;&emsp;&emsp;&emsp;&emsp;&emsp;&emsp;&emsp;&emsp;&emsp;&emsp;&emsp;&emsp;&emsp; | Entries&emsp;&emsp; |
|:-----------------------------------------------------------------------------------------------------|---------------------|
| [Enums](comparsion/enums.md)                                                                         | 166                 |
| [Graphics](comparsion/graphics.md)                                                                   | 85                  |
| [Identity Kits](comparsion/identity-kits.md)                                                         | 9                   |
| [Interfaces](comparsion/interfaces.md)                                                               | 692                 |
| [Inventories](comparsion/inventories.md)                                                             | 55                  |
| [Items](comparsion/items.md)                                                                         | 1                   |
| [Npcs](comparsion/npcs.md)                                                                           | 289                 |
| [Params](comparsion/params.md)                                                                       | 20                  |
| [Quickchat Categories](comparsion/quickchat-categories.md)                                           | 9                   |
| [Quickchat Phrases](comparsion/quickchat-phrases.md)                                                 | 42                  |
| [Render Animations](comparsion/render-animations.md)                                                 | 89                  |
| [Scenery](comparsion/scenery.md)                                                                     | 336                 |
| [Scripts](comparsion/scripts.md)                                                                     | 1,572               |
| [Varbits](comparsion/varbits.md)                                                                     | 75                  |

**Total: 3,440 entries.**

## Comparison rules

- Numeric IDs are compared within each type; no automatic cross-ID migration is inferred.
- Header-only definitions on either side are excluded. Inline values are copied from the supplied dumps; a dash is an
  absent field.
- Items, NPCs and scenery list potential identity replacements, requiring substantially different names (
  case/punctuation ignored; spelling similarity of 80% or higher omitted) and disjoint model sets, or for NPCs low model
  overlap (at most 30% Jaccard overlap) with changed interaction options. This is a conservative filter, not proof of
  identity; same-name replacements and ambiguous/unnamed entries may be missed.
- Interfaces and scripts use direct file links. Scripts are grouped by the 578 trigger.
- Items, NPCs, scenery, enums and Quick Chat categories list one entry per ID. Each links to
  `comparsion/definitions/<type>/<id>.md`, which shows the two definitions side by side: the left side is always the
  530 revision and the right side is always the 578 revision.