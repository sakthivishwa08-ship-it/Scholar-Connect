$env:JAVA_HOME = "C:\Users\vimal\.tools\jdk17\jdk-17.0.21.1+2"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
$mvn = "C:\Users\vimal\.m2\wrapper\dists\apache-maven-3.9.9\8e74001100ff70d6af083c5511fcc5ec49282d7017cde82c3698eee8fdf86698\bin\mvn.cmd"

Set-Location "$PSScriptRoot\backend"
if (-not $env:SPRING_PROFILES_ACTIVE) {
    $env:SPRING_PROFILES_ACTIVE = "local"
}
Write-Host "Starting Scholar Connect Spring Boot API (profile: $env:SPRING_PROFILES_ACTIVE) on http://localhost:8080 ..."
& $mvn spring-boot:run
