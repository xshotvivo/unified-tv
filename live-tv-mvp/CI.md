CI build gate: run `testDebugUnitTest` before `assembleDebug`. The resulting debug APK is a development artifact only and is not an R700 acceptance result. Current code opts into Media3's unstable buffering UI API.

Build trigger: this commit requests a fresh GitHub Actions run for the current Live TV branch. Release remains blocked until unit tests and APK assembly pass.
