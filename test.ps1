param(
    [ValidateSet("", "junit", "testng", "testng-all", "selenium", "all")]
    [string]$Suite = "",
    [string]$BaseUrl = "",
    [string]$Headless = "true"
)

function Resolve-Maven {
    $cmd = Get-Command mvn -ErrorAction SilentlyContinue
    if ($cmd) { return $cmd.Source }

    $fallback = "C:\Program Files\Apache NetBeans\java\maven\bin\mvn.cmd"
    if (Test-Path $fallback) { return $fallback }

    throw "Maven (mvn) not found on PATH or at '$fallback'."
}

if ([string]::IsNullOrWhiteSpace($Suite)) {
    Write-Host "=== Clinic Schedule Mini Test Runner ===" -ForegroundColor Cyan
    Write-Host "1. JUnit 5 (Service Unit Tests)"
    Write-Host "2. TestNG Smoke (testng.xml - groups=smoke)"
    Write-Host "3. TestNG All (smoke + regression)"
    Write-Host "4. Selenium POM (UI E2E Tests)"
    Write-Host "5. All (JUnit 5 + TestNG All + Selenium)"
    $choice = Read-Host "Select an option (1-5)"
    switch ($choice) {
        "1" { $Suite = "junit" }
        "2" { $Suite = "testng" }
        "3" { $Suite = "testng-all" }
        "4" { $Suite = "selenium" }
        "5" { $Suite = "all" }
        default {
            Write-Host "Invalid selection: $choice" -ForegroundColor Red
            exit 1
        }
    }
}

$mvn = Resolve-Maven

function Invoke-Suite {
    param([string]$Label, [string[]]$MvnArgs)
    Write-Host "`n>>> Running $Label ..." -ForegroundColor Yellow
    & $mvn @MvnArgs
    $code = $LASTEXITCODE
    if ($code -eq 0) {
        Write-Host "<<< $Label finished: PASS" -ForegroundColor Green
    } else {
        Write-Host "<<< $Label finished: EXIT CODE $code (check reports for seeded bug failures)" -ForegroundColor Red
    }
    return $code
}

$seleniumArgs = @("test", "-Pselenium", "-Dheadless=$Headless")
if (-not [string]::IsNullOrWhiteSpace($BaseUrl)) {
    $seleniumArgs += "-DbaseUrl=$BaseUrl"
}

$exitCodes = @()

switch ($Suite) {
    "junit" {
        $exitCodes += Invoke-Suite "JUnit 5" @("test", "-Pjunit")
    }
    "testng" {
        $exitCodes += Invoke-Suite "TestNG Smoke" @("test", "-Ptestng", "-Dgroups=smoke")
    }
    "testng-all" {
        $exitCodes += Invoke-Suite "TestNG All (smoke + regression)" @("test", "-Dgroups=smoke,regression")
    }
    "selenium" {
        $exitCodes += Invoke-Suite "Selenium POM" $seleniumArgs
    }
    "all" {
        $exitCodes += Invoke-Suite "JUnit 5" @("test", "-Pjunit")
        $exitCodes += Invoke-Suite "TestNG All (smoke + regression)" @("test", "-Dgroups=smoke,regression")
        $exitCodes += Invoke-Suite "Selenium POM" $seleniumArgs
    }
}

if ($exitCodes -contains 1) {
    exit 1
}
$nonZero = $exitCodes | Where-Object { $_ -ne 0 } | Select-Object -First 1
if ($null -ne $nonZero) {
    exit $nonZero
}
exit 0
