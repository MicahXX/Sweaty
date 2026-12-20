@echo off
rem publish               test run, builds everything and uploads nothing
rem publish upload        uploads to CurseForge
rem publish upload 26.3   only one version
rem
rem The token goes into .gradle\gradle.properties in your user folder:
rem curseforge_token=...
setlocal EnableExtensions EnableDelayedExpansion
cd /d "%~dp0"

if not "%~1"=="" if /i not "%~1"=="upload" goto usage
set "tasks=publishMods"
if not "%~2"=="" (
    if not exist "versions\%~2-fabric" (echo There is no version %~2 & exit /b 1)
    set "tasks=:%~2-neoforge:publishMods :%~2-fabric:publishMods"
)

rem everything has to build before the first upload
call .\gradlew.bat --console=plain -q %tasks% || exit /b 1

if "%~1"=="" (
    echo.
    echo Everything built, nothing was uploaded. Run "publish upload" to upload it.
    exit /b 0
)

findstr /r /b /c:"curseforge_token=." "%USERPROFILE%\.gradle\gradle.properties" >nul 2>&1 || (echo curseforge_token is missing in %USERPROFILE%\.gradle\gradle.properties & exit /b 1)
findstr /r /c:"mod.curseforge_id = \"[0-9][0-9]*\"" stonecutter.properties.toml >nul || (echo mod.curseforge_id is missing in stonecutter.properties.toml & exit /b 1)
set "what=Sweaty"
if not "%~2"=="" set "what=Sweaty %~2"

echo.
type CHANGELOG.md
echo.
set "answer="
set /p "answer=Upload %what% with this changelog? Type yes: "
if /i not "!answer!"=="yes" (echo Nothing was uploaded. & exit /b 1)

call .\gradlew.bat --console=plain -q %tasks% -Pupload || (echo The upload stopped. All files listed as Uploaded are already online, add the missing ones by hand. & exit /b 1)
echo.
echo Done, everything is uploaded.
exit /b 0

:usage
echo Use: publish, publish upload or publish upload 26.3
exit /b 1
