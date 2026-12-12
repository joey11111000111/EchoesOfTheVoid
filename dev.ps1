param(
    [ValidateSet('build', 'test', 'desktop', 'vivecraft', 'play')]
    [string] $Action = 'build'
)

$ErrorActionPreference = 'Stop'
$previousJava = $env:JAVA_HOME
Push-Location $PSScriptRoot
try {
    # The Microsoft Store launcher bundles a JDK even when java is not on PATH.
    if (-not $env:JAVA_HOME -and -not (Get-Command javac -ErrorAction SilentlyContinue)) {
        $runtime = Join-Path $env:LOCALAPPDATA 'Packages\Microsoft.4297127D64EC6_8wekyb3d8bbwe\LocalCache\Local\runtime'
        $env:JAVA_HOME = Join-Path $runtime 'java-runtime-epsilon\windows-x64\java-runtime-epsilon'
        if (-not (Test-Path -LiteralPath "$env:JAVA_HOME\bin\javac.exe")) {
            throw 'Set JAVA_HOME to a Java 25 JDK.'
        }
    }

    [string[]] $tasks = switch ($Action) {
        'build' { 'build' }
        'play' { 'runClient' }
        default {
            '-PclientTests'
            if ($Action -eq 'desktop') { "-PprofileMods=$env:APPDATA\.minecraft\mods" }
            if ($Action -eq 'vivecraft') { "-PprofileMods=$env:APPDATA\.minecraft-vr-26.1.2\mods" }
            'runClientGameTest'
        }
    }
    & .\gradlew.bat @tasks
    if ($LASTEXITCODE -ne 0) { throw "Gradle failed with exit code $LASTEXITCODE" }
} finally {
    $env:JAVA_HOME = $previousJava
    Pop-Location
}
