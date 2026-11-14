# Leafia's Cursed Addon for NTM NEXT

LCA for Minecraft 26.3, with Fabric and NeoForge builds.
Requires the NTM NEXT release selected by `hbm_version` in `gradle.properties`.
The Minecraft 26.2 source is on the [`master`](https://github.com/mlbv/ntm-next-cursed-addon/tree/master) branch.

## Build

Requires JDK 25.

```sh
./gradlew build
```

## Licensing

The main addon is licensed under [PolyForm Shield 1.0.0](LICENSE).
It is not an open-source license and does not grant the freedoms normally associated
with open-source or free-software licenses. Specifically, the license's Noncompete
clause prohibits using Shield-licensed material from this addon to develop competing
products. This includes ports to other Minecraft versions, compatibility with other
NTM versions that compete with this addon, and use in developing competing mods or
addons. The license's exceptions and separately licensed components' own terms still apply.

The [LGPL asset component](lgpl-assets/README.md) has its own terms. Third-party
exceptions and credits are recorded in [REUSE.toml](REUSE.toml) and
[THIRD_PARTY_NOTICES](THIRD_PARTY_NOTICES). No new permission is asserted for
material marked `LicenseRef-No-Grant`.