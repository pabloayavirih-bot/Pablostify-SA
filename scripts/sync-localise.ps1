param([string]$ArchivePath)
$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path $PSScriptRoot -Parent
$target = Join-Path $projectRoot 'shared/src/commonMain/composeResources'
if ([string]::IsNullOrWhiteSpace($ArchivePath)) {
    if ([string]::IsNullOrWhiteSpace($env:LOCO_API_KEY)) {
        throw 'Configura LOCO_API_KEY en el entorno. No guardes la clave en el repositorio.'
    }
    $ArchivePath = Join-Path $projectRoot 'shared/build/localise.zip'
    New-Item -ItemType Directory -Force (Split-Path $ArchivePath) | Out-Null
    Invoke-WebRequest 'https://localise.biz/api/export/archive/xml.zip' -Headers @{ Authorization = "Bearer $env:LOCO_API_KEY" } -OutFile $ArchivePath
}
Add-Type -AssemblyName System.IO.Compression.FileSystem
[xml]$baseline = Get-Content (Join-Path $target 'values/strings.xml') -Raw
$required = @($baseline.resources.string | ForEach-Object { $_.name })
$translations = @{}
$zip = [IO.Compression.ZipFile]::OpenRead((Resolve-Path $ArchivePath))
try {
    foreach ($entry in $zip.Entries) {
        if ($entry.FullName -notmatch '(?:^|/)(values(?:-en(?:-rUS)?|-es(?:-rES)?)?)/strings.xml$') { continue }
        $folder = switch -Regex ($Matches[1]) { '^values-en' { 'values-en'; break }; '^values-es' { 'values-es'; break }; default { 'values' } }
        if ($translations.ContainsKey($folder)) { throw "Archivo duplicado para $folder" }
        $reader = [IO.StreamReader]::new($entry.Open())
        try { $content = $reader.ReadToEnd() } finally { $reader.Dispose() }
        [xml]$xml = $content
        $actual = @($xml.resources.string | ForEach-Object { $_.name })
        $missing = @($required | Where-Object { $_ -notin $actual })
        $extra = @($actual | Where-Object { $_ -notin $required })
        $duplicate = @($actual | Group-Object | Where-Object Count -gt 1)
        if ($missing.Count -or $extra.Count -or $duplicate.Count) {
            throw "Recursos inválidos en ${folder}: faltantes=$($missing -join ',') extras=$($extra -join ',') duplicados=$($duplicate.Name -join ',')"
        }
        $translations[$folder] = $content
    }
} finally { $zip.Dispose() }
if (-not $translations.ContainsKey('values-es') -and $translations.ContainsKey('values')) {
    $translations['values-es'] = $translations['values']
}
foreach ($folder in @('values-es', 'values-en')) {
    if (-not $translations.ContainsKey($folder)) { throw "Localise no devolvió $folder/strings.xml" }
}
$translations['values'] = $translations['values-es']
foreach ($folder in @('values', 'values-es', 'values-en')) {
    $destination = Join-Path $target "$folder/strings.xml"
    [IO.File]::WriteAllText($destination, $translations[$folder], [Text.UTF8Encoding]::new($false))
    Write-Output "Importado: $folder/strings.xml"
}
