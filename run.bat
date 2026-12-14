@echo off
setlocal
pushd "%~dp0" || exit /b 1
set "JAVAC=javac"
set "JAVA=java"
if defined JAVA_HOME (
    set "JAVAC=%JAVA_HOME%\bin\javac.exe"
    set "JAVA=%JAVA_HOME%\bin\java.exe"
)

if not "%~1"=="" if /i not "%~1"=="--test" if /i not "%~1"=="--ansi" (
    echo Usage: run.bat [--test ^| --ansi]
    popd
    exit /b 2
)

chcp 65001 >nul
if not exist "build\classes\" mkdir "build\classes"
powershell.exe -NoLogo -NoProfile -Command "$ErrorActionPreference='Stop'; $files=Get-ChildItem src -Recurse -Filter '*.java'; if ('%~1' -eq '--test') { $files += Get-ChildItem test -Recurse -Filter '*.java' }; [IO.File]::WriteAllLines('build/sources.txt', [string[]]($files | ForEach-Object { [char]34 + $_.FullName.Replace([char]92,[char]47) + [char]34 }), [Text.UTF8Encoding]::new($false))"
if errorlevel 1 goto :compileFailed

"%JAVAC%" --release 21 -encoding UTF-8 -Xlint:all -Werror -d "build\classes" "@build\sources.txt"
if errorlevel 1 goto :compileFailed

if /i "%~1"=="--test" (
    "%JAVA%" -cp "build\classes" cinex.CineXChecks
) else if /i "%~1"=="--ansi" (
    "%JAVA%" -Dcinex.ansi=true -cp "build\classes" cinex.Main
) else (
    "%JAVA%" -cp "build\classes" cinex.Main
)
set "RESULT=%errorlevel%"
popd
exit /b %RESULT%

:compileFailed
echo Build failed. Check that JAVA_HOME or PATH points to JDK 21.
popd
exit /b 1

