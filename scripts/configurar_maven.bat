@echo off
title Configurar Maven
echo ==========================================
echo   Configurar MAVEN_HOME y PATH
echo ==========================================
echo.

net session >nul 2>&1
if errorlevel 1 goto :noadmin

set "MVN="
for /d %%D in ("C:\tools\apache-maven-*") do if exist "%%~D\bin\mvn.cmd" set "MVN=%%~D"
if not defined MVN goto :nomaven

echo Usando Maven en: %MVN%
powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; $k='HKLM:\SYSTEM\CurrentControlSet\Control\Session Manager\Environment'; $raw=(Get-Item $k).GetValue('Path','',[Microsoft.Win32.RegistryValueOptions]::DoNotExpandEnvironmentNames); Set-Content -Path ($env:USERPROFILE+'\Path_backup_maven.txt') -Value $raw; $parts=$raw -split ';' | Where-Object { $_ -ne '' -and $_ -ne '%%MAVEN_HOME%%\bin' }; $new=($parts -join ';') + ';%%MAVEN_HOME%%\bin'; Set-ItemProperty -Path $k -Name Path -Value $new -Type ExpandString"
if errorlevel 1 goto :fallo
setx MAVEN_HOME "%MVN%" /M >nul
echo.
echo ==========================================
echo LISTO. Cierra TODAS las ventanas de VS Code y de terminal,
echo abre una nueva y prueba:
echo    mvn -v
echo.
echo Respaldo del PATH anterior: %USERPROFILE%\Path_backup_maven.txt
echo ==========================================
pause
exit /b 0

:noadmin
echo ERROR: ejecuta este archivo como ADMINISTRADOR.
echo Clic derecho sobre el archivo y luego "Ejecutar como administrador".
pause
exit /b 1

:nomaven
echo ERROR: no se encontro ninguna carpeta C:\tools\apache-maven-*\bin\mvn.cmd
echo Revisa que Maven este descomprimido dentro de C:\tools
pause
exit /b 1

:fallo
echo.
echo ERROR: no se pudo modificar el PATH. No se hizo ningun cambio.
pause
exit /b 1
