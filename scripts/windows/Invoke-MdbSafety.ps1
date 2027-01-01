[CmdletBinding(SupportsShouldProcess = $true, ConfirmImpact = 'High')]
param(
    [Parameter(Mandatory)]
    [ValidateSet('Backup', 'Restore')]
    [string] $Action,

    [Parameter(Mandatory)]
    [string] $DatabasePath,

    [string] $BackupPath,

    [string] $BackupDirectory,

    [switch] $ConfirmRestore
)

$ErrorActionPreference = 'Stop'

function Get-VerifiedCopy {
    param(
        [Parameter(Mandatory)][string] $Source,
        [Parameter(Mandatory)][string] $Destination
    )

    [System.IO.File]::Copy($Source, $Destination, $false)
    $sourceHash = (Get-FileHash -LiteralPath $Source -Algorithm SHA256).Hash
    $copyHash = (Get-FileHash -LiteralPath $Destination -Algorithm SHA256).Hash
    if ($sourceHash -ne $copyHash) {
        Remove-Item -LiteralPath $Destination -Force -ErrorAction SilentlyContinue
        throw "SHA-256 verification failed for the copy at '$Destination'."
    }
    return $copyHash
}

function New-UniqueBackupPath {
    param([Parameter(Mandatory)][string] $Directory, [Parameter(Mandatory)][string] $Prefix)
    $stamp = Get-Date -Format 'yyyyMMdd-HHmmssfff'
    $suffix = [guid]::NewGuid().ToString('N').Substring(0, 8)
    return Join-Path $Directory "$Prefix-$stamp-$suffix.mdb"
}

$databasePath = [System.IO.Path]::GetFullPath($DatabasePath)
if (-not (Test-Path -LiteralPath $databasePath -PathType Leaf)) {
    throw "The selected MDB does not exist: '$databasePath'."
}
if ([System.IO.Path]::GetExtension($databasePath) -ine '.mdb') {
    throw 'The selected database must have the .mdb extension.'
}

$activeWriters = @(Get-Process -Name 'ControleDeEmprestimos', 'LionsEmpr' -ErrorAction SilentlyContinue)
if ($activeWriters.Count -gt 0) {
    $names = ($activeWriters | ForEach-Object ProcessName | Sort-Object -Unique) -join ', '
    throw "Close the Java and Delphi applications before database backup or restore. Active: $names."
}

if ([string]::IsNullOrWhiteSpace($BackupDirectory)) {
    $BackupDirectory = Join-Path (Split-Path -Parent $databasePath) 'mdb-backups'
}
$BackupDirectory = [System.IO.Path]::GetFullPath($BackupDirectory)
New-Item -ItemType Directory -Path $BackupDirectory -Force | Out-Null

if ($Action -eq 'Backup') {
    $createdBackup = New-UniqueBackupPath -Directory $BackupDirectory -Prefix 'Empr-backup'
    $hash = Get-VerifiedCopy -Source $databasePath -Destination $createdBackup
    [pscustomobject]@{
        Action              = 'Backup'
        BackupPath          = $createdBackup
        PreRestoreBackupPath = $null
        SHA256              = $hash
    }
    return
}

if (-not $ConfirmRestore) {
    throw 'Restore requires -ConfirmRestore after you have verified the selected backup.'
}
if ([string]::IsNullOrWhiteSpace($BackupPath)) {
    throw 'Restore requires the path to a verified backup file.'
}
$BackupPath = [System.IO.Path]::GetFullPath($BackupPath)
if (-not (Test-Path -LiteralPath $BackupPath -PathType Leaf)) {
    throw "The selected backup does not exist: '$BackupPath'."
}
if ([System.IO.Path]::GetExtension($BackupPath) -ine '.mdb') {
    throw 'The selected backup must have the .mdb extension.'
}
if ($BackupPath -ieq $databasePath) {
    throw 'The backup and destination must be different files.'
}

$preRestoreBackup = New-UniqueBackupPath -Directory $BackupDirectory -Prefix 'Empr-pre-restore'
$replacement = Join-Path (Split-Path -Parent $databasePath) ('.mdb-restore-' + [guid]::NewGuid().ToString('N') + '.tmp')
$replaceBackup = Join-Path (Split-Path -Parent $databasePath) ('.mdb-pre-restore-' + [guid]::NewGuid().ToString('N') + '.tmp')
$destinationHash = (Get-FileHash -LiteralPath $BackupPath -Algorithm SHA256).Hash
$currentDatabaseHash = (Get-FileHash -LiteralPath $databasePath -Algorithm SHA256).Hash

if ($PSCmdlet.ShouldProcess(
        $databasePath,
        "Restore verified backup '$BackupPath'; preserve current database as '$preRestoreBackup'")) {
    try {
        $replacementHash = Get-VerifiedCopy -Source $BackupPath -Destination $replacement
        [System.IO.File]::Replace($replacement, $databasePath, $replaceBackup)
        $restoredHash = (Get-FileHash -LiteralPath $databasePath -Algorithm SHA256).Hash
        $preRestoreHash = (Get-FileHash -LiteralPath $replaceBackup -Algorithm SHA256).Hash
        if ($restoredHash -ne $destinationHash -or
                $restoredHash -ne $replacementHash -or
                $preRestoreHash -ne $currentDatabaseHash) {
            throw 'Restored database failed SHA-256 verification.'
        }
        $copiedPreRestoreHash = Get-VerifiedCopy -Source $replaceBackup -Destination $preRestoreBackup
        if ($copiedPreRestoreHash -ne $currentDatabaseHash) {
            throw 'Pre-restore backup failed SHA-256 verification.'
        }
        Remove-Item -LiteralPath $replaceBackup -Force
    } finally {
        if (Test-Path -LiteralPath $replacement) {
            Remove-Item -LiteralPath $replacement -Force
        }
    }
    [pscustomobject]@{
        Action               = 'Restore'
        BackupPath           = $BackupPath
        PreRestoreBackupPath = $preRestoreBackup
        SHA256               = $restoredHash
    }
}
