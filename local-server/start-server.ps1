$ErrorActionPreference = 'Stop'
$dir = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $dir
$ProgressPreference = 'SilentlyContinue'

function Get-File($url, $out) {
    if (Test-Path $out) { return }
    Write-Host "Downloading $out ..."
    Invoke-WebRequest -Uri $url -OutFile $out -UseBasicParsing
}

# 1. Portable Java 25. Paper 26.3 needs Java 25.
$java = Join-Path $dir 'java25\bin\java.exe'
if (-not (Test-Path $java)) {
    Write-Host 'Downloading Java 25 ...'
    $zip = Join-Path $dir 'java25.zip'
    Get-File 'https://api.adoptium.net/v3/binary/latest/25/ga/windows/x64/jre/hotspot/normal/eclipse?project=jdk' $zip
    Expand-Archive -Path $zip -DestinationPath (Join-Path $dir 'java25') -Force
    $found = Get-ChildItem -Path (Join-Path $dir 'java25') -Filter java.exe -Recurse | Select-Object -First 1
    if (-not $found) { throw 'Java download failed: java.exe not found' }
    $java = $found.FullName
}

# 2. Paper 26.3 server (build 273).
Get-File 'https://fill-data.papermc.io/v1/objects/2279e4e07120679c8847eee24565b37494b8189b7fd9f33767a3757f2f041364/paper-26.3-273.jar' (Join-Path $dir 'paper.jar')

# 3. Plugins: ViaVersion + ViaBackwards let a 1.16.5 client join, and the bridge plugin.
New-Item -ItemType Directory -Force -Path (Join-Path $dir 'plugins') | Out-Null
Get-File 'https://cdn.modrinth.com/data/P1OZGk5p/versions/pUWEudRB/ViaVersion-5.13.0.jar' (Join-Path $dir 'plugins\ViaVersion-5.13.0.jar')
Get-File 'https://cdn.modrinth.com/data/NpvuJQoq/versions/LXAcsvtV/ViaBackwards-5.13.0.jar' (Join-Path $dir 'plugins\ViaBackwards-5.13.0.jar')
Get-File 'https://github.com/mangamesYT/modernterrain/releases/download/v1.1.0/modernterrain-bridge-1.1.0.jar' (Join-Path $dir 'plugins\modernterrain-bridge-1.1.0.jar')

# 4. Server files. online-mode=false lets you join with any name.
if (-not (Test-Path (Join-Path $dir 'eula.txt'))) {
    Set-Content -Path (Join-Path $dir 'eula.txt') -Value 'eula=true'
}
if (-not (Test-Path (Join-Path $dir 'server.properties'))) {
    @'
online-mode=false
motd=ModernTerrain test server
view-distance=4
simulation-distance=4
level-name=world
'@ | Set-Content -Path (Join-Path $dir 'server.properties')
}

Write-Host ''
Write-Host 'Starting Paper 26.3.'
Write-Host 'Wait for the line that starts with "Done". Then join in Minecraft 1.16.5 at 127.0.0.1'
Write-Host 'Type stop in this window to stop the server.'
Write-Host ''
& $java -Xms1G -Xmx2G -jar (Join-Path $dir 'paper.jar') --nogui
