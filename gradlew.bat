@rem
@rem Gradle startup script for Windows
@rem

@if "%DEBUG%"=="" @echo off
set DIRNAME=%~dp0
if "%DIRNAME%"=="" set DIRNAME=.
set APP_HOME=%DIRNAME%
set DEFAULT_JVM_OPTS="-Xmx64m" "-Xms64m"
set CLASSPATH=%APP_HOME%\gradle\wrapper\gradle-wrapper.jar

if defined JAVA_HOME goto findJavaFromJavaHome
set JAVA_EXE=java.exe
goto checkJar

:findJavaFromJavaHome
set JAVA_HOME=%JAVA_HOME:"=%
set JAVA_EXE=%JAVA_HOME%\bin\java.exe

:checkJar
if not exist "%CLASSPATH%" (
    where gradle >nul 2>nul
    if %ERRORLEVEL%==0 (
        gradle %*
        exit /b %ERRORLEVEL%
    )
    echo ERROR: Khong tim thay gradle-wrapper.jar hoac lenh gradle.
    echo Vui long mo du an bang Android Studio hoac chay: gradle wrapper --gradle-version 8.9
    exit /b 1
)

"%JAVA_EXE%" %DEFAULT_JVM_OPTS% -classpath "%CLASSPATH%" org.gradle.wrapper.GradleWrapperMain %*
