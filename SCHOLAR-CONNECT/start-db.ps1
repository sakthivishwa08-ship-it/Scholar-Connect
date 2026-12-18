$mysqld = "C:\Users\vimal\OneDrive\Documents\MySQL\mysql-26.10.0.1-winx64\bin\mysqld.exe"
$ini = "C:\Users\vimal\.scholar-connect-db\my.ini"
if (-not (Test-Path $ini)) {
    Write-Error "Local MySQL config not found at $ini"
    exit 1
}
Write-Host "Starting local Scholar Connect MySQL server on port 3307..."
& $mysqld --defaults-file=$ini --console
