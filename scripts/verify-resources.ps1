$ErrorActionPreference='Stop'
$res=Join-Path (Split-Path $PSScriptRoot -Parent) 'shared/src/commonMain/composeResources'
[xml]$base=Get-Content (Join-Path $res 'values/strings.xml') -Raw
$keys=@($base.resources.string.name)
foreach($locale in @('values-en','values-es')) {
    [xml]$translated=Get-Content (Join-Path $res "$locale/strings.xml") -Raw
    $actual=@($translated.resources.string.name)
    $differences=Compare-Object $keys $actual
    if($differences) { throw "Recursos diferentes en $locale" }
    if(@($actual | Group-Object | Where-Object Count -gt 1).Count) { throw "Claves duplicadas en $locale" }
    Write-Output "$locale : $($actual.Count) recursos completos"
}
