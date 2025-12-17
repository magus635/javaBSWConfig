$javaExe = "c:\Users\00048\.antigravity\extensions\redhat.java-1.50.0-win32-x64\jre\21.0.9-win32-x86_64\bin\java.exe"
$env:JAVA_HOME = "c:\Users\00048\.antigravity\extensions\redhat.java-1.50.0-win32-x64\jre\21.0.9-win32-x86_64"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"

if (Test-Path $javaExe) {
    Write-Host "Java Found."
    & $javaExe -version
} else {
    Write-Host "Java NOT found at $javaExe"
}
