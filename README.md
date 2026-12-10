# ValkyriaOutposts

FAWE-defined scheduled faction capture events with GUI administration and live boss bars.

## Downloads and compatibility

| Server target | Java | Final JAR name | Download |
| --- | --- | --- | --- |
| **Paper 1.18.2** | 17 | `MiraOutposts_1.18.2.jar` | [Download 1.18.2 JAR](https://github.com/FiveSOCE/Valkyria-Outposts/releases/download/dev-1.18.2/MiraOutposts_1.18.2.jar) |
| **Paper 1.21.11–26.3** | Java 21 baseline; Paper 26.3 requires Java 25 | `ValkyriaOutposts_1.21.11-26.3.jar` | [Download modern JAR](https://github.com/FiveSOCE/Valkyria-Outposts/releases/download/valkyria-modern-1.21.11-26.3/ValkyriaOutposts_1.21.11-26.3.jar) |

**Build status:** Source `58121b5` passed [CI run 47954426497](https://github.com/FiveSOCE/Valkyria-Outposts/actions/runs/47954426497); published asset SHA-256: `ea559ef55cafa2f5bcdc15252c8ab9bc4fc02146dc030b95cc9b7327777f1f37`.

**Installation:** Back up plugin data, remove older JAR copies and install only the build matching your server. Never install both builds together.

[Legacy source](https://github.com/FiveSOCE/Valkyria-Outposts/tree/compat/1.18.2) · [Modern source](https://github.com/FiveSOCE/Valkyria-Outposts) · [All releases](https://github.com/FiveSOCE/Valkyria-Outposts/releases)

## Requirements

- Paper 1.21.11 through 26.3
- Java 21
- MiraCore
- MiraFactions
- FastAsyncWorldEdit 2.15.3+
- MiraBoosters optional
- MiraCosmetics optional

FAWE supplies the WorldEdit API/selection system and replaces the old radius/coordinate creation workflow.

## Creating an Outpost

1. Create a normal FAWE cuboid selection with the wand or `//pos1` / `//pos2`.
2. Run `/outpost`.
3. Click **Create From FAWE Selection**.
4. Enter the outpost ID in chat.
5. Configure capture time, reward channels, individual multipliers and schedule in the editor.
6. Start the outpost manually or configure automatic rotation/scheduling.

The selected X/Z footprint defines the capture zone; Y is intentionally ignored so players can capture anywhere vertically inside that footprint.

Selections overlapping MiraFactions SafeZone are rejected.

## GUI Administration

The main `/outpost` GUI provides:

- Create From FAWE Selection
- configured outpost list
- Start All
- Stop All
- pagination

Each outpost editor supports:

- replacing the FAWE region
- capture time
- independent reward channels and multipliers
- manual start/stop
- repeating schedule
- scheduled run length
- console-command capture rewards
- deletion with confirmation

## Event Lifecycle

### Start

Starting an outpost:

- marks it RUNNING
- clears old capture progress
- retains existing ownership
- enables boss-bar/capture processing
- enables the eventual owner's configured multiplier

### Stop

Stopping an outpost:

- marks it STOPPED
- clears active progress
- hides the boss bar
- disables the multiplier contribution
- retains last-owner context for administration/history

## Capture Rules

Only RUNNING outposts can be captured.

- no faction present → progress resets
- exactly one eligible non-owner faction → capture progresses
- multiple factions → CONTESTED; pause while the capturing faction remains present
- current owner present → CONTROLLED
- configured capture time reached → ownership changes; default 30 seconds of capture protection

`OutpostCapturedEvent` fires after a successful ownership change.

## Boss Bar

Players physically inside a running outpost receive live capture state such as:

```text
UNCLAIMED
<Faction> CAPTURING 12/30s
CONTESTED
CONTROLLED BY <Faction>
```

The bar is intentionally kept compact so capture state remains readable during PvP.

## Multiplier Channels

Built-in examples include:

| Channel | Intended use |
| --- | --- |
| `xp` | XP multiplier |
| `mob_drops` | Mob-drop multiplier |
| `shop_sell` | Sell-value multiplier |
| `crate_chance` | Crate-related multiplier consumer |
| `spawner_rate` | MiraSpawners production multiplier |

Custom channel IDs are supported. They only affect gameplay when another plugin consumes that channel.

`OutpostsApi.multiplier(factionId, channel)` returns active faction-owned Outpost multipliers.

`OutpostsApi.playerMultiplier(playerId, channel)` can combine:

1. active faction-owned outpost multipliers
2. optional MiraBoosters global/personal multipliers

## Capture Rewards

In addition to the held multiplier, an outpost can execute configured console commands when ownership changes.

Supported placeholders include:

```text
%outpost%
%faction%
%faction_id%
%previous_owner%
```

## Scheduling and Strategic Rotation

Each outpost can use its own repeating schedule, including common intervals from 30 minutes through 24 hours, with a configurable run length.

Strategic rotation can instead control an explicit set of outpost IDs. Rotation supports:

- configurable interval
- configurable active count
- ordered or random selection
- persisted rotation state
- manual `/outpost rotate`

Outposts managed by strategic rotation ignore their individual schedule so the two scheduling systems cannot fight each other.

## MiraCosmetics Integration

MiraCosmetics can own Outpost presentation for:

- event start
- capture start
- contested state/pulses
- capture completion
- event stop

Audience can be server-wide, faction-scoped or local/visual-only depending on the event. Player Visual and Audio toggles remain respected independently.

## Permissions

| Permission | Default | Purpose |
| --- | --- | --- |
| `miraoutposts.use` | Everyone | Opens/views Outposts GUI. |
| `miraoutposts.admin` | OP | Creates, edits, starts, stops, schedules, rotates and deletes outposts. |

## API

The public Outposts service exposes:

- outpost snapshots and lookup
- capture progress
- RUNNING state
- faction multiplier by channel
- combined player multiplier
- outposts held by faction
- `OutpostCapturedEvent`

Create/edit/start/stop/schedule/capture/delete operations are written to MiraCore audit history.

## Existing Data Migration

Old v0.1.x radius-based outposts are converted to equivalent rectangular X/Z regions during load. Existing migrated outposts default to STOPPED so administrators can review them before starting a new event.


## Dependencies and installation

- **Required:** MiraCore, MiraFactions, FastAsyncWorldEdit; matching Paper version and Java runtime.
- **Optional integrations:** MiraBoosters, MiraCosmetics.
- Back up plugin data, remove old JARs, and restart after installing the appropriate release.

## Commands

| Command | Purpose |
| --- | --- |
| `/outpost` | Open and manage ValkyriaOutposts |

## Migration compatibility

Legacy Java API and event classes, permission nodes, capture regions, faction ownership and rotation data remain supported. Existing files are copied without overwriting destination files. Conflicting initial outpost databases block migration. Back up both directories and never install both JARs. Verify capture regions and rotations on staging.


## Multiple rewards and directional travel

Use Reward Channels or Custom Reward in the editor, then enter `xp 1.5` (example) or `xp 0` to remove a boost. Multiple channels can coexist. Per-outpost settings override default capture time and protection; the GUI displays remaining protection when opened. Loot KOTH drops every configured stack once; the random maximum setting is obsolete. `/outpost <direction>` and `/o <direction>` use configured north/south/east/west warps. Ownership persists across stop/start while boosts are inactive when stopped.

## Typed outposts
Select Mob, Farm or Loot KOTH in the editor while stopped. Mob and Farm protect ownership for 30 minutes and drop one configured physical item on capture. Loot KOTH has no protection and drops its fixed table on capture and every 10 minutes of uninterrupted running ownership. Click items in your own inventory to copy loot templates; right-click to remove. Default boosts are x1.25, configurable. Twilight Zone spawner integration is deferred. Crop sale pricing is consumed by the matching ValkyriaShop build.

### Capture item editor
Mob and Farm outposts have a dedicated Capture Key / Item Drop editor. Click an inventory item to copy a single physical item, or right-click the centre to clear it. No command or crate ID is required. Leave empty for no capture item. Only use repeatable items, not unique signed vouchers or equipment: copying unique item metadata does not issue new serials. Automatic rotation defers while capture protection remains.
