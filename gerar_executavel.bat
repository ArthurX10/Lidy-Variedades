@echo off
chcp 65001 >nul
title Gerando Executavel - Lidy Variedades
color 0A

echo.
echo  ============================================================
echo       GERANDO INSTALADOR EXECUTAVEL (.EXE)
echo             LIDY VARIEDADES
echo  ============================================================
echo.

:: ============================================================
:: CONFIGURAÇÃO - pode ser sobrescrita por variáveis de ambiente
:: ============================================================
:: JAVA_HOME: caminho para o JDK 21+ (LTS)
:: WIX_DIR: opcional - WiX 4.x (jpackage >= JDK 16 usa nativo)
if "%JAVA_HOME%"=="" set JAVA_HOME=C:\Program Files\Java\jdk-21
if "%WIX_DIR%"=="" set WIX_DIR=C:\wix4

:: Adiciona ao PATH
set PATH=%JAVA_HOME%\bin;%WIX_DIR%;%PATH%

:: ============================================================
:: VALIDAÇÕES
:: ============================================================
:: Verifica se o JDK existe
if not exist "%JAVA_HOME%\bin\java.exe" (
    echo [ERRO] JDK nao encontrado em: %JAVA_HOME%
    echo        Instale o JDK 21+ e defina JAVA_HOME ou ajuste no script.
    pause
    exit /b 1
)

:: Verifica se jpackage existe
if not exist "%JAVA_HOME%\bin\jpackage.exe" (
    echo [ERRO] jpackage.exe nao encontrado em: %JAVA_HOME%\bin\
    echo        Use JDK 16+ (jpackage incluido).
    pause
    exit /b 1
)

:: Verifica se o Python existe
where python >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERRO] Python nao encontrado. Instale o Python 3 e tente novamente.
    pause
    exit /b 1
)

echo [1/3] Compilando Backend Spring Boot...
cd /d "%~dp0backend"
:: BUILD_CLEAN pode ser usado para forçar clean total: se BUILD_CLEAN=true, faz clean+verify (testes)
:: Por padrão, usa package -DskipTests para builds rápidos
if /d "%BUILD_CLEAN%"=="true" (
    call mvnw.cmd clean verify -q
) else (
    call mvnw.cmd clean package -DskipTests -q
)
if %errorlevel% neq 0 (
    echo.
    echo [ERRO] Falha ao compilar o Backend. Veja os erros acima.
    pause
    exit /b %errorlevel%
)
echo       Backend compilado com sucesso!

echo.
echo [2/3] Compilando Desktop JavaFX...
cd /d "%~dp0desktop"
:: BUILD_CLEAN pode ser usado para forçar clean total: se BUILD_CLEAN=true, faz clean+verify (testes)
if /d "%BUILD_CLEAN%"=="true" (
    call mvnw.cmd clean verify dependency:copy-dependencies -q
) else (
    call mvnw.cmd clean package dependency:copy-dependencies -DskipTests -q
)
if %errorlevel% neq 0 (
    echo.
    echo [ERRO] Falha ao compilar o Desktop. Veja os erros acima.
    pause
    exit /b %errorlevel%
)
echo       Desktop compilado com sucesso!

echo.
echo [3/3] Criando instalador Windows (.exe) com jpackage...
cd /d "%~dp0"
python "%~dp0build_installer.py"
if %errorlevel% neq 0 (
    echo.
    echo [ERRO] Falha ao criar o instalador. Veja os erros acima.
    pause
    exit /b %errorlevel%
)

echo.
echo  ============================================================
echo   INSTALADOR GERADO COM SUCESSO!
echo.
echo   Local: %~dp0Instalador_LidyVariedades\
echo  ============================================================
echo.
pause