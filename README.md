# FreeLife for Spigot 1.21.1

FreeLife is a multi-purpose survival server utility plugin. This package is a **binary-preserving Spigot 1.21.1 compatibility port** of the supplied `FreeLife 0.1.29` JAR.

## Important source note

Only the compiled JAR was supplied, and no original FreeLife Java source repository was available in the connected GitHub account. To avoid silently removing or changing server features, this port keeps every original runtime class byte-for-byte and replaces only the Bukkit plugin descriptor with a Spigot 1.21.1 descriptor.

This Git checkout contains the released JAR, validation/provenance reports, and build recipes. The original runtime Java sources are not present. The matching compatibility builder source and replacement descriptor have been restored from the version 0.1.30 compatibility archive. The original input JAR is not included pending confirmation that it may be redistributed; the checkout cannot regenerate the release without it.

The validation report records checks performed when the compatibility package was created. The published release can be checked independently against its recorded output SHA-256; original/output class equality cannot be independently repeated without the original JAR.

## Target environment

- Minecraft: `1.21.1`
- Server: Spigot / CraftBukkit-compatible server
- Java: `21`
- Plugin version: `0.1.30`
- Main class: `com.inclunav.kamaboko.KamabokoPlus`

## Compatibility changes

- Updated `api-version` from `1.21` to `1.21.1`.
- Updated the plugin version to `0.1.30`.
- Rewrote all command descriptions in English.
- Preserved all original FreeLife class files and data formats.
- Removed JAR signature files during rebuilding, if present.
- Added a build-time check that rejects direct `io.papermc.paper` references.
- Verified that the main class and descriptor are present in the generated JAR.

## Main features retained

The preserved implementation includes the command and listener systems from the supplied JAR, including:

- main and administration GUIs;
- menu compass;
- home, spawn, back, and teleport requests;
- night-skip voting;
- ender chest access;
- warnings and temporary bans;
- inventory administration;
- block, chat, and administration histories;
- region backup and restore;
- resource-region save and restore;
- resource command signs;
- protection-related event handling.

## Commands

| Command | Purpose |
|---|---|
| `/freelife`, `/menu` | Open the main menu |
| `/menucompass` | Receive the menu compass |
| `/n` | Vote to skip the night |
| `/sethome`, `/home` | Set or visit your home |
| `/spawn` | Visit spawn; administrators can use `/spawn set` |
| `/back` | Return to the previous location |
| `/tpa`, `/tpaccept`, `/tpdeny` | Teleport requests |
| `/ec`, `/enderchest` | Open the ender chest |
| `/admin`, `/adimin` | Open the administration menu |
| `/adminrod`, `/adminbarrier` | Receive the administration tool |
| `/setplayerhome` | Set another player's home |
| `/ktempban` | Temporarily ban a player |
| `/kwarn`, `/kwarnings`, `/kclearwarn` | Warning management |
| `/kadmininv` | Edit a player's inventory |
| `/kbackup` | Back up or restore a region |
| `/khistory` | Show administration histories |
| `/resource` | Manage resource regions and command signs |

Administration features require `freelife.admin`, which defaults to server operators.

## Optional integrations

The descriptor retains soft dependencies for:

- ServerAgree
- BdayoEdit
- TitleShop
- SlotPlus

FreeLife can still load when one or more of these plugins are not installed, subject to the behavior of the preserved implementation.

## Building

Before running either build recipe, obtain the original authorized compatibility package and restore this exact input:

- `original/FreeLife-0.1.29-original.jar`

The original archive matches the recorded SHA-256 and all 13 runtime classes match the released JAR byte-for-byte. The restored descriptor is also byte-identical to the released JAR. See `SOURCE-PROVENANCE.md` for the recovered archive identity. The required original JAR hash is recorded in `VALIDATION.md`. Do not substitute the released JAR for the original source input.

For the existing release, verify its SHA-256 against `VALIDATION.md` (for example, `sha256sum FreeLife-0.1.30-Spigot-1.21.1.jar`).


### Gradle

```bash
gradle build
```

Output:

```text
build/libs/FreeLife-0.1.30-Spigot-1.21.1.jar
```

### JDK-only build

No Gradle installation is required for the included shell script:

```bash
sh build.sh
```

The script compiles `CompatibilityBuilder.java` with Java 21 and generates the same JAR.

## Installation

1. Stop the server completely.
2. Remove older `FreeLife` or `Kamaboko` JARs from the `plugins` directory.
3. Copy `FreeLife-0.1.30-Spigot-1.21.1.jar` into `plugins`.
4. Start the Spigot 1.21.1 server with Java 21.
5. Confirm that the console shows `FreeLife v0.1.30` loading and enabling.
6. Back up the existing `plugins/FreeLife` data directory before first use.

## Validation performed

- ZIP/JAR structural validation;
- main-class presence check;
- descriptor validation for Spigot API `1.21.1`;
- Java class-file version inspection;
- direct Paper API marker scan;
- deterministic compatibility-builder test;
- original-versus-output class SHA-256 comparison.

A real server startup test is still required before deploying to a production world.
