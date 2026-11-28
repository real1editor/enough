@rem Gradle startup script for Windows
@if "%DEBUG%"=="" @echo off
@rem ##########################################################################
@rem
@rem  Enough Gradle startup script. Uses the local Gradle distribution when
@rem  available, otherwise falls back to the checked-in wrapper jar.
@rem
@rem ##########################################################################

set DIRNAME=%~dp0
if "%DIRNAME%"=="" set DIRNAME=.
set APP_HOME=%DIRNAME%

if not defined JAVA_HOME set JAVA_HOME=%APP_HOME%.toolchain\jdk17\jdk-17.0.2
set JAVA_EXE=%JAVA_HOME%\bin\java.exe
if not exist "%JAVA_EXE%" set JAVA_EXE=java.exe

set LOCAL_GRADLE=%APP_HOME%.toolchain\gradle-8.7\gradle-8.7\bin\gradle.bat
if exist "%LOCAL_GRADLE%" (
    call "%LOCAL_GRADLE%" %*
    exit /b %ERRORLEVEL%
)

"%JAVA_EXE%" %JAVA_OPTS% -classpath "%APP_HOME%gradle\wrapper\gradle-wrapper.jar" org.gradle.wrapper.GradleWrapperMain %*
exit /b %ERRORLEVEL%
