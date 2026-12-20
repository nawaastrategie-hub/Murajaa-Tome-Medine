@echo off
setlocal

:: Use machine JAVA_HOME if already set (CI), else local fallback
if not defined JAVA_HOME set JAVA_HOME=C:\Users\olivi\jdk-17.0.14+7

:: Use Gradle Wrapper (will download Gradle 8.13 if needed)
set GRADLE_WRAPPER_JAR=%~dp0gradle\wrapper\gradle-wrapper.jar
set GRADLE_WRAPPER_PROPERTIES=%~dp0gradle\wrapper\gradle-wrapper.properties

if not exist "%GRADLE_WRAPPER_JAR%" (
  echo.
  echo Gradle Wrapper JAR not found at %GRADLE_WRAPPER_JAR%
  echo.
  pause
  goto eof
)

"%JAVA_HOME%\bin\java.exe" -Dorg.gradle.appname=gradlew -classpath "%GRADLE_WRAPPER_JAR%" org.gradle.wrapper.GradleWrapperMain %*
goto eof

:eof
endlocal