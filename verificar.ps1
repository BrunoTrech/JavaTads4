param([switch]$Banco)
$ErrorActionPreference = 'Stop'
$jdkTattoo = if ($env:JAVA_HOME -and (Test-Path -LiteralPath (Join-Path $env:JAVA_HOME 'bin\javac.exe'))) { $env:JAVA_HOME } else { 'C:\Program Files\Apache NetBeans\jdk' }
$mavenTattoo = Get-Command mvn.cmd -ErrorAction SilentlyContinue
$mavenArquivoTattoo = if ($mavenTattoo) { $mavenTattoo.Source } else { 'C:\Program Files\Apache NetBeans\java\maven\bin\mvn.cmd' }
$env:JAVA_HOME = $jdkTattoo
Push-Location $PSScriptRoot
try {
 & $mavenArquivoTattoo -o package
 if ($LASTEXITCODE -ne 0) { throw 'A compilação falhou. Se faltar uma dependência, execute mvn package com acesso à internet.' }
 & (Join-Path $jdkTattoo 'bin\java.exe') -cp 'target\classes;target\test-classes' testes.VerificacoesTattoo
 if ($LASTEXITCODE -ne 0) { throw 'As verificações falharam.' }
 if ($Banco) {
  $driverTattoo = Join-Path $env:USERPROFILE '.m2\repository\com\mysql\mysql-connector-j\8.0.33\mysql-connector-j-8.0.33.jar'
  if (!(Test-Path -LiteralPath $driverTattoo)) { throw 'Driver MySQL não encontrado no cache Maven.' }
  & (Join-Path $jdkTattoo 'bin\java.exe') -cp "target\classes;$driverTattoo" conexao.DiagnosticoBanco
  if ($LASTEXITCODE -ne 0) { throw 'O diagnóstico do banco falhou.' }
 }
} finally { Pop-Location }
