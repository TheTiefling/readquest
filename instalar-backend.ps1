[CmdletBinding()]
param(
    [string]$ProjectRoot = $PSScriptRoot
)

$ErrorActionPreference = 'Stop'
$ProjectRoot = [System.IO.Path]::GetFullPath($ProjectRoot)
$payloadDirectory = Join-Path $ProjectRoot 'tools\backend-installer'
$payloadNames = @(
    'payload-01-a.txt',
    'payload-01-b.txt',
    'payload-01-c.txt',
    'payload-02.txt',
    'payload-03.txt',
    'payload-04.txt',
    'payload-05.txt'
)

Write-Host 'READQUEST - BACKEND INSTALLER' -ForegroundColor Cyan

$chunks = foreach ($name in $payloadNames) {
    $path = Join-Path $payloadDirectory $name
    if (-not (Test-Path -LiteralPath $path -PathType Leaf)) {
        throw "Installer payload is missing: $path. Pull the complete repository before running this script."
    }
    [System.IO.File]::ReadAllText($path).Trim()
}

$base64 = [string]::Join('', $chunks)
if ($base64.Length -ne 20556) {
    throw "Installer payload size check failed (expected 20556 characters, received $($base64.Length)). No project files were changed."
}

try {
    $compressedBytes = [Convert]::FromBase64String($base64)
} catch {
    throw "Installer payload is not valid Base64. No project files were changed."
}

$sha = [System.Security.Cryptography.SHA256]::Create()
try {
    $compressedHash = [BitConverter]::ToString($sha.ComputeHash($compressedBytes)).Replace('-', '').ToLowerInvariant()
} finally {
    $sha.Dispose()
}
if ($compressedHash -ne '08a58cbd42dbb4fe609e6ea15dc7e5bffdbbb5321e25ad98418af33d84e0ddba') {
    throw "Installer payload integrity check failed. No project files were changed."
}

$inputStream = [System.IO.MemoryStream]::new($compressedBytes)
$outputStream = [System.IO.MemoryStream]::new()
try {
    $gzip = [System.IO.Compression.GZipStream]::new(
        $inputStream,
        [System.IO.Compression.CompressionMode]::Decompress
    )
    try {
        $gzip.CopyTo($outputStream)
    } finally {
        $gzip.Dispose()
    }
    $scriptBytes = $outputStream.ToArray()
} finally {
    $inputStream.Dispose()
    $outputStream.Dispose()
}

$sha = [System.Security.Cryptography.SHA256]::Create()
try {
    $scriptHash = [BitConverter]::ToString($sha.ComputeHash($scriptBytes)).Replace('-', '').ToLowerInvariant()
} finally {
    $sha.Dispose()
}
if ($scriptHash -ne '43b913fd24769c310279690b206432b859a04e2a5263cbdb5567ca4b8034a3a1') {
    throw "Installer script integrity check failed. No project files were changed."
}

$tempScript = Join-Path ([System.IO.Path]::GetTempPath()) ('ReadQuest_Backend_' + [Guid]::NewGuid().ToString('N') + '.ps1')
[System.IO.File]::WriteAllBytes($tempScript, $scriptBytes)

try {
    $powershell = Join-Path $PSHOME 'powershell.exe'
    $arguments = @(
        '-NoProfile',
        '-ExecutionPolicy', 'Bypass',
        '-File', $tempScript,
        '-ProjectRoot', $ProjectRoot
    )
    & $powershell @arguments
    $exitCode = $LASTEXITCODE
    if ($exitCode -ne 0) {
        throw "Backend installer failed with exit code $exitCode. Check the error above; the backup is preserved."
    }
} finally {
    Remove-Item -LiteralPath $tempScript -Force -ErrorAction SilentlyContinue
}
