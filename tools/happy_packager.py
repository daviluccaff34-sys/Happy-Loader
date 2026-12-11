#!/usr/bin/env python3
"""Build a .happy ZIP package from a mod directory and manifest.json."""

import argparse
import json
import re
import sys
import zipfile
from pathlib import Path, PurePosixPath

MAX_MANIFEST_BYTES = 1024 * 1024
ID_PATTERN = re.compile(r"^[a-z0-9._-]+$")


def safe_package_path(value: str) -> str:
    path = PurePosixPath(value)
    if not value or path.is_absolute() or "\\" in value or ":" in value:
        raise ValueError(f"Unsafe package path: {value!r}")
    if any(part in ("", ".", "..") for part in value.split("/")):
        raise ValueError(f"Unsafe package path: {value!r}")
    return value


def validate_manifest(manifest: dict, root: Path) -> str:
    required = (
        "format_version", "id", "name", "version", "author",
        "game_versions", "platform", "architectures", "library",
    )
    for field in required:
        if field not in manifest:
            raise ValueError(f"Missing manifest field: {field}")

    if type(manifest["format_version"]) is not int or manifest["format_version"] != 1:
        raise ValueError("format_version must be integer 1")
    if not isinstance(manifest["id"], str) or not ID_PATTERN.fullmatch(manifest["id"]):
        raise ValueError("Invalid mod id")
    for field in ("name", "version", "author", "platform", "library"):
        if not isinstance(manifest[field], str) or not manifest[field]:
            raise ValueError(f"{field} must be a non-empty string")
    for field in ("game_versions", "architectures"):
        value = manifest[field]
        if not isinstance(value, list) or not value or not all(isinstance(x, str) and x for x in value):
            raise ValueError(f"{field} must be a non-empty string array")
    if manifest["platform"] != "android":
        raise ValueError("Happy format v1 supports Android only")
    if "arm64-v8a" not in manifest["architectures"]:
        raise ValueError("architectures must include arm64-v8a")

    library = safe_package_path(manifest["library"])
    if not library.endswith(".so"):
        raise ValueError("library must point to a .so file")
    library_file = root.joinpath(*library.split("/"))
    if not library_file.is_file():
        raise ValueError(f"Compiled library not found: {library}")

    dependencies = manifest.get("dependencies", [])
    if not isinstance(dependencies, list) or not all(
        isinstance(x, str) and ID_PATTERN.fullmatch(x) for x in dependencies
    ):
        raise ValueError("dependencies must be an array of valid mod IDs")

    assets = manifest.get("assets")
    if assets is not None:
        if not isinstance(assets, str):
            raise ValueError("assets must be a relative path string")
        safe_package_path(assets)
        assets_dir = root.joinpath(*assets.split("/"))
        if not assets_dir.is_dir():
            raise ValueError(f"Assets directory not found: {assets}")

    if "description" in manifest and not isinstance(manifest["description"], str):
        raise ValueError("description must be a string")
    return library


def build_package(source: Path, output: Path) -> None:
    source = source.resolve()
    output = output.resolve()
    manifest_path = source / "manifest.json"
    if not source.is_dir():
        raise ValueError("Source directory does not exist")
    if not manifest_path.is_file():
        raise ValueError("manifest.json not found in source directory")

    raw_manifest = manifest_path.read_bytes()
    if len(raw_manifest) > MAX_MANIFEST_BYTES:
        raise ValueError("manifest.json exceeds 1 MiB")
    manifest = json.loads(raw_manifest.decode("utf-8"))
    if not isinstance(manifest, dict):
        raise ValueError("manifest.json must contain a JSON object")

    library = validate_manifest(manifest, source)
    output.parent.mkdir(parents=True, exist_ok=True)

    included = []
    for path in sorted(source.rglob("*")):
        if path.is_symlink():
            raise ValueError(f"Symbolic links are not allowed: {path.relative_to(source)}")
        if not path.is_file():
            continue
        relative = path.relative_to(source).as_posix()
        safe_package_path(relative)
        if path.resolve() == output:
            continue
        included.append((path, relative))

    if "manifest.json" not in {name for _, name in included}:
        raise ValueError("manifest.json must be included")

    with zipfile.ZipFile(output, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=9) as archive:
        for path, relative in included:
            archive.write(path, relative)

    with zipfile.ZipFile(output, "r") as archive:
        bad = archive.testzip()
        if bad is not None:
            output.unlink(missing_ok=True)
            raise ValueError(f"Generated ZIP failed integrity check at: {bad}")
        names = archive.namelist()
        if "manifest.json" not in names or library not in names:
            output.unlink(missing_ok=True)
            raise ValueError("Generated package is missing manifest or compiled library")

    print(f"Created: {output}")
    print(f"Mod: {manifest['name']} ({manifest['id']})")
    print(f"Files: {len(included)}")


def main() -> int:
    parser = argparse.ArgumentParser(description="Create a .happy mod package")
    parser.add_argument("source", type=Path, help="Directory containing manifest.json and compiled files")
    parser.add_argument("-o", "--output", type=Path, help="Output .happy file")
    args = parser.parse_args()
    output = args.output or Path(args.source.name + ".happy")
    if output.suffix.lower() != ".happy":
        parser.error("Output filename must end with .happy")
    try:
        build_package(args.source, output)
    except (OSError, ValueError, UnicodeError, json.JSONDecodeError, zipfile.BadZipFile) as exc:
        print(f"Error: {exc}", file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
