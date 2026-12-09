# ============================================================
# Prueba COMPLETA de la API TRUCK RENTAL
# ------------------------------------------------------------
# Cubre todos los endpoints y las validaciones de los DTOs.
# Requisitos: MySQL + MongoDB + backend arriba.
#
# Uso:
#   .\probar-api.ps1
#   .\probar-api.ps1 -BaseUrl http://localhost:8081
#
# OJO: crea y elimina registros de prueba. No toca el seed.
# ============================================================

param(
    [string]$BaseUrl = "http://localhost:8080"
)

$script:ok = 0
$script:fail = 0

function Ok($msg)   { Write-Host ("[OK]    " + $msg) -ForegroundColor Green; $script:ok++ }
function Fail($msg) { Write-Host ("[FALLA] " + $msg) -ForegroundColor Red;   $script:fail++ }

function Assert($cond, $msg) {
    if ($cond) { Ok $msg } else { Fail $msg }
}

function Api {
    param(
        [string]$Method,
        [string]$Path,
        $Body = $null,
        [int]$Timeout = 30
    )
    $p = @{
        Uri        = $BaseUrl + $Path
        Method     = $Method
        TimeoutSec = $Timeout
    }
    if ($null -ne $Body) {
        $p.ContentType = "application/json"
        $p.Body = ($Body | ConvertTo-Json -Depth 6 -Compress)
    }
    return Invoke-RestMethod @p
}

function Web {
    param(
        [string]$Method,
        [string]$Path,
        $Body = $null,
        [int]$Esperado = 200
    )
    $p = @{
        Uri             = $BaseUrl + $Path
        Method          = $Method
        UseBasicParsing = $true
        TimeoutSec      = 30
    }
    if ($null -ne $Body) {
        $json = $Body | ConvertTo-Json -Depth 6 -Compress
        $p.ContentType = "application/json"
        $p.Body = [Text.Encoding]::UTF8.GetBytes($json)
    }
    $r = Invoke-WebRequest @p
    Assert ($r.StatusCode -eq $Esperado) ("$Method $Path -> " + $r.StatusCode + " (esperado $Esperado)")
    if ($r.Content) { return ($r.Content | ConvertFrom-Json) } else { return $null }
}

function ErrorDe {
    param(
        [string]$Method,
        [string]$Path,
        $Body = $null,
        [int]$Esperado = 400,
        [string]$Nombre = "error"
    )
    try {
        Api $Method $Path $Body | Out-Null
        Fail ("$Nombre -> no fallo (se esperaba $Esperado)")
        return $null
    }
    catch {
        $code = 0
        if ($_.Exception.Response) { $code = [int]$_.Exception.Response.StatusCode }
        Assert ($code -eq $Esperado) ("$Nombre -> " + $code + " (esperado $Esperado)")

        # PS 5.1 deja ErrorDetails vacio: se lee el stream y se decodifica UTF-8.
        $cuerpo = $null
        if ($_.Exception.Response) {
            try {
                $stream = $_.Exception.Response.GetResponseStream()
                $reader = New-Object IO.StreamReader($stream, [Text.Encoding]::UTF8)
                $raw = $reader.ReadToEnd()
                $reader.Close()
                if ($raw) { $cuerpo = $raw | ConvertFrom-Json }
            }
            catch { $cuerpo = $null }
        }
        return $cuerpo
    }
}

function Estado {
    param([string]$Path)
    try {
        Invoke-WebRequest -Uri ($BaseUrl + $Path) -UseBasicParsing -TimeoutSec 20 | Out-Null
        return 200
    }
    catch {
        if ($_.Exception.Response) { return [int]$_.Exception.Response.StatusCode }
        return 0
    }
}

function TextoUtf8 {
    param([string]$Path)
    $r = Invoke-WebRequest -Uri ($BaseUrl + $Path) -UseBasicParsing -TimeoutSec 30
    $bytes = $r.RawContentStream.ToArray()
    return [Text.Encoding]::UTF8.GetString($bytes)
}

