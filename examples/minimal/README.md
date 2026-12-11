# Minimal package example

Copy this directory to create a mod project, add a compiled ARM64 Android shared library at the path declared by manifest.json, then run:

~~~sh
python3 tools/happy_packager.py examples/minimal -o ExampleMod.happy
~~~

The example manifest is in this directory. The binary is intentionally not checked in; a real compiled library is required to create a valid package.
