$ErrorActionPreference = "Stop"
$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
Push-Location $projectRoot
try {
    if (-not (Test-Path -LiteralPath "db.properties")) {
        throw "db.properties belum ada. Salin db.properties.example, lalu isi koneksi PostgreSQL lokal."
    }
    $driverJars = @(Get-ChildItem -LiteralPath "lib" -Filter "postgresql-*.jar" -File -ErrorAction SilentlyContinue)
    if ($driverJars.Count -eq 0) {
        throw "Driver PostgreSQL JDBC belum ditemukan. Letakkan postgresql-*.jar di folder lib/."
    }
    if (-not (Get-Command javac -ErrorAction SilentlyContinue)) {
        throw "JDK tidak ditemukan. Pasang JDK agar perintah javac tersedia."
    }
    if (-not (Get-Command java -ErrorAction SilentlyContinue)) {
        throw "Java tidak ditemukan. Pastikan java tersedia di PATH."
    }

    $sources = @(Get-ChildItem -Path "src" -Recurse -Filter "*.java" | ForEach-Object { $_.FullName })
    if ($sources.Count -eq 0) { throw "Source Java tidak ditemukan di folder src/." }
    New-Item -ItemType Directory -Force -Path "out" | Out-Null
    & javac -encoding UTF-8 -cp "lib/*" -d "out" $sources
    if ($LASTEXITCODE -ne 0) { throw "Kompilasi gagal. Periksa pesan javac di atas." }
    & java -cp "out;lib/*" com.laundrypro.Main
} finally {
    Pop-Location
}
