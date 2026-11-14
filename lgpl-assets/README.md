# Cursed LGPL Assets

Borrowed artwork and translations at their original resource paths, alongside
generated language files, meshes, tinted textures, effect icons and connected-texture
resources. Each loader build packages `<loader>/src/main/resources` into the main
`leafia` JAR at the same paths; both loaders' trees hold the same files.

## Replacing assets with a resource pack

Any of these files can be replaced without rebuilding the addon:

1. Create a resource pack folder or zip containing `pack.mcmeta`:

   ```json
   {"pack": {"description": "Cursed asset overrides", "min_format": 88, "max_format": 97}}
   ```

   Format 88 is Minecraft 26.2 and 97 is 26.3.
2. Put each replacement at the same path the file has under `<loader>/src/main/resources`, for
   example `assets/leafia/textures/...` in the pack.
3. Place the pack in `resourcepacks/`, enable it, and keep it above the addon's built-in
   connected-texture packs (`ctm_*`) when replacing their files. F3+T reloads resources.

A pack's `assets/leafia/lang/<locale>.json` needs only the keys it changes.

## Rebuilding models

The addon loads the compiled `.hbm_mesh` beside each `.obj`. To change a model, edit the OBJ,
compile it, and put the resulting `.hbm_mesh` at the same path in the pack:

    python compile_mesh.py path/to/model.obj
    python compile_mesh.py path/to/directory

`compile_mesh.py` needs Python 3.9 or newer and nothing else; it reproduces the supplied meshes
byte for byte. It reads `v`, `vt`, `vn` and `f` lines, with groups started by `g` or `o`. Faces
have three or four corners, so export quads or triangles rather than n-gons; texture V is flipped
on load, and a corner without a normal takes its face's.

## Licensing

This component is licensed under [LGPL-3.0-only](LICENSE.LESSER), subject to the
file-specific terms recorded in the root [REUSE.toml](../REUSE.toml) and
[THIRD_PARTY_NOTICES](../THIRD_PARTY_NOTICES). The main addon's Shield Noncompete
restriction does not apply to LGPL-covered material.

If you distribute a modified version of this component, port its assets to another
version, or reuse them in a derivative work, the applicable LGPL/GPL terms require you to:

- preserve copyright, license notices and attribution;
- state prominently that you modified the work, with a relevant date;
- license modified versions and derivative works of the LGPL-covered assets under
  LGPL-3.0-only, or GPL-3.0-only where the license permits;
- make complete corresponding source available for each distributed build, as
  required by the license, including preferred editable asset sources and applicable build scripts.

Distribution with another mod must preserve the modification, replacement and
debugging rights required by LGPLv3 section 4.

Modified releases must be clearly identified as modified and must not be presented
as official or endorsed releases. No trademark rights to the addon's name are
granted here; accurate upstream attribution does not imply endorsement.

Violations can terminate your rights under GPLv3 section 8, subject to its
reinstatement provisions.
