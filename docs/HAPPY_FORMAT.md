# Happy Mod Format (.happy)

Status: specification draft, format version 1.

## 1. Container

A `.happy` file is a ZIP archive renamed with the `.happy` extension. It must contain exactly one manifest at the archive root named `manifest.json`.

The package contains compiled native code and may contain assets or other data files. It is not a source-code bundle.

## 2. Required layout

```text
ExampleMod.happy
├── manifest.json
├── binaries/
│   └── android/
│       └── arm64-v8a/
│           └── libexamplemod.so
└── assets/                 # optional
```

Version 1 targets Android ARM64 first. Other ABIs can be added by later format revisions.

## 3. Manifest

The manifest is UTF-8 JSON. Required fields:

| Field | Type | Meaning |
|---|---|---|
| format_version | integer | Must be 1 |
| id | string | Stable unique ID; lowercase letters, digits, dots, underscores and hyphens |
| name | string | Human-readable mod name |
| version | string | Mod version |
| author | string | Mod author |
| game_versions | string array | Exact supported Geometry Dash versions |
| platform | string | Must be `android` in format version 1 |
| architectures | string array | Must include `arm64-v8a` for the first Android target |
| library | string | Relative path to the compiled native library inside the package |

Optional fields: `description` (string), `dependencies` (array of mod IDs), and `assets` (relative directory path).

See [examples/minimal/manifest.json](../examples/minimal/manifest.json).

## 4. Package validation rules

A package reader must reject a package when:
- the ZIP cannot be read or has no root `manifest.json`;
- the manifest is invalid UTF-8 or invalid JSON;
- a required field is missing or has the wrong type;
- `format_version` is not supported;
- the mod ID is invalid;
- the platform or required ABI is unsupported;
- the library path is absolute, contains traversal segments such as `..`, or does not exist in the archive;
- the declared game version does not match the installed game version.

The reader must treat all package paths as untrusted. It must reject path traversal and must not extract files outside the mod's own managed directory. The current Core reader inspects the ZIP and validates the declared paths without extracting the package contents.

## 5. Reader implementation\n\nThe Core reader uses miniz for ZIP access and nlohmann/json for JSON parsing. It currently reads the root manifest (maximum 1 MiB), inventories file paths, checks for unsafe paths, and validates the manifest against the installed game version. It does not extract or load the native library.\n\n## 6. Compiled library

The `library` field points to a compiled Android shared library (`.so`) for the declared architecture. The package format only describes and transports this binary; it does not itself define how the library is linked to or loaded into Geometry Dash.

No mod should be considered compatible merely because its package parses. Runtime/API compatibility will be specified by the Happy SDK in a later stage.

## 7. Example

```json
{
  "format_version": 1,
  "id": "example.hello",
  "name": "Example Hello Mod",
  "version": "1.0.0",
  "author": "Happy-Loader Example",
  "description": "A minimal example package manifest.",
  "game_versions": ["2.209", "2.2091"],
  "platform": "android",
  "architectures": ["arm64-v8a"],
  "library": "binaries/android/arm64-v8a/libexamplemod.so",
  "dependencies": [],
  "assets": "assets"
}
```

The example manifest is illustrative; the referenced binary must be compiled separately before packaging.