# ------------------------------------------------------------
# 0. Esperar la API y limpiar restos de corridas anteriores
# ------------------------------------------------------------
Write-Host "Esperando la API en $BaseUrl ..."
$listo = $false
for ($i = 0; $i -lt 60; $i++) {
    try {
        Api Get "/api/catalogos/comunas" -Timeout 3 | Out-Null
        $listo = $true
        break
    }
    catch { Start-Sleep -Seconds 2 }
}
if (-not $listo) {
    Write-Host "La API no respondio en $BaseUrl." -ForegroundColor Red
    exit 1
}
Ok "API arriba en $BaseUrl"

# Camiones primero (FK a empleado), luego empleados, luego clientes.
foreach ($pat in @("ZZ9999","ZZ0000","ZZ7001","ZZ7002","ZZ7003")) {
    try { Api Delete "/api/camiones/$pat" -Timeout 10 | Out-Null } catch { }
}
foreach ($run in @("77777777","66666666","75555555")) {
    try { Api Delete "/api/empleados/$run" -Timeout 10 | Out-Null } catch { }
}
foreach ($run in @("99999999","88888888","97777777","98888888","96666666")) {
    try { Api Delete "/api/clientes/$run" -Timeout 10 | Out-Null } catch { }
}

# ------------------------------------------------------------
# 1. Todos los catalogos
# ------------------------------------------------------------
Write-Host ""
Write-Host "== 1. Catalogos =="

$comunas = Api Get "/api/catalogos/comunas"
Assert ($comunas.Count -ge 47) ("comunas = " + $comunas.Count)
Assert (@($comunas | Where-Object { $_.idComuna -eq 83 }).Count -eq 1) "comuna 83 existe"

$marcas = Api Get "/api/catalogos/marcas"
Assert ($marcas.Count -ge 9) ("marcas = " + $marcas.Count)
Assert (@($marcas | Where-Object { $_.idMarca -eq 10 }).Count -eq 1) "marca 10 existe"

$tiposCamion = Api Get "/api/catalogos/tipos-camion"
Assert ($tiposCamion.Count -ge 5) ("tipos de camion = " + $tiposCamion.Count)
Assert (@($tiposCamion | Where-Object { $_.idTipoCamion -eq 'A' }).Count -eq 1) "tipo de camion A existe"

$tiposSalud = Api Get "/api/catalogos/tipos-salud"
Assert ($tiposSalud.Count -ge 5) ("tipos de salud = " + $tiposSalud.Count)

$estados = Api Get "/api/catalogos/estados-civil"
Assert ($estados.Count -ge 6) ("estados civiles = " + $estados.Count)

$catCli = Api Get "/api/catalogos/categorias-cliente"
Assert ($catCli.Count -ge 5) ("categorias cliente = " + $catCli.Count)

$catEmp = Api Get "/api/catalogos/categorias-empleado"
Assert ($catEmp.Count -ge 6) ("categorias empleado = " + $catEmp.Count)

$comisiones = Api Get "/api/catalogos/comisiones"
Assert ($comisiones.Count -ge 5) ("comisiones = " + $comisiones.Count)
Assert ($comisiones[0].porcComision -gt 0) ("primera comision = " + $comisiones[0].porcComision + "%")

$multas = Api Get "/api/catalogos/multas"
Assert ($multas.Count -ge 5) ("tramos de multa = " + $multas.Count)
Assert ($multas[0].montoMulta -gt 0) ("primera multa = " + $multas[0].montoMulta)

# ------------------------------------------------------------
# 2. Listados y GET por identificador
# ------------------------------------------------------------
Write-Host ""
Write-Host "== 2. Listados y GET por id =="

$clientes = Api Get "/api/clientes"
$camiones = Api Get "/api/camiones"
$empleados = Api Get "/api/empleados"
$arriendos = Api Get "/api/arriendos"
Assert ($clientes.Count -ge 111) ("clientes = " + $clientes.Count)
Assert ($camiones.Count -ge 25)  ("camiones = " + $camiones.Count)
Assert ($empleados.Count -ge 24) ("empleados = " + $empleados.Count)
Assert ($arriendos.Count -ge 163)("arriendos = " + $arriendos.Count)

$cli = Api Get "/api/clientes/10639521"
Assert ($cli.numrunCli -eq 10639521) "GET /api/clientes/10639521"
Assert ($cli.appaternoCli.Length -gt 0 -and $cli.dvrunCli.Length -eq 1) "cliente: apellido y DV vienen completos"

