param(
    [Parameter(Mandatory)]
    [string] $MsiPath,

    [string] $BaseVersion
)

$ErrorActionPreference = 'Stop'

$repositoryRoot = (Resolve-Path (Join-Path $PSScriptRoot '../..')).Path
$testRoot = Join-Path $repositoryRoot 'build/windows-installer-test'
$probeDirectory = Join-Path $testRoot 'probe'
$fixturePath = Join-Path $testRoot 'Synthetic-Empr.mdb'
$probeSource = Join-Path $PSScriptRoot 'PreferenceProbe.java'
$msiPath = (Resolve-Path -LiteralPath $MsiPath).Path
$probeJava = Join-Path $env:JAVA_HOME 'bin/javac.exe'
$probeLauncher = Join-Path $env:JAVA_HOME 'bin/java.exe'
if ([string]::IsNullOrWhiteSpace($BaseVersion)) {
    if ((Split-Path -Leaf $msiPath) -match '-(\d+\.\d+\.\d+)\.msi$') {
        $BaseVersion = $Matches[1]
    } else {
        throw 'Pass -BaseVersion or provide an MSI named with a three-part version.'
    }
}

if (Test-Path -LiteralPath $testRoot) {
    Remove-Item -LiteralPath $testRoot -Recurse -Force
}
New-Item -ItemType Directory -Path $probeDirectory -Force | Out-Null
$baseMsiCopy = Join-Path $testRoot (Split-Path -Leaf $msiPath)
[System.IO.File]::Copy($msiPath, $baseMsiCopy, $true)
[System.IO.File]::WriteAllText(
    $fixturePath,
    'Synthetic MDB fixture; installer lifecycle must preserve these bytes.',
    [System.Text.Encoding]::UTF8
)
$fixtureHash = (Get-FileHash -LiteralPath $fixturePath -Algorithm SHA256).Hash
& $probeJava -d $probeDirectory $probeSource
if ($LASTEXITCODE -ne 0) {
    throw 'Could not compile the Windows user-preference probe.'
}

function Invoke-Msi {
    param([string[]] $Arguments)
    $process = Start-Process -FilePath 'msiexec.exe' -ArgumentList $Arguments -Wait -PassThru
    if ($process.ExitCode -notin @(0, 1641, 3010)) {
        throw "Windows Installer failed with exit code $($process.ExitCode)."
    }
}

function Get-InstalledApplication {
    $entry = Get-ChildItem 'HKCU:\Software\Microsoft\Windows\CurrentVersion\Uninstall' `
        -ErrorAction SilentlyContinue |
        ForEach-Object { Get-ItemProperty -LiteralPath $_.PSPath } |
        Where-Object { $_.DisplayName -eq 'ControleDeEmprestimos' } |
        Select-Object -First 1
    if (-not $entry) {
        foreach ($registryPath in @(
                'HKCU:\Software\Microsoft\Windows\CurrentVersion\Uninstall',
                'HKLM:\Software\Microsoft\Windows\CurrentVersion\Uninstall',
                'HKLM:\Software\WOW6432Node\Microsoft\Windows\CurrentVersion\Uninstall')) {
            Get-ChildItem $registryPath -ErrorAction SilentlyContinue |
                ForEach-Object { Get-ItemProperty -LiteralPath $_.PSPath } |
                Where-Object { $_.DisplayName -like '*ControleDeEmprestimos*' } |
                ForEach-Object {
                    Write-Host "[DEBUG-MSI-REG] $registryPath DisplayName=$($_.DisplayName) InstallLocation=$($_.InstallLocation) DisplayIcon=$($_.DisplayIcon)"
                }
        }
        foreach ($candidate in @(
                (Join-Path $env:LOCALAPPDATA 'ControleDeEmprestimos'),
                (Join-Path $env:LOCALAPPDATA 'Programs\ControleDeEmprestimos'),
                (Join-Path $env:ProgramFiles 'ControleDeEmprestimos'))) {
            Write-Host "[DEBUG-MSI-PATH] Exists=$(Test-Path -LiteralPath $candidate) Path=$candidate"
        }
        throw 'The per-user application registration was not found.'
    }

    $installLocation = $entry.InstallLocation
    if ([string]::IsNullOrWhiteSpace($installLocation) -and $entry.DisplayIcon) {
        $iconPath = $entry.DisplayIcon.Trim('"') -replace ',\d+$', ''
        $installLocation = Split-Path -Parent $iconPath
    }
    if ([string]::IsNullOrWhiteSpace($installLocation)) {
        throw 'The installer did not register its application location.'
    }

    $launcher = Join-Path $installLocation 'ControleDeEmprestimos.exe'
    $runtimeJava = Join-Path $installLocation 'app\runtime\bin\java.exe'
    if (-not (Test-Path -LiteralPath $launcher -PathType Leaf)) {
        throw 'The installed application launcher was not found.'
    }
    if (-not (Test-Path -LiteralPath $runtimeJava -PathType Leaf)) {
        throw 'The installed application does not contain its bundled Java runtime.'
    }
    return [pscustomobject]@{
        Entry = $entry
        Location = $installLocation
        RuntimeJava = $runtimeJava
    }
}

function Uninstall-InstalledApplication {
    $application = Get-InstalledApplication
    Invoke-Msi -Arguments @('/x', "`"$($application.Entry.PSChildName)`"", '/qn', '/norestart')
}

