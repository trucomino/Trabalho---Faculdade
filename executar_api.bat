@echo off
setlocal EnableDelayedExpansion
chcp 65001 >nul
cd /d "%~dp0"
title Baozi Store API
set "LOG=%~dp0execucao.log"

echo ==== Baozi Store - execucao %date% %time% ==== > "%LOG%"

echo.
echo [1/4] Verificando o Java...
where java >> "%LOG%" 2>&1
java -version >> "%LOG%" 2>&1
if errorlevel 1 (
  echo JAVA_NAO_ENCONTRADO >> "%LOG%"
  echo.
  echo O Java nao foi encontrado. Instale o JDK 17 ou mais recente:
  echo   winget install Microsoft.OpenJDK.17
  echo e execute este arquivo novamente.
  pause
  exit /b 1
)

echo [2/4] Verificando o Maven...
set "MVN=mvn"
where mvn >nul 2>&1
if errorlevel 1 (
  set "MVN_DIR=%USERPROFILE%\.baozistore-maven"
  set "MVN=!MVN_DIR!\apache-maven-3.9.9\bin\mvn.cmd"
  if not exist "!MVN!" (
    echo Maven nao instalado. Baixando o Maven 3.9.9 do site oficial da Apache...
    echo BAIXANDO_MAVEN >> "%LOG%"
    powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; New-Item -ItemType Directory -Force -Path '!MVN_DIR!' | Out-Null; Invoke-WebRequest -Uri 'https://archive.apache.org/dist/maven/maven-3/3.9.9/binaries/apache-maven-3.9.9-bin.zip' -OutFile '!MVN_DIR!\maven.zip'; Expand-Archive -Force '!MVN_DIR!\maven.zip' '!MVN_DIR!'" >> "%LOG%" 2>&1
    if not exist "!MVN!" (
      echo FALHA_DOWNLOAD_MAVEN >> "%LOG%"
      echo Nao foi possivel baixar o Maven. Veja o arquivo execucao.log.
      pause
      exit /b 1
    )
  )
)
echo MAVEN: !MVN! >> "%LOG%"

echo [3/4] Compilando e rodando os testes automatizados (pode levar alguns minutos na primeira vez)...
if exist data rmdir /s /q data
call "!MVN!" -B clean package >> "%LOG%" 2>&1
if errorlevel 1 (
  echo BUILD_FALHOU >> "%LOG%"
  echo A compilacao ou os testes falharam. Veja o arquivo execucao.log.
  pause
  exit /b 1
)
echo BUILD_OK >> "%LOG%"

echo [4/4] Iniciando a API em http://localhost:8080
echo NAO FECHE ESTA JANELA enquanto estiver testando no Postman.
echo INICIANDO_API >> "%LOG%"
java -jar target\baozi-store-1.0.0.jar >> "%LOG%" 2>&1
echo API_ENCERRADA >> "%LOG%"
pause
