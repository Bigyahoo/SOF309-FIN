param(
    [int]$Port = 8080
)

$ErrorActionPreference = "Stop"

function Resolve-Maven {
    $cmd = Get-Command mvn -ErrorAction SilentlyContinue
    if ($cmd) { return $cmd.Source }

    $fallback = "C:\Program Files\Apache NetBeans\java\maven\bin\mvn.cmd"
    if (Test-Path $fallback) { return $fallback }

    throw "Maven (mvn) not found on PATH or at '$fallback'."
}

$mvn = Resolve-Maven
$cpFile = Join-Path $PSScriptRoot "target\runtime-cp.txt"

Write-Host "Compiling project and resolving runtime classpath..." -ForegroundColor Cyan
& $mvn -q compile dependency:build-classpath -DincludeScope=runtime "-Dmdep.outputFile=$cpFile"
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}

$depsCp = (Get-Content $cpFile -Raw).Trim()
$fullCp = "target\classes;$depsCp"

Write-Host "Starting Clinic Schedule Mini (Embedded Tomcat) on http://localhost:$Port/login ..." -ForegroundColor Cyan
& java -cp $fullCp "-Dport=$Port" com.demo.AppServer
exit $LASTEXITCODE
