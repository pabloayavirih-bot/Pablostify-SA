$ErrorActionPreference = 'Stop'
if ([string]::IsNullOrWhiteSpace($env:LOCO_API_KEY)) {
    throw 'Configura LOCO_API_KEY en el entorno. No guardes la clave en el repositorio.'
}
$projectRoot = Split-Path $PSScriptRoot -Parent
$target = Join-Path $projectRoot 'shared/src/commonMain/composeResources'
$zipPath = Join-Path $projectRoot 'shared/build/localise.zip'
New-Item -ItemType Directory -Force (Split-Path $zipPath) | Out-Null
# Send the token in an HTTP header rather than exposing it in the URL/logs.
Invoke-WebRequest 'https://localise.biz/api/export/archive/xml.zip' -Headers @{ Authorization = "Bearer $env:LOCO_API_KEY" } -OutFile $zipPath
Add-Type -AssemblyName System.IO.Compression.FileSystem
$zip = [IO.Compression.ZipFile]::OpenRead($zipPath)
$count = 0
try {
    foreach ($entry in $zip.Entries) {
        # Only recognized Android string resources; never extract arbitrary ZIP paths.
        if ($entry.FullName -match '(?:^|/)(values(?:-en(?:-rUS)?|-es(?:-rES)?)?)/strings.xml$') {
            $folder = switch -Regex ($Matches[1]) { '^values-en' { 'values-en'; break }; '^values-es' { 'values-es'; break }; default { 'values' } }
            $reader = [IO.StreamReader]::new($entry.Open())
            try { $content = $reader.ReadToEnd() } finally { $reader.Dispose() }
            [xml]$xml = $content
            [xml]$baseline = Get-Content (Join-Path $target 'values/strings.xml') -Raw
            $missing = @($baseline.resources.string.name | Where-Object { $_ -notin $xml.resources.string.name })
            if ($missing.Count -gt 0) { throw "Faltan recursos en ${folder}: $($missing -join ', ')" }
            $destination = Join-Path $target "$folder/strings.xml"
            [IO.File]::WriteAllText($destination, $content, [Text.UTF8Encoding]::new($false))
            Write-Output "Importado: $folder/strings.xml"
            $count++
        }
    }
} finally { $zip.Dispose() }
if ($count -eq 0) { throw 'Localise no devolvió strings.xml para español o inglés.' }
