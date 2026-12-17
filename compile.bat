@echo off
setlocal
cd /d "%~dp0"

if exist "%~dp0tools\jdk\bin\javac.exe" set "PATH=%~dp0tools\jdk\bin;%PATH%"

where javac >nul 2>&1
if errorlevel 1 (
    echo JDK was not found.
    echo Install JDK 17, or extract a JDK into the tools\jdk folder so tools\jdk\bin\javac.exe exists.
    exit /b 1
)

if not exist "lib\mysql-connector-j-8.0.33.jar" (
    echo Missing lib\mysql-connector-j-8.0.33.jar
    exit /b 1
)

if not exist out mkdir out

javac -encoding UTF-8 -cp "lib\mysql-connector-j-8.0.33.jar" -d out ^
  src\library\Main.java ^
  src\library\db\DatabaseConnection.java ^
  src\library\model\Book.java ^
  src\library\model\Student.java ^
  src\library\model\IssueRecord.java ^
  src\library\model\DashboardStats.java ^
  src\library\dao\UserDAO.java ^
  src\library\dao\BookDAO.java ^
  src\library\dao\StudentDAO.java ^
  src\library\dao\IssueDAO.java ^
  src\library\dao\DashboardDAO.java ^
  src\library\util\Validators.java ^
  src\library\util\Dates.java ^
  src\library\util\Dialogs.java ^
  src\library\util\ComboItem.java ^
  src\library\util\UITheme.java ^
  src\library\ui\StatCard.java ^
  src\library\ui\LoginFrame.java ^
  src\library\ui\MainFrame.java ^
  src\library\ui\DashboardPanel.java ^
  src\library\ui\BookPanel.java ^
  src\library\ui\StudentPanel.java ^
  src\library\ui\IssuePanel.java ^
  src\library\ui\ReturnPanel.java

if errorlevel 1 (
    echo Compilation failed.
    exit /b 1
)

echo Compilation successful. Run run.bat to open the application.
exit /b 0
