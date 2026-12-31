$dir = "C:\Users\Mbfle\Cle_TL_Incoterms"
if (-not (Test-Path $dir)) {
    New-Item -ItemType Directory -Path $dir | Out-Null
}
$jksPath = "$dir\release-key.jks"
$keytool = "C:\android\jdk17\jdk-17.0.21.1+2\bin\keytool.exe"
if (-not (Test-Path $keytool)) {
    $keytool = "keytool"
}
if (-not (Test-Path $jksPath)) {
    & $keytool -genkey -v -keystore $jksPath -keyalg RSA -keysize 2048 -validity 10000 -alias tlincoterms -storepass "tlincoterms2025" -keypass "tlincoterms2025" -dname "CN=CFPC Maurice Delafosse, OU=BTS TL, O=CFPC, L=Dakar, C=SN"
}
$propPath = "keystore.properties"
if (-not (Test-Path $propPath)) {
    $content = "storeFile=C\:/Users/Mbfle/Cle_TL_Incoterms/release-key.jks`nstorePassword=tlincoterms2025`nkeyAlias=tlincoterms`nkeyPassword=tlincoterms2025"
    Set-Content -Path $propPath -Value $content -Encoding utf8
}
Write-Host "Keystore and properties created successfully!"