function Assert-DatabaseUnchanged {
    $currentHash = (Get-FileHash -LiteralPath $fixturePath -Algorithm SHA256).Hash
    if ($currentHash -ne $fixtureHash) {
        throw 'The installer lifecycle changed the synthetic MDB fixture.'
    }
}

$installed = $false
try {
    Invoke-Msi -Arguments @('/i', "`"$baseMsiCopy`"", '/qn', '/norestart')
    $installed = $true
    $firstInstall = Get-InstalledApplication
    $runtimeOutput = & $firstInstall.RuntimeJava -version 2>&1 | Out-String
    if ($LASTEXITCODE -ne 0 -or $runtimeOutput -notmatch '25\.') {
        throw 'The installed bundled runtime could not report its Java 25 version.'
    }
    & $firstInstall.RuntimeJava -cp $probeDirectory PreferenceProbe write $fixturePath
    if ($LASTEXITCODE -ne 0) {
        throw 'Could not save the synthetic MDB preference using the bundled runtime.'
    }
    Assert-DatabaseUnchanged

    $upgradeVersion = if ($BaseVersion -match '^(\d+)\.(\d+)\.(\d+)$') {
        "$($Matches[1]).$($Matches[2]).$([int]$Matches[3] + 1)"
    } else {
        throw "Expected a three-part MSI version, got '$BaseVersion'."
    }
    & (Join-Path $repositoryRoot 'gradlew.bat') --no-daemon packageWindows "-PwindowsAppVersion=$upgradeVersion"
    if ($LASTEXITCODE -ne 0) {
        throw 'Could not build the synthetic upgrade MSI.'
    }
    $upgradeMsi = Get-ChildItem (Join-Path $repositoryRoot 'build/windows-installer') -Filter '*.msi' |
        Select-Object -First 1
    if (-not $upgradeMsi) {
        throw 'The synthetic upgrade MSI was not produced.'
    }
    $upgradeMsiCopy = Join-Path $testRoot $upgradeMsi.Name
    [System.IO.File]::Copy($upgradeMsi.FullName, $upgradeMsiCopy, $true)

    Invoke-Msi -Arguments @('/i', "`"$upgradeMsiCopy`"", '/qn', '/norestart')
    $upgraded = Get-InstalledApplication
    if ($upgraded.Entry.DisplayVersion -ne $upgradeVersion) {
        throw "Expected application upgrade $upgradeVersion but found $($upgraded.Entry.DisplayVersion)."
    }
    & $upgraded.RuntimeJava -cp $probeDirectory PreferenceProbe check $fixturePath
    if ($LASTEXITCODE -ne 0) {
        throw 'The MDB preference did not survive the application upgrade.'
    }
    Assert-DatabaseUnchanged

    Uninstall-InstalledApplication
    $installed = $false
    $remaining = Get-ChildItem 'HKCU:\Software\Microsoft\Windows\CurrentVersion\Uninstall' `
        -ErrorAction SilentlyContinue |
        ForEach-Object { Get-ItemProperty -LiteralPath $_.PSPath } |
        Where-Object { $_.DisplayName -eq 'ControleDeEmprestimos' }
    if ($remaining) {
        throw 'The application remained registered after uninstall.'
    }
    & $probeLauncher -cp $probeDirectory PreferenceProbe check $fixturePath
    if ($LASTEXITCODE -ne 0) {
        throw 'Uninstall removed the per-user MDB path preference.'
    }
    Assert-DatabaseUnchanged
} finally {
    if ($installed) {
        $current = Get-ChildItem 'HKCU:\Software\Microsoft\Windows\CurrentVersion\Uninstall' `
            -ErrorAction SilentlyContinue |
            ForEach-Object { Get-ItemProperty -LiteralPath $_.PSPath } |
            Where-Object { $_.DisplayName -eq 'ControleDeEmprestimos' } |
            Select-Object -First 1
        if ($current) {
            Invoke-Msi -Arguments @('/x', "`"$($current.PSChildName)`"", '/qn', '/norestart')
        }
    }
}

& (Join-Path $repositoryRoot 'gradlew.bat') --no-daemon packageWindows "-PwindowsAppVersion=$BaseVersion"
if ($LASTEXITCODE -ne 0) {
    throw 'Could not restore the release-version MSI after lifecycle testing.'
}

Write-Host 'Per-user MSI install, upgrade, bundled runtime and uninstall checks passed with synthetic data.'
