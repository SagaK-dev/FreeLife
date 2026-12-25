# Source provenance

The uploaded input contained compiled Java class files but no original `.java` files. The connected GitHub repositories also did not contain the FreeLife source project; only historical compiled JAR uploads were found.

For that reason, the compatibility port does not claim to reproduce the lost original formatting, comments, local variable names, or build scripts. Original runtime bytecode is retained to prevent feature loss. The Java source included in this package implements the compatibility conversion and validation process.

## Recovery audit

The version-matched compatibility source archive `FreeLife-0.1.30-Spigot-1.21.1-source.zip` has SHA-256 `869be9e7dfe3b8e914dd366799940142184f5154c6b7333d2f62c5dbc6f6a69f`. Its original JAR matches the input SHA-256 in VALIDATION.md. All original entries except plugin.yml are byte-identical to the published release entries; all 13 classes match. The recovered replacement descriptor is byte-identical to the published release descriptor. The compatibility builder and descriptor were restored exactly; original JAR redistribution is not assumed. The original authoring source remains unavailable.

A private verification using a checksum-verified Temurin JDK 21.0.13.1+2 ran the archived `sh build.sh` with the matching private original input. The resulting JAR SHA-256 is `4ab555f035a6b263f61c0a38893969d93934290c923e3a44ff8be93d67b6a6c4`, exactly equal to the published release, including all 19 archive entries.
