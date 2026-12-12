# Happy Loader CI — Stage 15

The GitHub Actions workflow is `.github/workflows/ci.yml`.

## Jobs

### Core build and tests (Linux)
- Configures the root CMake project with `HAPPY_BUILD_TESTS=ON`.
- Builds the native Core and test executables.
- Runs CTest and reports failing tests.

### Android ARM64 debug APK
- Uses Java 17 and Gradle 8.9.
- Installs Android API 35, Build Tools 35.0.0, CMake 3.22.1 and NDK 27.2.12479018.
- Builds `android/app:assembleDebug` for `arm64-v8a`.
- Uploads the generated debug APK as the workflow artifact.

## Running it

The workflow runs on pushes to `main`, pull requests targeting `main`, and
manual dispatch from the GitHub Actions tab.

After a successful run, open the workflow run and download the
`happy-loader-android-arm64-debug` artifact. This is a debug build of the
standalone Happy host foundation; it is not yet a Geometry Dash-integrated APK.

## Important

A workflow being committed does not mean its jobs have passed. The first run
must complete before the project can claim a successful native build, passing
tests, or a generated APK. The workflow currently tests the Linux Core and
builds the Android host separately.
