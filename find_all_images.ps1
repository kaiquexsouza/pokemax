$paths = @("C:\Users\theof\Pictures", "C:\Users\theof\OneDrive\Pictures", "C:\Users\theof\Imagens", "C:\Users\theof\Desktop")
foreach ($p in $paths) {
    if (Test-Path $p) {
        Write-Host "Listing images in $p..."
        Get-ChildItem -Path $p -Recurse -Include *.png,*.jpg,*.jpeg -ErrorAction SilentlyContinue | ForEach-Object {
            Write-Host "IMG: $($_.FullName)"
        }
    }
}
