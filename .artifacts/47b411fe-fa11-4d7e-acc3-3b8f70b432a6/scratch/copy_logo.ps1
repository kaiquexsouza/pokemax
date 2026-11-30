$latest = Get-ChildItem -Path "C:\Users\theof\AppData\Local\Temp" -Filter "*.png" | Sort-Object LastWriteTime | Select-Object -Last 1
Write-Host "Copying $($latest.FullName) to app/src/main/res/drawable/pokemax_logo.png"
Copy-Item $latest.FullName "C:\Users\theof\AndroidStudioProjects\Pokemax\app\src\main\res\drawable\pokemax_logo.png" -Force
