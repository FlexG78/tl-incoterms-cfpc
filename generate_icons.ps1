Add-Type -AssemblyName System.Drawing
$srcPath = "app/src/main/assets/www/assets/cfpc-logo.png"
if (-not (Test-Path $srcPath)) { throw "Source logo not found at $srcPath" }
$img = [System.Drawing.Image]::FromFile((Resolve-Path $srcPath))

$densities = @(
    @{ Name = "mipmap-mdpi"; Size = 48 },
    @{ Name = "mipmap-hdpi"; Size = 72 },
    @{ Name = "mipmap-xhdpi"; Size = 96 },
    @{ Name = "mipmap-xxhdpi"; Size = 144 },
    @{ Name = "mipmap-xxxhdpi"; Size = 192 }
)

foreach ($d in $densities) {
    $dir = "app/src/main/res/" + $d.Name
    if (-not (Test-Path $dir)) { New-Item -ItemType Directory -Path $dir | Out-Null }

    $bmp = New-Object System.Drawing.Bitmap($d.Size, $d.Size)
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::HighQuality
    $g.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::HighQuality

    $pad = [int]($d.Size * 0.1)
    $innerSize = $d.Size - ($pad * 2)
    $g.DrawImage($img, $pad, $pad, $innerSize, $innerSize)
    $g.Dispose()

    $bmp.Save("$dir/ic_launcher.png", [System.Drawing.Imaging.ImageFormat]::Png)
    $bmp.Save("$dir/ic_launcher_round.png", [System.Drawing.Imaging.ImageFormat]::Png)
    $bmp.Dispose()
}
$img.Dispose()
Write-Host "Icons generated successfully!"
