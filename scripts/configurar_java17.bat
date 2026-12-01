@echo off
title Configurar JAVA_HOME al JDK 17
echo ==========================================
echo   Configurar Java 17 como Java por defecto
echo ==========================================
echo.

net session >nul 2>&1
if errorlevel 1 goto :noadmin

set "JDK17="
for %%R in ("C:\Program Files\Java" "C:\Program Files\Eclipse Adoptium" "C:\Program Files\Microsoft" "C:\Program Files\Amazon Corretto" "C:\Program Files\Zulu" "C:\Program Files\BellSoft") do call :buscar "%%~R"
if defined JDK17 goto :confirmar
goto :manual

:confirmar
echo Se encontro un JDK 17 en:
echo   %JDK17%
echo.
set /p OK=Es correcto? S/N: 
if /i "%OK%"=="S" goto :aplicar

:manual
echo.
echo Escribe la ruta completa de tu JDK 17.
echo Ejemplo: C:\Program Files\Java\jdk-17
set /p JDK17=Ruta: 
set "JDK17=%JDK17:"=%"
if not exist "%JDK17%\bin\java.exe" goto :rutamala
goto :aplicar

:rutamala
echo.
echo ERROR: no existe java.exe en "%JDK17%\bin"
pause
exit /b 1

:noadmin
echo ERROR: ejecuta este archivo como ADMINISTRADOR.
echo Clic derecho sobre el archivo y luego "Ejecutar como administrador".
pause
exit /b 1

:aplicar
echo.
echo Aplicando cambios con JDK: %JDK17%
powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; $k='HKLM:\SYSTEM\CurrentControlSet\Control\Session Manager\Environment'; $jdk=$env:JDK17; $raw=(Get-Item $k).GetValue('Path','',[Microsoft.Win32.RegistryValueOptions]::DoNotExpandEnvironmentNames); Set-Content -Path ($env:USERPROFILE+'\Path_backup.txt') -Value $raw; $parts=$raw -split ';' | Where-Object { $_ -ne '' -and $_ -notlike '*Common Files\Oracle\Java\javapath*' -and $_ -ne ($jdk+'\bin') -and $_ -ne '%%JAVA_HOME%%\bin' }; $new='%%JAVA_HOME%%\bin;' + ($parts -join ';'); Set-ItemProperty -Path $k -Name Path -Value $new -Type ExpandString"
if errorlevel 1 goto :fallo
setx JAVA_HOME "%JDK17%" /M >nul
echo.
echo ==========================================
echo LISTO. Cierra TODAS las terminales, abre una nueva y prueba:
echo    java --version
echo    echo %%JAVA_HOME%%
echo.
echo Respaldo del PATH anterior: %USERPROFILE%\Path_backup.txt
echo ==========================================
pause
exit /b 0

:fallo
echo.
echo ERROR: no se pudo modificar el PATH. No se hizo ningun cambio.
pause
exit /b 1

:buscar
if not exist "%~1" goto :eof
for /d %%D in ("%~1\*17*") do if exist "%%~D\bin\java.exe" set "JDK17=%%~D"
goto :eof
