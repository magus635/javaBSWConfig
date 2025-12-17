$env:JAVA_HOME = "c:\Users\00048\.antigravity\extensions\redhat.java-1.50.0-win32-x64\jre\21.0.9-win32-x86_64"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"

$cmd = $args[0]
$params = $args[1..($args.Count-1)]
& $cmd $params
