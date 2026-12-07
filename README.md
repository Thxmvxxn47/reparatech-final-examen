# ReparaTech · Examen final

## Ejecutar en Windows

Extrae el ZIP completo. Usa Java 17 y Node.js 24. Abre una terminal en la carpeta que contiene este archivo.

```powershell
npm.cmd ci
npm.cmd run dev
```

Espera a que aparezca «14 servicios de negocio y Gateway activos». Abre http://127.0.0.1:5173 para entrar a la tienda y http://127.0.0.1:5173/estado.html para ver los procesos y puertos. Ctrl+C cierra la aplicación. El arranque por grupos permite a Identidad encontrar los servicios de cuentas y clientes antes de importar los usuarios de demostración.

Para ejecutar únicamente los servicios y la Gateway, usa `npm.cmd run backend`. Este modo utiliza los JAR incluidos y funciona sin instalar las dependencias del frontend. Para ejecutar las pruebas con este modo, abre una segunda terminal desde la raíz:

```powershell
$env:REPARATECH_TEST_URL = 'http://127.0.0.1:4100'
npm.cmd test
```

Las pruebas crean datos de ejemplo. Para usar una base de prueba separada, define `$env:REPARATECH_DATA = "$env:TEMP\reparatech-spring-pruebas"` antes de iniciar el backend.

## Módulos

| Puerto | Carpeta | Responsabilidad |
|---|---|---|
| 4100 | api-gateway | Gateway HTTP en Node.js. Publica los alias, consulta la sesión y enruta las solicitudes. |
| 4101 | microservicios/postventa | Valida la línea devuelta y solicita el reintegro del importe vendido. |
| 4102 | microservicios/identidad | Comprueba credenciales y administra sesiones. |
| 4103 | microservicios/prestaciones | Mantiene servicios de reparación, precios y descuentos. |
| 4104 | microservicios/clasificacion | Mantiene las categorías del catálogo. |
| 4105 | microservicios/equipos | Mantiene productos, stock y movimientos de inventario. |
| 4106 | microservicios/publicaciones | Entrega el listado y el contenido de los artículos. |
| 4107 | microservicios/piezas | Consulta repuestos y ajusta existencias. |
| 4108 | microservicios/trabajos | Gestiona órdenes, asignaciones y estados del taller. |
| 4109 | microservicios/especialistas | Mantiene técnicos y calcula su carga de trabajo. |
| 4110 | microservicios/personas | Gestiona clientes y su registro. |
| 4111 | microservicios/cuentas | Administra usuarios y roles del sistema. |
| 4112 | microservicios/transacciones | Registra ventas, anulaciones y reintegros. |
| 4113 | microservicios/tarifas | Calcula el precio con descuento. |
| 4114 | microservicios/estadisticas | Calcula ventas netas, anulaciones y devoluciones. |

## Cómo recorrer el código

Abre el `pom.xml` de la raíz en IntelliJ IDEA como proyecto Maven. En cada microservicio, abre `src/main/java/cl/reparatech` y después el paquete del dominio. En **equipos**, por ejemplo, el recorrido de una modificación de inventario es:

1. `controller/ProductoController.java` recibe el HTTP y llama al servicio.
2. `service/ProductoService.java` valida el movimiento y comprueba las existencias.
3. `repository/ProductoRepository.java` registra el movimiento en H2. La infraestructura JDBC común persiste los productos.
4. `config/ApplicationConfig.java` configura el cliente para llamadas internas. El puerto y la conexión se definen en `src/main/resources/application.properties`.

Los repositorios de reportes y devoluciones obtienen los datos del servicio propietario por HTTP. Tarifas consulta su política de descuento y calcula el importe. Los servicios que mantienen registros los guardan en archivos H2 bajo `.reparatech`. Para una instalación existente, conserva los archivos de la versión anterior por separado. Esta entrega incluye datos iniciales y utiliza un formato de almacenamiento diferente al de los servicios Node.js anteriores.

## Compilar cambios

La distribución incluye los JAR de aplicación y sus dependencias compartidas en `runtime/lib`. Para desarrollar y compilar los módulos con Maven desde la raíz, ejecuta `mvn clean install`. El comando de inicio usa los JAR incluidos en las carpetas de los módulos. Para usar los recién compilados, ejecuta el siguiente bloque después de una compilación exitosa:

```powershell
Copy-Item infraestructura/target/infraestructura-1.0.0.jar infraestructura/infraestructura.jar -Force
Get-ChildItem microservicios -Directory | ForEach-Object {
    $modulo = $_.Name
    Copy-Item "$($_.FullName)/target/$modulo-1.0.0.jar.original" "$($_.FullName)/$modulo.jar" -Force
}
```

El proceso de inicio comparte una clave temporal entre la Gateway y los microservicios. Las peticiones de la tienda entran por los alias `/api/reparaciones`.
