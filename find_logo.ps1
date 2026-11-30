$paths = @("C:\Users\theof\Pictures", "C:\Users\theof\OneDrive\Pictures", "C:\Users\theof\Imagens", "C:\Users\theof\Desktop", "C:\Users\theof\Downloads")
foreach ($p in $paths) {
    if (Test-Path $p) {
        Write-Host "Searching in $p..."
        Get-ChildItem -Path $p -Recurse -Include *.png,*.jpg,*.jpeg -ErrorAction SilentlyContinue | Where-Object { $_.Name -like "*pokemax*" -or $_.Name -like "*logo*" } | ForEach-Object {
            Write-Host "FOUND: $($_.FullName)"
        }
    }
}
