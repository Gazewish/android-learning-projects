@echo off
pushd "%~dp0"
set "TOMCAT_DIR=..\tomcat"
set "WEBAPP_DIR=..\tomcat\webapps\UserJsonServer"

echo [1/3] Cleaning old deployment...
if exist "%WEBAPP_DIR%" rmdir /s /q "%WEBAPP_DIR%"
mkdir "%WEBAPP_DIR%\WEB-INF\classes"

echo [2/3] Compiling Servlet sources...
javac -encoding UTF-8 -cp "%TOMCAT_DIR%\lib\servlet-api.jar" -d "%WEBAPP_DIR%\WEB-INF\classes" src\com\lab\jsonserver\UserStore.java src\com\lab\jsonserver\LoginServlet.java src\com\lab\jsonserver\RegisterServlet.java src\com\lab\jsonserver\TestServlet.java
if errorlevel 1 (
    echo Compile FAILED!
    popd
    exit /b 1
)

echo [3/3] Copying web.xml and index.html...
copy /y "WEB-INF\web.xml" "%WEBAPP_DIR%\WEB-INF\web.xml" >nul
copy /y "index.html" "%WEBAPP_DIR%\index.html" >nul

echo Deploy SUCCESS!
popd
