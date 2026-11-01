$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
if (Test-Path './gradlew.bat') {
  & ./gradlew.bat --no-daemon assembleDebug
} elseif (Get-Command gradle -ErrorAction SilentlyContinue) {
  & gradle --no-daemon assembleDebug
} else {
  throw 'Gradle not found. Install Gradle or add a Gradle wrapper (gradle wrapper --gradle-version 8.9).'
}
if ($LASTEXITCODE -ne 0) { throw 'APK build failed.' }
Write-Host "APK: $PSScriptRoot/app/build/outputs/apk/debug/app-debug.apk"
