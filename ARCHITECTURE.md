# Better Than Hunger — implementation architecture

## Target

- Minecraft 1.21.1
- NeoForge 21.1.252
- Java 21
- ModDevGradle 2.x
- Mod ID: `betterthanhunger`

## Design rules

1. The logical server owns all survival simulation and player survival state.
2. Health and hunger remain separate mechanics; they share condition and penalty evaluation.
3. Conditions are derived from authoritative values rather than stored as independently mutable flags.
4. Client state is a read-only synchronized projection used for HUD rendering.
5. Vanilla food level remains the compatibility-facing hunger value unless a specific mechanic requires otherwise. Custom fat, exhaustion bookkeeping, and poisoning are stored separately.
6. Avoid mixins and invasive replacement of vanilla systems until NeoForge events and public APIs prove insufficient.
7. Keep numeric thresholds and balancing values centralized in configuration/constants rather than scattering literals through event handlers.

## Package layout

Base package: `com.kirikokrisov.betterthanhunger`

- `BetterThanHunger` — mod entry point and lifecycle wiring.
- `config/` — server gameplay configuration.
- `registry/` — attachment, payload, and other registry declarations.
- `survival/` — persistent player data and simulation.
  - `PlayerSurvivalData` — fat reserve, custom exhaustion, poisoning timer/state.
  - `SurvivalManager` — tick orchestration and state snapshots.
  - `SurvivalConditions` — derived health, hunger, and fat conditions.
  - `HungerHandler` — food depletion, activity exhaustion, fat reserve.
  - `HealthHandler` — regeneration rules and health thresholds.
  - `FoodHandler` — food-value overrides and poisoning rules.
  - `PenaltyHandler` — unified movement, jump, swim, mining, and combat effects.
- `event/` — thin NeoForge event adapters; no gameplay rules should live here.
- `network/` — server-to-client synchronization of HUD-relevant state.
- `client/` — client cache and HUD only; never authoritative gameplay.
- `util/` — small shared helpers, if needed.

## Tick and event flow

1. Player tick event identifies the logical server player.
2. Survival data is loaded from the player attachment.
3. Hunger/fat/exhaustion and poisoning are advanced.
4. Health and hunger conditions are derived from current authoritative values.
5. A single penalty evaluation resolves the strongest applicable restriction for each action.
6. Changed HUD state is synchronized to that player's client.
7. Client HUD renders labels and custom reserve information without modifying gameplay state.

Event subscribers should delegate to the relevant handler. This keeps event ordering and NeoForge API details out of the core simulation.

## Player data

Use a NeoForge data attachment for custom persistent state. The attachment must be copied on death according to the intended death rule and synchronized explicitly to the owning client. Do not serialize transient derived conditions; recalculate them after load.

Initial custom fields:
- fat reserve (bounded numeric value);
- custom exhaustion accumulator, if vanilla exhaustion cannot represent the intended rules safely;
- food-poisoning duration and source/severity metadata only if gameplay needs it;
- schema/version marker for future data migration.

## Compatibility strategy

- Preserve vanilla food-level semantics where possible so other mods can continue to read and modify food level.
- Centralize food changes and avoid blindly overwriting another mod's food properties every tick.
- Prefer NeoForge events and attributes over mixins.
- Do not assume that vanilla Hopper crafting restrictions or item recipes belong in this survival module; those belong to a later food/economy integration layer.
- Test dedicated server and multiplayer synchronization, not only an integrated client.

## Implementation milestones

1. Build foundation, mod metadata, entry point, and smoke-test launch.
2. Player attachment and persistence/synchronization.
3. Hunger/fat simulation and exhaustion.
4. Health conditions and regeneration.
5. Unified penalties and action restrictions.
6. Food poisoning.
7. HUD and concise condition labels.
8. Food rebalance and cross-mod compatibility tests.

## Balance rules supplied for this project

- Ordinary food hunger restoration is generally reduced to half of its original vanilla value.
- Unprocessed vegetables restore one quarter of their original value.
- Bread is not craftable through the ordinary vanilla crafting recipe; its production chain is handled by the later food/economy implementation.
- HUD condition labels should be short (for example: Hurt, Peckish, Plump, Starving), without long explanatory tooltips.

Exact BTW thresholds and timing values must be checked against the source design before they are hard-coded. The architecture intentionally keeps those values centralized.
