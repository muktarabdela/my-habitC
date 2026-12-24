@echo off
if not exist gradle\wrapper\gradle-wrapper.jar gradle wrapper --gradle-version 8.9
java -classpath gradle\wrapper\gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain %*
