@REM ----------------------------------------------------------------------------
@REM Maven Start Up Batch script
@REM Required ENV vars: JAVA_HOME
@REM ----------------------------------------------------------------------------
@echo off

SET JAVA_HOME=C:\Program Files\Java\jdk-21.0.10

IF "%JAVA_HOME%" == "" (
  echo Error: JAVA_HOME not set. >&2
  goto error
)

SET "MAVEN_PROJECTBASEDIR=%~dp0"

@SET MAVEN_WRAPPER_JAR="%~dp0.mvn\wrapper\maven-wrapper.jar"
@SET WRAPPER_LAUNCHER=org.apache.maven.wrapper.MavenWrapperMain

"%JAVA_HOME%\bin\java.exe" ^
  -Dmaven.multiModuleProjectDirectory="%MAVEN_PROJECTBASEDIR%" ^
  %MAVEN_OPTS% ^
  -classpath %MAVEN_WRAPPER_JAR% ^
  %WRAPPER_LAUNCHER% %*

IF ERRORLEVEL 1 GOTO error
GOTO end

:error
EXIT /B 1

:end
EXIT /B 0