$cam = Api Get "/api/camiones/AA1001"
Assert ($cam.nroPatente -eq "AA1001") "GET /api/camiones/AA1001"
Assert ($cam.valorArriendoDia -eq 23000) ("camion AA1001 valor dia = " + $cam.valorArriendoDia)

$emp = Api Get ("/api/empleados/" + $empleados[0].numrunEmp)
Assert ($emp.numrunEmp -eq $empleados[0].numrunEmp) "GET /api/empleados/{run}"
Assert ($emp.sueldoBase -gt 0) "empleado: sueldo base > 0"

$arr = Api Get "/api/arriendos/1"
Assert ($arr.idArriendo -eq 1) "GET /api/arriendos/1"
Assert ($arr.nroPatente.Length -gt 0) "arriendo 1: patente presente"

Assert ((Estado "/api/clientes/99999998") -eq 404) "GET cliente inexistente -> 404"
Assert ((Estado "/api/camiones/ZZZZZZ") -eq 404) "GET camion inexistente -> 404"
Assert ((Estado "/api/empleados/99999998") -eq 404) "GET empleado inexistente -> 404"
Assert ((Estado "/api/arriendos/99999998") -eq 404) "GET arriendo inexistente -> 404"

# ------------------------------------------------------------
# 3. Cliente: CRUD + validaciones
# ------------------------------------------------------------
Write-Host ""
Write-Host "== 3. Cliente: CRUD y validaciones =="
$run = 99999999
$cliente = @{
    numrunCli      = $run
    dvrunCli       = "9"
    appaternoCli   = "PRUEBA"
    apmaternoCli   = "TEST"
    pnombreCli     = "CLIENTE"
    snombreCli     = $null
    direccion      = "CALLE PRUEBA 123"
    celularCli     = 912345678
    fonoFijoCli    = 22334455
    renta          = 500000
    fechaNacCli    = "1990-01-01"
    idComuna       = 83
    idCategoriaCli = 100
    idEstadoCivil  = 10
}
$c = Web Post "/api/clientes" $cliente 201
Assert ($c.numrunCli -eq $run) "POST cliente devuelve el RUN"
Assert ($c.apmaternoCli -eq "TEST") "POST cliente devuelve apellido materno"

$g = Api Get "/api/clientes/$run"
Assert ($g.numrunCli -eq $run -and $g.pnombreCli -eq "CLIENTE") "GET cliente recien creado"

# PUT con otro RUN en el body: la ruta manda y el body no se reutiliza.
$upd = $cliente.Clone()
$upd.numrunCli = 88888888
$upd.pnombreCli = "CLIENTE EDITADO"
$u = Api Put "/api/clientes/$run" $upd
Assert ($u.numrunCli -eq $run) "PUT cliente respeta el RUN de la ruta"
Assert ($u.pnombreCli -eq "CLIENTE EDITADO") "PUT cliente actualiza el nombre"

$rerr = ErrorDe Post "/api/clientes" $cliente 409 "POST cliente duplicado"
Assert ($null -ne $rerr -and $rerr.error.Length -gt 0) "duplicado devuelve mensaje"

$malo = $cliente.Clone(); $malo.Remove("apmaternoCli")
$rerr = ErrorDe Post "/api/clientes" $malo 400 "POST cliente sin apellido materno"
Assert ($null -ne $rerr.campos.apmaternoCli) "validacion: apmaternoCli es obligatorio"

$malo = $cliente.Clone(); $malo.numrunCli = -5
$rerr = ErrorDe Post "/api/clientes" $malo 400 "POST cliente con RUN negativo"
Assert ($null -ne $rerr.campos.numrunCli) "validacion: numrunCli debe ser positivo"

# RUN nuevo (no duplicado) con comuna inexistente => 400 de catalogo.
$malo = $cliente.Clone(); $malo.numrunCli = 97777777; $malo.idComuna = 9999
$rerr = ErrorDe Post "/api/clientes" $malo 400 "POST cliente con comuna inexistente"
Assert ($rerr.error -match "comuna") "validacion: la comuna debe existir"

$rerr = ErrorDe Put "/api/clientes/99999998" $cliente 404 "PUT cliente inexistente"
Assert ($null -ne $rerr) "PUT cliente inexistente responde 404"

