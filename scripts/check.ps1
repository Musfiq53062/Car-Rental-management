$ErrorActionPreference = 'Stop'
Push-Location (Join-Path $PSScriptRoot '..')
try {
    New-Item -ItemType Directory -Force -Path 'build/classes', 'build/test-classes' | Out-Null
    $source = @(Get-ChildItem -Path 'src/main/java' -Recurse -File -Filter '*.java' | Sort-Object FullName | ForEach-Object FullName)
    $tests = @(Get-ChildItem -Path 'src/test/java' -Recurse -File -Filter '*.java' | Sort-Object FullName | ForEach-Object FullName)
    & javac -source 21 -target 21 -Xlint:all -Werror -d 'build/classes' $source
    if ($LASTEXITCODE -ne 0) { throw 'Application compilation failed.' }
    & javac -source 21 -target 21 -Xlint:all -Werror -cp 'build/classes' -d 'build/test-classes' $tests
    if ($LASTEXITCODE -ne 0) { throw 'Test compilation failed.' }
    & java '-Djava.awt.headless=true' -cp 'build/classes;build/test-classes' rental.RentalTests
    if ($LASTEXITCODE -ne 0) { throw 'Regression tests failed.' }
    & jar --create --file 'build/car-rental.jar' --main-class rental.App -C 'build/classes' .
    if ($LASTEXITCODE -ne 0) { throw 'JAR packaging failed.' }
    Write-Output 'Built build/car-rental.jar'
} finally { Pop-Location }
