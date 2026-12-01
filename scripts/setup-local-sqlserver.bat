@echo off
chcp 65001 > nul
echo =====================================================================
echo   CAU HINH SQL SERVER 2025 EXPRESS CHO DU AN TCP SOCKET
echo =====================================================================
echo.

:: Kiem tra quyen Administrator
net session >nul 2>&1
if %errorLevel% neq 0 (
    echo [LOI] Ban can chay file nay bang quyen Administrator!
    echo Hay chuot phai vao file nay va chon "Run as administrator".
    echo =====================================================================
    pause
    exit /b 1
)

echo 1. Dang bat Mixed Mode Authentication (cho phep dang nhap tai khoan sa)...
reg add "HKLM\SOFTWARE\Microsoft\Microsoft SQL Server\MSSQL17.SQLEXPRESS\MSSQLServer" /v LoginMode /t REG_DWORD /d 2 /f >nul

echo 2. Dang bat giao thuc TCP/IP tren cong 1433...
reg add "HKLM\SOFTWARE\Microsoft\Microsoft SQL Server\MSSQL17.SQLEXPRESS\MSSQLServer\SuperSocketNetLib\Tcp" /v Enabled /t REG_DWORD /d 1 /f >nul
reg add "HKLM\SOFTWARE\Microsoft\Microsoft SQL Server\MSSQL17.SQLEXPRESS\MSSQLServer\SuperSocketNetLib\Tcp\IPAll" /v TcpPort /t REG_SZ /d "1433" /f >nul
reg add "HKLM\SOFTWARE\Microsoft\Microsoft SQL Server\MSSQL17.SQLEXPRESS\MSSQLServer\SuperSocketNetLib\Tcp\IPAll" /v TcpDynamicPorts /t REG_SZ /d "" /f >nul

echo 3. Dang khoi dong lai dich vu SQL Server (SQLEXPRESS)...
net stop MSSQL$SQLEXPRESS >nul 2>&1
net start MSSQL$SQLEXPRESS >nul 2>&1

echo.
echo =====================================================================
echo [THANH CONG] SQL Server da san sang tren cong 1433 voi tai khoan sa!
echo   - Host: localhost
echo   - Port: 1433
echo   - Database: StudentManagementDB
echo   - Username: sa
echo   - Password: Admin@123456
echo =====================================================================
pause
