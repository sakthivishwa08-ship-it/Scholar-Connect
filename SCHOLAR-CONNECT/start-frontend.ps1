$nodeDir = "C:\Users\vimal\.tools\node\node-v22.14.0-win-x64"
$env:PATH = "$nodeDir;$env:PATH"
Set-Location "$PSScriptRoot\frontend"
Write-Host "Starting Scholar Connect React Frontend on http://localhost:5173 ..."
& "$nodeDir\npm.cmd" run dev
