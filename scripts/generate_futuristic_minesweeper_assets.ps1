Add-Type -AssemblyName System.Drawing

$ErrorActionPreference = "Stop"

$outputDir = Join-Path $PSScriptRoot "..\composeApp\src\jvmMain\composeResources\drawable"
[System.IO.Directory]::CreateDirectory($outputDir) | Out-Null

function New-Canvas {
    param([int]$Size = 128)

    $bitmap = New-Object System.Drawing.Bitmap $Size, $Size
    $graphics = [System.Drawing.Graphics]::FromImage($bitmap)
    $graphics.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
    $graphics.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $graphics.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::HighQuality
    $graphics.TextRenderingHint = [System.Drawing.Text.TextRenderingHint]::AntiAliasGridFit
    $graphics.Clear([System.Drawing.Color]::FromArgb(0, 0, 0, 0))

    return @{
        Bitmap = $bitmap
        Graphics = $graphics
        Size = $Size
    }
}

function Save-Canvas {
    param(
        [hashtable]$Canvas,
        [string]$FileName
    )

    $path = Join-Path $outputDir $FileName
    $Canvas.Bitmap.Save($path, [System.Drawing.Imaging.ImageFormat]::Png)
    $Canvas.Graphics.Dispose()
    $Canvas.Bitmap.Dispose()
}

function New-Color {
    param(
        [int]$A,
        [int]$R,
        [int]$G,
        [int]$B
    )

    return [System.Drawing.Color]::FromArgb($A, $R, $G, $B)
}

function Draw-LineGlow {
    param(
        [System.Drawing.Graphics]$Graphics,
        [System.Drawing.Color]$Color,
        [float]$Width,
        [float]$X1,
        [float]$Y1,
        [float]$X2,
        [float]$Y2
    )

    $glowPen = New-Object System.Drawing.Pen ((New-Color 70 $Color.R $Color.G $Color.B)), ($Width + 4)
    $pen = New-Object System.Drawing.Pen ($Color), $Width
    $Graphics.DrawLine($glowPen, $X1, $Y1, $X2, $Y2)
    $Graphics.DrawLine($pen, $X1, $Y1, $X2, $Y2)
    $glowPen.Dispose()
    $pen.Dispose()
}

function Draw-HudFrame {
    param(
        [System.Drawing.Graphics]$Graphics,
        [System.Drawing.Color]$Primary,
        [System.Drawing.Color]$Accent,
        [int]$Size
    )

    $left = 16
    $top = 16
    $right = $Size - 17
    $bottom = $Size - 17
    $segment = 24

    Draw-LineGlow $Graphics $Primary 4 $left $top ($left + $segment) $top
    Draw-LineGlow $Graphics $Primary 4 $left $top $left ($top + $segment)
    Draw-LineGlow $Graphics $Primary 4 ($right - $segment) $top $right $top
    Draw-LineGlow $Graphics $Primary 4 $right $top $right ($top + $segment)
    Draw-LineGlow $Graphics $Primary 4 $left ($bottom - $segment) $left $bottom
    Draw-LineGlow $Graphics $Primary 4 $left $bottom ($left + $segment) $bottom
    Draw-LineGlow $Graphics $Primary 4 $right ($bottom - $segment) $right $bottom
    Draw-LineGlow $Graphics $Primary 4 ($right - $segment) $bottom $right $bottom

    $innerPen = New-Object System.Drawing.Pen ((New-Color 75 $Primary.R $Primary.G $Primary.B)), 2
    $Graphics.DrawEllipse($innerPen, 28, 28, $Size - 56, $Size - 56)
    $innerPen.Dispose()

    Draw-LineGlow $Graphics $Accent 3 (($Size / 2) + 18) 24 (($Size / 2) + 30) 24
    Draw-LineGlow $Graphics $Accent 3 (($Size / 2) + 30) 24 (($Size / 2) + 30) 36
}

function Draw-TextGlow {
    param(
        [System.Drawing.Graphics]$Graphics,
        [string]$Text,
        [System.Drawing.Color]$Color,
        [float]$Size,
        [float]$OffsetY = 0
    )

    $fontFamily = New-Object System.Drawing.FontFamily("Arial")
    $format = New-Object System.Drawing.StringFormat
    $format.Alignment = [System.Drawing.StringAlignment]::Center
    $format.LineAlignment = [System.Drawing.StringAlignment]::Center
    $rect = New-Object System.Drawing.RectangleF -ArgumentList 0, $OffsetY, 128, 128

    $path = New-Object System.Drawing.Drawing2D.GraphicsPath
    $path.AddString($Text, $fontFamily, [int][System.Drawing.FontStyle]::Bold, $Size, $rect, $format)

    $glowPen = New-Object System.Drawing.Pen ((New-Color 70 $Color.R $Color.G $Color.B)), 10
    $glowPen.LineJoin = [System.Drawing.Drawing2D.LineJoin]::Round
    $outlinePen = New-Object System.Drawing.Pen ((New-Color 220 14 24 32)), 4
    $outlinePen.LineJoin = [System.Drawing.Drawing2D.LineJoin]::Round
    $fillBrush = New-Object System.Drawing.SolidBrush($Color)

    $Graphics.DrawPath($glowPen, $path)
    $Graphics.DrawPath($outlinePen, $path)
    $Graphics.FillPath($fillBrush, $path)

    $fillBrush.Dispose()
    $outlinePen.Dispose()
    $glowPen.Dispose()
    $path.Dispose()
    $fontFamily.Dispose()
    $format.Dispose()
}

