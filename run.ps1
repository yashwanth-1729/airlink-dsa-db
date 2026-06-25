# AirLink build + run helper (Windows PowerShell)
# Usage:  .\run.ps1
$ErrorActionPreference = "Stop"
$proj = $PSScriptRoot
$lib  = "$proj\lib\sqlite-jdbc-3.36.0.3.jar"

Write-Host "Compiling AirLink..." -ForegroundColor Cyan
$sources = (Get-ChildItem -Path "$proj\src" -Recurse -Filter *.java).FullName
if (Test-Path "$proj\bin") { Remove-Item -Recurse -Force "$proj\bin" }
New-Item -ItemType Directory -Force -Path "$proj\bin" | Out-Null
& javac -cp "$lib" -d "$proj\bin" $sources

Write-Host "Running airlink.main...`n" -ForegroundColor Cyan
# --enable-native-access silences the SQLite JNI warning on Java 22+.
& java --enable-native-access=ALL-UNNAMED -cp "$proj\bin;$lib" airlink.main
