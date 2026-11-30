# VidaPlena — Sistema de gestión de citas médicas

Proyecto final | Técnicas de Programación Orientada a Objetos | UPN | 2026-II

## Integrantes

- Aquino Romero, Dani Jhoel
- Navarro Becerra, Jhoel Addison
- Tasilla Choroco, Richar Edgar
- Trigoso Carrasco, Danilo Leonardo

## Descripción

Aplicación de escritorio para centralizar la gestión administrativa de citas médicas del Centro de Salud VidaPlena. Permite gestionar pacientes, especialidades, médicos, horarios, citas, asistencia, usuarios y reportes PDF. Cuenta con perfiles Administrador y Recepción.

## Tecnologías y requisitos

- Windows, Java JDK 26 y Apache NetBeans (proyecto Ant).
- Microsoft SQL Server compatible con el respaldo y SQL Server Management Studio (SSMS).
- JDBC 13.6.0, BCrypt 0.4 y PDFBox 3.0.8, incluidos en las carpetas de librerías del proyecto y del ejecutable.

## Estructura del proyecto

```text
SistemaCitMedicas/
├── src/
│   ├── config/
│   ├── controlador/
│   ├── dao/
│   ├── modelo/
│   ├── reportes/
│   ├── seguridad/
│   ├── sistemacitmedicas/
│   └── vista/
├── nbproject/
├── lib/
├── dist/
│   ├── SistemaCitMedicas.jar
│   └── lib/
├── build.xml
└── README.md
```

## Instalación y configuración

1. Instalar Java y SQL Server. Para editar el código, instalar también NetBeans.
2. En SQL Server Configuration Manager, habilitar TCP/IP de la instancia que utilizará el sistema. Con Escuchar todo en Sí, dejar Puertos dinámicos TCP de IPAll vacío y configurar Puerto TCP en 1433. Reiniciar el servicio de esa instancia.
3. Conectar SSMS a `localhost,1433` mediante autenticación de Windows con permisos administrativos. No utilizar LocalDB para esta configuración JDBC.
4. En Propiedades del servidor > Seguridad, habilitar autenticación de SQL Server y Windows (modo mixto). Reiniciar el servicio.
5. Restaurar `SistemaCitMedicasDB.bak` con el nombre `SistemaCitMedicasDB`. El archivo `SistemaCitMedicasDB_Estructura_Limpia.sql` es una alternativa para crear el esquema sin los datos del respaldo; no ejecutarlo sobre la base restaurada.
6. Crear el login de servicio y vincularlo a la base mediante el siguiente script, ejecutado por un administrador autorizado. Sustituir el marcador por una contraseña propia y segura en ambas líneas.

```sql
USE master;
GO
IF SUSER_ID('svc_citasmedicas') IS NULL
    CREATE LOGIN svc_citasmedicas WITH PASSWORD = 'CONTRASENA_SEGURA';
ELSE
    ALTER LOGIN svc_citasmedicas WITH PASSWORD = 'CONTRASENA_SEGURA';
ALTER LOGIN svc_citasmedicas ENABLE;
GO
USE SistemaCitMedicasDB;
GO
IF USER_ID('svc_citasmedicas') IS NULL
    CREATE USER svc_citasmedicas FOR LOGIN svc_citasmedicas;
ELSE
    ALTER USER svc_citasmedicas WITH LOGIN = svc_citasmedicas;
GO
IF IS_ROLEMEMBER('db_datareader', 'svc_citasmedicas') = 0
    ALTER ROLE db_datareader ADD MEMBER svc_citasmedicas;
IF IS_ROLEMEMBER('db_datawriter', 'svc_citasmedicas') = 0
    ALTER ROLE db_datawriter ADD MEMBER svc_citasmedicas;
GO
```

7. Probar el acceso con ese usuario en SSMS. Crear la variable de entorno de usuario `SISTEMA_SQL_PASSWORD` con la misma contraseña (Win + R, `sysdm.cpl`, Opciones avanzadas, Variables de entorno). Cerrar y volver a abrir NetBeans y las terminales.
8. Verificar que `src/config/ConexionBD.java` apunte a `localhost:1433`, base `SistemaCitMedicasDB`, usuario `svc_citasmedicas` y contraseña obtenida con `System.getenv("SISTEMA_SQL_PASSWORD")`.

## Ejecución

### Desde NetBeans

Abrir el proyecto completo, comprobar el JDK y las referencias relativas a `lib/`, ejecutar Clean and Build y presionar F6. Clase principal: `sistemacitmedicas.SistemaCitMedicas`.

### Desde el ejecutable JAR

Conservar juntos el JAR y la carpeta `lib` de `dist`. Abrir CMD dentro de `dist` y ejecutar:

```bat
java -jar SistemaCitMedicas.jar
```

Ingresar con una cuenta funcional de VidaPlena. Esta cuenta es diferente del login de conexión SQL Server.

## Arquitectura y buenas prácticas

Separación de modelos, vistas Swing, controladores y DAO. Uso de encapsulamiento, herencia, validaciones, consultas preparadas JDBC, manejo de excepciones y contraseñas de usuarios protegidas con BCrypt.

## Verificación funcional

Se ha confirmado, según las pruebas comunicadas por el equipo, el acceso al sistema en otro equipo y la ejecución del JAR. Para la entrega, registrar evidencias de inicio de sesión, permisos, mantenimiento de datos, programación y reprogramación de citas, validación de cruces, cancelación, asistencia, persistencia y exportación PDF.

## Documentación y entrega

- Guía de instalación y migración: configuración detallada del entorno y SQL Server.
- Manual breve de usuario: operación de los módulos (adjuntar al finalizar).
- Respaldo y script SQL: archivos de base de datos incluidos en la entrega.
- Informe final e historias de usuario: documentación académica complementaria.
- Evidencias y versión del repositorio: incorporar el enlace y tag/release final una vez publicados.

## Seguridad

Proyecto académico. Utilizar datos ficticios y no publicar contraseñas, variables de entorno con secretos ni datos personales reales. El usuario SQL de servicio no requiere permisos de administrador del servidor. La confianza en certificados locales debe limitarse al entorno de demostración.
