$picPath = [Environment]::GetFolderPath('MyPictures')
Write-Host "MyPictures path: $picPath"
if (Test-Path $picPath) {
    Get-ChildItem -Path $picPath -Recurse -Include *.png,*.jpg,*.jpeg -ErrorAction SilentlyContinue | ForEach-Object {
        Write-Host "IMG: $($_.FullName)"
    }
}
$desktopPath = [Environment]::GetFolderPath('Desktop')
Write-Host "Desktop path: $desktopPath"
if (Test-Path $desktopPath) {
    Get-ChildItem -Path $desktopPath -Recurse -Include *.png,*.jpg,*.jpeg -ErrorAction SilentlyContinue | ForEach-Object {
        Write-Host "IMG: $($_.FullName)"
    }
}
