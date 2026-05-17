@REM ----------------------------------------------------------------------------
@REM Maven Wrapper startup batch script
@echo off
set MAVEN_PROJECTBASEDIR=%~dp0

if not "%JAVA_HOME%" == "" goto OkJHome
for %%i in (java.exe) do set "JAVA_EXE=%%~$PATH:i"
goto init
:OkJHome
set "JAVA_EXE=%JAVA_HOME%/bin/java.exe"
:init
set WRAPPER_JAR="%MAVEN_PROJECTBASEDIR%.mvn\wrapper\maven-wrapper.jar"
set WRAPPER_LAUNCHER=org.apache.maven.wrapper.MavenWrapperMain
"%JAVA_EXE%" "-Dmaven.multiModuleProjectDirectory=%MAVEN_PROJECTBASEDIR:~0,-1%" -cp %WRAPPER_JAR% %WRAPPER_LAUNCHER% %*