Web Delete "/api/clientes/$run" $null 204 | Out-Null
Assert ((Estado "/api/clientes/$run") -eq 404) "DELETE cliente y GET posterior 404"

# ------------------------------------------------------------
# 4. Empleado: CRUD + validaciones
# ------------------------------------------------------------
Write-Host ""
Write-Host "== 4. Empleado: CRUD y validaciones =="
$runEmp = 77777777
$empleado = @{
    numrunEmp      = $runEmp
    dvrunEmp       = "7"
    appaternoEmp   = "PRUEBA"
    apmaternoEmp   = "TEST"
    pnombreEmp     = "EMPLEADO"
    snombreEmp     = $null
    direccionEmp   = "CALLE PRUEBA 456"
    sexo           = "F"
    celularEmp     = 912345678
    fonoFijoEmp    = 22334455
    fechaNac       = "1990-01-01"
    fechaContrato  = "2020-01-01"
    sueldoBase     = 800000
    idComuna       = 83
    idTipoSal      = "F"
    idEstadoCivil  = 10
    idCategoriaEmp = 4
}
$e = Web Post "/api/empleados" $empleado 201
Assert ($e.numrunEmp -eq $runEmp) "POST empleado devuelve el RUN"
Assert ($e.sueldoBase -eq 800000) "POST empleado devuelve el sueldo"

$g = Api Get "/api/empleados/$runEmp"
Assert ($g.numrunEmp -eq $runEmp -and $g.sexo -eq "F") "GET empleado recien creado"

$upd = $empleado.Clone()
$upd.numrunEmp = 66666666
$upd.pnombreEmp = "EMPLEADO EDITADO"
$u = Api Put "/api/empleados/$runEmp" $upd
Assert ($u.numrunEmp -eq $runEmp) "PUT empleado respeta el RUN de la ruta"
Assert ($u.pnombreEmp -eq "EMPLEADO EDITADO") "PUT empleado actualiza el nombre"

$rerr = ErrorDe Post "/api/empleados" $empleado 409 "POST empleado duplicado"
Assert ($null -ne $rerr) "empleado duplicado -> 409"

$malo = $empleado.Clone(); $malo.sexo = "X"
$rerr = ErrorDe Post "/api/empleados" $malo 400 "POST empleado con sexo invalido"
Assert ($null -ne $rerr.campos.sexo) "validacion: sexo debe ser F o M"

$malo = $empleado.Clone(); $malo.sueldoBase = -1
$rerr = ErrorDe Post "/api/empleados" $malo 400 "POST empleado con sueldo negativo"
Assert ($null -ne $rerr.campos.sueldoBase) "validacion: sueldoBase no negativo"

# RUN nuevo (no duplicado) con tipo de salud inexistente => 400 de catalogo.
$malo = $empleado.Clone(); $malo.numrunEmp = 75555555; $malo.idTipoSal = "ZZ"
$rerr = ErrorDe Post "/api/empleados" $malo 400 "POST empleado con tipo de salud inexistente"
Assert ($rerr.error -match "salud") "validacion: el tipo de salud debe existir"

# ------------------------------------------------------------
# 5. Camion: CRUD + validaciones
# ------------------------------------------------------------
Write-Host ""
Write-Host "== 5. Camion: CRUD y validaciones =="
$camion = @{
    nroPatente       = "ZZ9999"
    color            = "Blanco"
    motor            = "M1234"
    anio             = 2020
    valorArriendoDia = 30000
    valorGarantiaDia = 5000
    idTipoCamion     = "A"
    numrunEmp        = $runEmp
    idMarca          = 10
}
$ca = Web Post "/api/camiones" $camion 201
Assert ($ca.nroPatente -eq "ZZ9999") "POST camion devuelve la patente"
Assert ($ca.numrunEmp -eq $runEmp) "POST camion guarda el empleado"

$g = Api Get "/api/camiones/ZZ9999"
Assert ($g.nroPatente -eq "ZZ9999" -and $g.color -eq "Blanco") "GET camion recien creado"

