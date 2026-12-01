# Crea el archivo de configuración local de Orvian (contraseña de la base y secreto JWT). No imprime ningún secreto.
# Uso: powershell -ExecutionPolicy Bypass -File scripts\preparar_entorno_local.ps1
$ErrorActionPreference = 'Stop'
# Carpeta raíz del proyecto: la que contiene esta carpeta scripts
$raiz = Split-Path -Parent $PSScriptRoot
# Ruta del archivo que se va a crear
$destino = Join-Path $raiz 'backend\orvian-api\src\main\resources\application-local.properties'
# Si ya existe, no se sobrescribe para no borrar la configuración de otra persona
if (Test-Path $destino) {
    # Avisa y termina
    Write-Host "Ya existe $destino. No se cambio nada." -ForegroundColor Yellow
    return
}
# Pide la contrasena del usuario orvian_app sin mostrarla en pantalla
$clave = Read-Host 'Contrasena que le pusiste al usuario orvian_app en PostgreSQL' -AsSecureString
# Convierte la contrasena a texto solo para guardarla
$texto = [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($clave))
# Una contrasena vacia no sirve
if ([string]::IsNullOrWhiteSpace($texto)) { throw 'La contrasena no puede estar vacia.' }
# Genera un secreto JWT de 32 bytes aleatorios, distinto para cada persona
$bytes = New-Object byte[] 32
# Generador criptografico de numeros aleatorios
$generador = [Security.Cryptography.RandomNumberGenerator]::Create()
# Llena los bytes con valores aleatorios
$generador.GetBytes($bytes)
# Convierte los bytes a Base64
$secreto = [Convert]::ToBase64String($bytes)
# En un archivo .properties la barra invertida es un caracter especial, asi que se duplica
$textoSeguro = $texto.Replace('\', '\\')
# Lineas del archivo
$lineas = @(
    ('spring.datasource.password=' + $textoSeguro),
    ('orvian.seguridad.jwt.secreto=' + $secreto),
    'springdoc.api-docs.enabled=true',
    'springdoc.swagger-ui.enabled=true'
)
# Escribe el archivo en UTF-8 sin marca BOM, que dana la primera propiedad si se incluye
[System.IO.File]::WriteAllText($destino, (($lineas -join "`r`n") + "`r`n"), (New-Object System.Text.UTF8Encoding($false)))
# Confirma sin mostrar valores
Write-Host "Listo: se creo $destino" -ForegroundColor Green
Write-Host 'Ese archivo es privado: nunca lo subas a Git ni lo compartas.' -ForegroundColor Yellow
