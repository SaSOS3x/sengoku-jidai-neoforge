# Sengoku Jidai — NeoForge 1.21.1

A NeoForge 1.21.1 port of **Sengoku Jidai**, the Sengoku-period overhaul originally made for
Fabric by **tannerstaheli88-dev**. The mod adds Japanese weapons and armour, samurai and yokai,
bosses, biomes, structures, world generation and a posture/parry combat layer.

This repository is the NeoForge port. **Russian version:** [README.ru.md](README.ru.md).

## Branches

| Branch | Purpose |
|---|---|
| `main` | **Original NeoForge port baseline** — no Mamoru fixes, no round reports. Build from here for an unmodified port. |
| `mamoru` | **Fixes and changes for the NeoForge port** (active). One fix = one commit where possible. `DIFFERENCES.md` and `PATCH_NOTES.md` in this branch describe what differs from the original and from `main`. |
| `mai` | Reserved for the upstream original mod source (Fabric); populated separately. |

Please send fixes/PR-style changes to `mamoru`, do not commit them to `main`.

## Requirements

- Minecraft **1.21.1**
- NeoForge **21.1.x** (developed against 21.1.264; also tested on the TLauncher/NeoForge 21.1.268 runtime)
- Java **21**
- Optional companion mods: `sjw_client` (client HUD/visuals), `limbdamage` (limb health),
  `sj_mamoru_addon`, `sjw_skills`, Better Combat, Distant Horizons, Lithostitched, etc.

## Build

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21'
.\gradlew.bat build --console=plain --no-daemon
```

The jar is written to `build/libs/sengoku-2.1.5+mc1.21.1.jar` (about 497 MB — the mod ships its
own assets and music). Copy it into the instance's `mods/` folder together with the other mods of
the pack.

## Notes

- The `mamoru` branch currently carries the NeoForge fixes (Umi Bōzu, Keneo, iron durability,
  attachment persistence, structure `/locate` self-tests, etc.).
  See `DIFFERENCES.md` and `PATCH_NOTES.md` on that branch.
- Backstab/stealth fixes are addon logic and live in `sj_mamoru_addon` (`dev`), not in this mod.
- The original design, assets, datapacks and world generation belong to the upstream
  **Sengoku Jidai** project; see `LICENSE` and the upstream repository for licensing/credits.
- The `mamoru` branch also contains an inert test hook (`SengokuAutoTest` / `SengokuStructureAutoTest`);
  it only runs when the game is launched with `-Dsengoku.autotest=1` /
  `-Dsengoku.autotest.structures=1`.