$upd = $camion.Clone()
$upd.nroPatente = "ZZ0000"   # debe ignorarse: manda la ruta
$upd.color = "Negro"
$upd.valorArriendoDia = 31000
$u = Api Put "/api/camiones/ZZ9999" $upd
Assert ($u.nroPatente -eq "ZZ9999") "PUT camion respeta la patente de la ruta"
Assert ($u.color -eq "Negro" -and $u.valorArriendoDia -eq 31000) "PUT camion actualiza color y valor"

$rerr = ErrorDe Post "/api/camiones" $camion 409 "POST camion duplicado"
Assert ($null -ne $rerr) "camion duplicado -> 409"

$malo = $camion.Clone(); $malo.nroPatente = "ZZ7001"; $malo.anio = 1800
$rerr = ErrorDe Post "/api/camiones" $malo 400 "POST camion con anio invalido"
Assert ($null -ne $rerr.campos.anio) "validacion: anio fuera de rango"

$malo = $camion.Clone(); $malo.nroPatente = "ZZ7002"; $malo.idMarca = 9999
$rerr = ErrorDe Post "/api/camiones" $malo 400 "POST camion con marca inexistente"
Assert ($rerr.error -match "marca") "validacion: la marca debe existir"

$malo = $camion.Clone(); $malo.nroPatente = "ZZ7003"; $malo.idTipoCamion = "Z"
$rerr = ErrorDe Post "/api/camiones" $malo 400 "POST camion con tipo inexistente"
Assert ($rerr.error -match "tipo") "validacion: el tipo de camion debe existir"

Web Delete "/api/camiones/ZZ9999" $null 204 | Out-Null
Assert ((Estado "/api/camiones/ZZ9999") -eq 404) "DELETE camion y GET posterior 404"

# Recien ahora se puede borrar el empleado (el camion lo referenciaba)
Web Delete "/api/empleados/$runEmp" $null 204 | Out-Null
Assert ((Estado "/api/empleados/$runEmp") -eq 404) "DELETE empleado y GET posterior 404"

# ------------------------------------------------------------
# 6. Arriendo: MySQL + MongoDB + validaciones
# ------------------------------------------------------------
Write-Host ""
Write-Host "== 6. Arriendo: MySQL + MongoDB y validaciones =="
$nuevo = @{
    nroPatente       = "AA1001"
    numrunCli        = 10639521
    fechaIniArriendo = "2026-01-15"
    diasSolicitados  = 5
    fechaDevolucion  = "2026-01-20"
}
$ar = Web Post "/api/arriendos" $nuevo 201
$id = $ar.idArriendo
Assert ($id -gt 0) ("POST arriendo (id = $id)")
Assert ($ar.nroPatente -eq "AA1001" -and $ar.numrunCli -eq 10639521) "POST arriendo devuelve los datos"

$g = Api Get "/api/arriendos/$id"
Assert ($g.idArriendo -eq $id -and $g.diasSolicitados -eq 5) "GET arriendo en MySQL"

$doc = Api Get "/api/arriendos/mongo/$id"
Assert ($doc.camion.nroPatente -eq "AA1001") "Mongo: documento espejo del INSERT"
Assert ($doc.camion.marca.Length -gt 0 -and $doc.camion.tipo.Length -gt 0) "Mongo: marca y tipo del camion"
Assert ($doc.camion.valorArriendoDia -gt 0) "Mongo: valor diario del camion"
Assert ($doc.cliente.numrunCli -eq 10639521 -and $doc.cliente.nombre.Length -gt 0) "Mongo: cliente embebido"

$porPatente = Api Get "/api/arriendos/mongo/patente/AA1001"
Assert (@($porPatente | Where-Object { $_.idArriendo -eq $id }).Count -eq 1) "Mongo: consulta por patente"
$porCliente = Api Get "/api/arriendos/mongo/cliente/10639521"
Assert (@($porCliente | Where-Object { $_.idArriendo -eq $id }).Count -eq 1) "Mongo: consulta por cliente"

$log = Api Get "/api/logs/mysql/arriendo/$id"
Assert (@($log).Count -eq 1) ("log MySQL tras INSERT = " + @($log).Count + " (trigger FILA)")
$logM = Api Get "/api/logs/mongo/arriendo/$id"
Assert (@($logM).Count -eq 1) ("log Mongo tras INSERT = " + @($logM).Count + " (SENTENCIA)")

