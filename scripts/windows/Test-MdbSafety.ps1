$ErrorActionPreference = 'Stop'

$repositoryRoot = (Resolve-Path (Join-Path $PSScriptRoot '../..')).Path
$testRoot = Join-Path $repositoryRoot 'build/windows-safety-test'
$databasePath = Join-Path $testRoot 'Synthetic-Empr.mdb'
$backupDirectory = Join-Path $testRoot 'backups'
$safetyScript = Join-Path $PSScriptRoot 'Invoke-MdbSafety.ps1'

if (Test-Path $testRoot) {
    Remove-Item -LiteralPath $testRoot -Recurse -Force
}
New-Item -ItemType Directory -Path $backupDirectory -Force | Out-Null

$originalContent = 'Synthetic MDB fixture; no personal records.'
$changedContent = 'Synthetic MDB fixture after Java pilot.'
[System.IO.File]::WriteAllText($databasePath, $originalContent, [System.Text.Encoding]::UTF8)

$backupResult = & $safetyScript -Action Backup -DatabasePath $databasePath -BackupDirectory $backupDirectory
if (-not (Test-Path -LiteralPath $backupResult.BackupPath)) {
    throw 'Backup action did not create its reported backup.'
}
if ((Get-FileHash -LiteralPath $databasePath).Hash -ne (Get-FileHash -LiteralPath $backupResult.BackupPath).Hash) {
    throw 'Backup content differs from the synthetic source database.'
}

[System.IO.File]::WriteAllText($databasePath, $changedContent, [System.Text.Encoding]::UTF8)
try {
    $null = & $safetyScript -Action Restore -DatabasePath $databasePath `
        -BackupPath $backupResult.BackupPath -BackupDirectory $backupDirectory
    throw 'Restore unexpectedly accepted a request without explicit confirmation.'
} catch {
    if ($_.Exception.Message -like 'Restore unexpectedly accepted*') {
        throw
    }
}
if ([System.IO.File]::ReadAllText($databasePath) -ne $changedContent) {
    throw 'A rejected restore request changed the database.'
}

$restoreResult = & $safetyScript -Action Restore -DatabasePath $databasePath `
    -BackupPath $backupResult.BackupPath -BackupDirectory $backupDirectory -ConfirmRestore -Confirm:$false
if ([System.IO.File]::ReadAllText($databasePath) -ne $originalContent) {
    throw 'Restore did not reinstate the selected backup.'
}
if ([System.IO.File]::ReadAllText($restoreResult.PreRestoreBackupPath) -ne $changedContent) {
    throw 'Restore did not preserve the pre-restore database as a safety copy.'
}

$whatIfContent = 'Synthetic MDB fixture; WhatIf must preserve this.'
[System.IO.File]::WriteAllText($databasePath, $whatIfContent, [System.Text.Encoding]::UTF8)
$null = & $safetyScript -Action Restore -DatabasePath $databasePath `
    -BackupPath $backupResult.BackupPath -BackupDirectory $backupDirectory -ConfirmRestore -WhatIf
if ([System.IO.File]::ReadAllText($databasePath) -ne $whatIfContent) {
    throw 'WhatIf unexpectedly changed the database.'
}

Write-Host 'MDB safety script tests passed using synthetic data.'
