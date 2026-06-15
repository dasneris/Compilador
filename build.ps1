$ErrorActionPreference = "Stop"
$antlr = "lib\antlr-4.13.2-complete.jar"
$gen = "src\main\java\mini"

Copy-Item "src\main\antlr\Mini.g4" "$gen\Mini.g4"
java -jar $antlr -Dlanguage=Java -visitor -package mini "$gen\Mini.g4"
Remove-Item "$gen\Mini.g4"

New-Item -ItemType Directory -Force -Path build | Out-Null
javac -cp $antlr -d build (Get-ChildItem "$gen\*.java")

Write-Host "build ok"