$upd = $nuevo.Clone(); $upd.diasSolicitados = 7
$u = Api Put "/api/arriendos/$id" $upd
Assert ($u.diasSolicitados -eq 7) "PUT arriendo (MySQL)"
$doc2 = Api Get "/api/arriendos/mongo/$id"
Assert ($doc2.diasSolicitados -eq 7) "Mongo refleja el UPDATE"
$log = Api Get "/api/logs/mysql/arriendo/$id"
Assert (@($log).Count -eq 2) ("log MySQL tras UPDATE = " + @($log).Count)
$logM = Api Get "/api/logs/mongo/arriendo/$id"
Assert (@($logM).Count -eq 2) ("log Mongo tras UPDATE = " + @($logM).Count)

Web Delete "/api/arriendos/$id" $null 204 | Out-Null
Assert ((Estado "/api/arriendos/$id") -eq 404) "DELETE arriendo (MySQL)"
Assert ((Estado "/api/arriendos/mongo/$id") -eq 404) "DELETE arriendo (MongoDB)"
$log = Api Get "/api/logs/mysql/arriendo/$id"
Assert (@($log).Count -eq 3) ("log MySQL tras DELETE = " + @($log).Count)
$logM = Api Get "/api/logs/mongo/arriendo/$id"
Assert (@($logM).Count -eq 3) ("log Mongo tras DELETE = " + @($logM).Count)

$malo = $nuevo.Clone(); $malo.diasSolicitados = 0
$rerr = ErrorDe Post "/api/arriendos" $malo 400 "POST arriendo con dias = 0"
Assert ($null -ne $rerr.campos.diasSolicitados) "validacion: diasSolicitados >= 1"

$malo = $nuevo.Clone(); $malo.numrunCli = 99999999
$rerr = ErrorDe Post "/api/arriendos" $malo 400 "POST arriendo con cliente inexistente"
Assert ($rerr.error -match "no existe") "validacion: el cliente debe existir"

$malo = $nuevo.Clone(); $malo.nroPatente = "ZZZZZZ"
$rerr = ErrorDe Post "/api/arriendos" $malo 400 "POST arriendo con patente inexistente"
Assert ($rerr.error -match "no existe") "validacion: el camion debe existir"

$malo = $nuevo.Clone(); $malo.fechaIniArriendo = "2026-13-40"
$rerr = ErrorDe Post "/api/arriendos" $malo 400 "POST arriendo con fecha invalida"
Assert ($rerr.error -match "JSON") "validacion: fecha con formato yyyy-MM-dd"