function Draw-NumberAsset {
    param(
        [string]$Number,
        [System.Drawing.Color]$Accent,
        [string]$FileName
    )

    $canvas = New-Canvas
    $g = $canvas.Graphics
    $primary = New-Color 215 96 232 255

    Draw-HudFrame $g $primary $Accent $canvas.Size

    $glowBrush = New-Object System.Drawing.SolidBrush ((New-Color 28 $Accent.R $Accent.G $Accent.B))
    $g.FillEllipse($glowBrush, 40, 40, 48, 48)
    $glowBrush.Dispose()

    Draw-TextGlow $g $Number $Accent 54 2

    Draw-LineGlow $g $Accent 2 36 96 92 96

    Save-Canvas $canvas $FileName
}

function Draw-EmptyAsset {
    $canvas = New-Canvas
    $g = $canvas.Graphics
    $primary = New-Color 180 96 232 255
    $accent = New-Color 220 180 244 255

    Draw-HudFrame $g $primary $accent $canvas.Size

    $dotBrush = New-Object System.Drawing.SolidBrush ((New-Color 130 180 244 255))
    $g.FillEllipse($dotBrush, 58, 58, 12, 12)
    $dotBrush.Dispose()

    Draw-LineGlow $g $accent 2 44 64 84 64

    Save-Canvas $canvas "celda_vacia_hud.png"
}

function Draw-BombAsset {
    $canvas = New-Canvas
    $g = $canvas.Graphics
    $primary = New-Color 215 96 232 255
    $accent = New-Color 230 255 126 94

    Draw-HudFrame $g $primary $accent $canvas.Size

    $haloBrush = New-Object System.Drawing.SolidBrush ((New-Color 45 255 126 94))
    $g.FillEllipse($haloBrush, 26, 34, 76, 76)
    $haloBrush.Dispose()

    $bodyBrush = New-Object System.Drawing.SolidBrush ((New-Color 240 29 34 46))
    $bodyPen = New-Object System.Drawing.Pen ($accent, 4)
    $g.FillEllipse($bodyBrush, 38, 42, 52, 52)
    $g.DrawEllipse($bodyPen, 38, 42, 52, 52)

    Draw-LineGlow $g $primary 3 64 32 80 22
    Draw-LineGlow $g $primary 3 80 22 92 30

    $sparkBrush = New-Object System.Drawing.SolidBrush ($accent)
    $g.FillEllipse($sparkBrush, 90, 24, 8, 8)
    $sparkBrush.Dispose()

    Draw-LineGlow $g $accent 2 52 68 76 68
    Draw-LineGlow $g $accent 2 64 56 64 80

    $bodyBrush.Dispose()
    $bodyPen.Dispose()

    Save-Canvas $canvas "bomba_hud.png"
}

function Draw-MarkerAsset {
    $canvas = New-Canvas
    $g = $canvas.Graphics
    $primary = New-Color 215 96 232 255
    $accent = New-Color 230 255 198 96

    Draw-HudFrame $g $primary $accent $canvas.Size

    $points = @(
        (New-Object System.Drawing.PointF(64, 30)),
        (New-Object System.Drawing.PointF(92, 82)),
        (New-Object System.Drawing.PointF(64, 72)),
        (New-Object System.Drawing.PointF(36, 82))
    )

    $fillBrush = New-Object System.Drawing.SolidBrush ((New-Color 110 $accent.R $accent.G $accent.B))
    $pen = New-Object System.Drawing.Pen ($accent, 4)
    $g.FillPolygon($fillBrush, $points)
    $g.DrawPolygon($pen, $points)
    Draw-LineGlow $g $primary 3 64 26 64 92

    $fillBrush.Dispose()
    $pen.Dispose()

    Save-Canvas $canvas "marca_hud.png"
}

$numberPalette = @{
    "1" = (New-Color 255 113 225 255)
    "2" = (New-Color 255 121 245 190)
    "3" = (New-Color 255 255 197 100)
    "4" = (New-Color 255 170 154 255)
    "5" = (New-Color 255 255 126 123)
    "6" = (New-Color 255 109 255 232)
    "7" = (New-Color 255 242 242 247)
    "8" = (New-Color 255 255 151 82)
}

foreach ($entry in $numberPalette.GetEnumerator()) {
    Draw-NumberAsset $entry.Key $entry.Value ("numero_{0}_hud.png" -f $entry.Key)
}

Draw-EmptyAsset
Draw-BombAsset
Draw-MarkerAsset

Write-Output "Assets generated in $outputDir"
