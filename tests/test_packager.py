import importlib.util
import json
import tempfile
import unittest
from pathlib import Path
import zipfile

MODULE_PATH = Path(__file__).resolve().parents[1] / "tools" / "happy_packager.py"
SPEC = importlib.util.spec_from_file_location("happy_packager", MODULE_PATH)
packager = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(packager)


class HappyPackagerTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.root = Path(self.temp.name) / "Example"
        self.root.mkdir()
        (self.root / "binaries/android/arm64-v8a").mkdir(parents=True)
        (self.root / "assets").mkdir()
        (self.root / "binaries/android/arm64-v8a/libexample.so").write_bytes(b"compiled-placeholder")
        (self.root / "assets/icon.png").write_bytes(b"image-placeholder")
        self.manifest = {
            "format_version": 1,
            "id": "example.test",
            "name": "Example",
            "version": "1.0.0",
            "author": "Tests",
            "game_versions": ["2.209", "2.2091"],
            "platform": "android",
            "architectures": ["arm64-v8a"],
            "library": "binaries/android/arm64-v8a/libexample.so",
            "assets": "assets",
            "dependencies": [],
        }
        (self.root / "manifest.json").write_text(json.dumps(self.manifest), encoding="utf-8")

    def tearDown(self):
        self.temp.cleanup()

    def test_builds_valid_happy_zip(self):
        output = Path(self.temp.name) / "Example.happy"
        packager.build_package(self.root, output)
        with zipfile.ZipFile(output) as archive:
            self.assertIsNone(archive.testzip())
            self.assertIn("manifest.json", archive.namelist())
            self.assertIn(self.manifest["library"], archive.namelist())

    def test_rejects_missing_compiled_library(self):
        (self.root / self.manifest["library"]).unlink()
        with self.assertRaisesRegex(ValueError, "Compiled library not found"):
            packager.build_package(self.root, Path(self.temp.name) / "bad.happy")

    def test_rejects_path_traversal(self):
        with self.assertRaisesRegex(ValueError, "Unsafe package path"):
            packager.safe_package_path("../outside.so")

    def test_rejects_wrong_architecture(self):
        self.manifest["architectures"] = ["armeabi-v7a"]
        (self.root / "manifest.json").write_text(json.dumps(self.manifest), encoding="utf-8")
        with self.assertRaisesRegex(ValueError, "arm64-v8a"):
            packager.build_package(self.root, Path(self.temp.name) / "bad.happy")


if __name__ == "__main__":
    unittest.main()