# ------------------------------------------------------------
# 7. Sincronizacion Mongo
# ------------------------------------------------------------
Write-Host ""
Write-Host "== 7. Sincronizacion MongoDB =="
$listaSql = Api Get "/api/arriendos"
$totalSql = $listaSql.Count
$sync = Api Post "/api/arriendos/mongo/sincronizar" -Timeout 120
Assert ($sync.arriendosSincronizados -eq $totalSql) `
    ("sincronizar = " + $sync.arriendosSincronizados + " (MySQL = $totalSql)")
$listaMongo = Api Get "/api/arriendos/mongo"
$totalMongo = $listaMongo.Count
Assert ($totalMongo -eq $totalSql) ("documentos Mongo = " + $totalMongo)

# ------------------------------------------------------------
# 8. Reportes y procedimientos
# ------------------------------------------------------------
Write-Host ""
Write-Host "== 8. Reportes =="
$calc = Api Get "/api/reportes/calculo?patente=AA1001&dias=5"
Assert ($calc.valorArriendoDia -eq 23000) "calculo: valor diario del camion"
Assert ($calc.valorArriendo -eq 115000) "calculo: 5 dias = 115000"
Assert ($calc.porcComision -eq 7 -and $calc.comision -eq 8050) "calculo: comision 7% = 8050"
Assert ($calc.valorTotalConComision -eq 123050) "calculo: total = 123050"

Assert ((Estado "/api/reportes/calculo?patente=ZZZZZZ&dias=5") -eq 404) "calculo con patente inexistente -> 404"

$m = Api Get "/api/reportes/multa?dias=3"
Assert ($m.montoMulta -eq 30000) "multa 3 dias = 30000"
$m = Api Get "/api/reportes/multa?dias=25"
Assert ($m.montoMulta -eq 100000) "multa 25 dias = 100000"
Assert ((Estado "/api/reportes/multa?dias=51") -eq 404) "multa fuera de tramo -> 404"

$p = Api Post "/api/reportes/historial/procesar?anio=2024"
Assert ($p.procesado -eq $true) "procesar historial 2024"
$hist = Api Get "/api/reportes/historial?anio=2024"
Assert (@($hist).Count -eq 11) ("historial 2024 = " + @($hist).Count + " filas")
$histTodos = Api Get "/api/reportes/historial"
Assert (@($histTodos).Count -ge 11) ("historial todos los anios = " + @($histTodos).Count + " filas")

$todo = Api Post "/api/reportes/procesar-todo"
Assert ($todo.procesado -eq $true) "procesar todo (historial + clientes)"
$pc = Api Post "/api/reportes/clientes-bajo-promedio/procesar"
Assert ($pc.procesado -eq $true) "procesar clientes bajo promedio"
$pH = Api Post "/api/reportes/historial/procesar"
Assert ($pH.procesado -eq $true -and $pH.anio -eq "TODOS") "procesar historial TODOS"
$bajo = Api Get "/api/reportes/clientes-bajo-promedio"
Assert (@($bajo).Count -gt 0) ("clientes bajo promedio = " + @($bajo).Count + " filas")
$bajo2026 = Api Get "/api/reportes/clientes-bajo-promedio?anio=2026"
Assert (@($bajo2026).Count -gt 0) ("clientes bajo promedio 2026 = " + @($bajo2026).Count + " filas")

$det = Api Get "/api/reportes/detalle/AA1001"
Assert (@($det).Count -eq 9) ("detalle AA1001 = " + @($det).Count + " filas")
Assert ($det[0].idArriendo -gt 0 -and $det[0].comision -ge 0) "detalle: id y comision presentes"
$detVacio = Api Get "/api/reportes/detalle/ZZZZZZ"
Assert (@($detVacio).Count -eq 0) "detalle de patente sin arriendos = lista vacia"

# ------------------------------------------------------------
# 9. Logs generales
# ------------------------------------------------------------
Write-Host ""
Write-Host "== 9. Logs =="
$logSql = Api Get "/api/logs/mysql"
$logMongo = Api Get "/api/logs/mongo"
Assert (@($logSql).Count -gt 0) ("log MySQL = " + @($logSql).Count + " filas")
Assert (@($logMongo).Count -gt 0) ("log MongoDB = " + @($logMongo).Count + " filas")
Assert (@($logSql | Where-Object { $_.nivel -eq "FILA" }).Count -gt 0) "log MySQL tiene nivel FILA"
Assert (@($logMongo | Where-Object { $_.nivel -eq "SENTENCIA" }).Count -gt 0) "log Mongo tiene nivel SENTENCIA"

# ------------------------------------------------------------
# 10. UTF-8 de ida y vuelta
# ------------------------------------------------------------
Write-Host ""
Write-Host "== 10. UTF-8 (acentos) =="
$enie = [char]0x00D1
$nombre = "MU" + $enie + "OZ"
$runUtf = 98888888
$utf = @{
    numrunCli      = $runUtf
    dvrunCli       = "8"
    appaternoCli   = $nombre
    apmaternoCli   = "TEST"
    pnombreCli     = "JOSE"
    snombreCli     = $null
    direccion      = "PASAJE " + $nombre + " 123"
    renta          = 400000
    fechaNacCli    = "1990-01-01"
    idComuna       = 83
    idCategoriaCli = 100
    idEstadoCivil  = 10
}
$json = $utf | ConvertTo-Json -Depth 6 -Compress
$r = Invoke-WebRequest -Uri ($BaseUrl + "/api/clientes") -Method Post `
    -ContentType "application/json; charset=utf-8" `
    -Body ([Text.Encoding]::UTF8.GetBytes($json)) -UseBasicParsing -TimeoutSec 30
Assert ($r.StatusCode -eq 201) ("POST cliente con acentos -> " + $r.StatusCode)

$texto = TextoUtf8 "/api/clientes/$runUtf"
Assert ($texto.Contains($nombre)) "GET devuelve el apellido con enie intacto"
Assert ($texto.Contains("PASAJE")) "GET devuelve la direccion"

Web Delete "/api/clientes/$runUtf" $null 204 | Out-Null
Assert ((Estado "/api/clientes/$runUtf") -eq 404) "limpieza del cliente UTF-8"

# ------------------------------------------------------------
# 11. Formato de respuesta e integridad
# ------------------------------------------------------------
Write-Host ""
Write-Host "== 11. Formato e integridad =="
$r = Invoke-WebRequest -Uri ($BaseUrl + "/api/clientes/10639521") -UseBasicParsing -TimeoutSec 20
Assert (($r.Headers['Content-Type'] -join ',') -match "application/json") "Content-Type application/json"

$rerr = ErrorDe Delete "/api/clientes/10639521" $null 409 "DELETE cliente con arriendos"
Assert ($null -ne $rerr) "integridad: cliente con arriendos no se borra"
Assert ((Estado "/api/clientes/10639521") -eq 200) "cliente 10639521 sigue existiendo"

$rerr = ErrorDe Delete "/api/camiones/AA1001" $null 409 "DELETE camion con arriendos"
Assert ($null -ne $rerr) "integridad: camion con arriendos no se borra"
Assert ((Estado "/api/camiones/AA1001") -eq 200) "camion AA1001 sigue existiendo"

# ------------------------------------------------------------
# 12. Swagger y health
# ------------------------------------------------------------
Write-Host ""
Write-Host "== 12. Swagger y health =="
Assert ((Estado "/swagger-ui/index.html") -eq 200) "Swagger UI"
Assert ((Estado "/v3/api-docs") -eq 200) "OpenAPI JSON"
Assert ((Estado "/favicon.ico") -eq 404) "recurso estatico inexistente -> 404"
Assert ((Estado "/api/no-existe") -eq 404) "ruta inexistente -> 404"
$h = Api Get "/actuator/health" -Timeout 45
Assert ($h.status -eq "UP") ("actuator health = " + $h.status)

# ------------------------------------------------------------
# 13. Limpieza de logs huerfanos (deja la BD como el seed)
# ------------------------------------------------------------
Write-Host ""
Write-Host "== 13. Limpieza de logs huerfanos =="
$rootPass = $env:MYSQL_ROOT_PASSWORD
if (-not $rootPass) { $rootPass = "root_pass" }
$docker = Get-Command docker -ErrorAction SilentlyContinue
if ($null -eq $docker) {
    Write-Host "[INFO] Docker no disponible: se omite la limpieza de logs." -ForegroundColor Yellow
}
else {
    try {
        $contenedores = @(docker ps --filter "name=truck-mysql" --format "{{.Names}}" 2>$null)
        if ($contenedores -contains "truck-mysql") {
            docker exec truck-mysql mysql -uroot "-p$rootPass" -e "DELETE FROM truck_rental.log_arriendo WHERE id_arriendo NOT IN (SELECT id_arriendo FROM truck_rental.arriendo_camion);" 2>$null | Out-Null
            Ok "logs MySQL huerfanos eliminados"
        }
    }
    catch { Write-Host ("[INFO] No se pudo limpiar MySQL: " + $_.Exception.Message) -ForegroundColor Yellow }

    try {
        $contenedoresM = @(docker ps --filter "name=truck-mongo" --format "{{.Names}}" 2>$null)
        if ($contenedoresM -contains "truck-mongo") {
            $eval = "const d=db.getSiblingDB('truck_rental'); const ids=d.arriendos.distinct('id_arriendo'); const r=d.log_arriendo.deleteMany({id_arriendo:{`$nin:ids}}); print('deleted='+r.deletedCount);"
            docker exec truck-mongo mongosh --quiet --eval $eval 2>$null | Out-Null
            Ok "logs MongoDB huerfanos eliminados"
        }
    }
    catch { Write-Host ("[INFO] No se pudo limpiar MongoDB: " + $_.Exception.Message) -ForegroundColor Yellow }
}

# ------------------------------------------------------------
# Resumen
# ------------------------------------------------------------
Write-Host ""
Write-Host ("Resultado: " + $script:ok + " OK, " + $script:fail + " fallas") `
    -ForegroundColor $(if ($script:fail -gt 0) { "Red" } else { "Green" })

if ($script:fail -gt 0) { exit 1 } else { exit 0 }
