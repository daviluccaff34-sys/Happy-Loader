# Happy Packager

The Packager creates a .happy ZIP archive from a folder containing a manifest and compiled mod files.

## Requirements

- Python 3.9 or newer
- No third-party Python packages required

## Input folder

~~~text
MyMod/
├── manifest.json
├── binaries/
│   └── android/
│       └── arm64-v8a/
│           └── libmymod.so
└── assets/
    └── icon.png
~~~

The manifest must follow [Happy Mod Format v1](HAPPY_FORMAT.md).

## Build

~~~sh
python3 tools/happy_packager.py MyMod -o MyMod.happy
~~~

The tool validates required metadata, Android ARM64 declaration, the compiled library path, dependencies, and optional assets. It rejects symbolic links and unsafe package paths, writes the ZIP archive, and checks the resulting archive integrity.

The Packager does not compile native code. Provide a compiled .so built separately for the target ABI. The resulting package is not installed or executed by this tool.
