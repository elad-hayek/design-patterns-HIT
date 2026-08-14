$ErrorActionPreference = 'Stop'

$projectDirectory = $PSScriptRoot
$repositoryDirectory = Split-Path -Parent $projectDirectory
$outputDirectory = Join-Path $repositoryDirectory 'out\mors-application'
$testOutput = Join-Path $outputDirectory 'test-results.txt'

New-Item -ItemType Directory -Force -Path $outputDirectory | Out-Null
$sources = Get-ChildItem -LiteralPath $projectDirectory -Filter '*.java' | ForEach-Object FullName

javac -encoding UTF-8 -d $outputDirectory $sources
if ($LASTEXITCODE -ne 0) { throw 'Compilation failed.' }

java -cp $outputDirectory MorseApplicationTest | Tee-Object -FilePath $testOutput
if ($LASTEXITCODE -ne 0) { throw 'Tests failed.' }

Write-Host "Build artifacts: $outputDirectory"
