
/*
    SISTEMA DE GESTIÓN DE CITAS MÉDICAS – VIDAPLENA
    Script de creación del esquema: SistemaCitMedicasDB

    Contenido: tablas, restricciones, relaciones e índices.
    No incluye registros, usuarios iniciales ni datos de prueba.
    No borra ni modifica los registros existentes.

    Uso: ejecutar en SQL Server Management Studio (SSMS).
    Nota: las tablas ya existentes no se recrean ni actualizan.
*/

IF DB_ID(N'SistemaCitMedicasDB') IS NULL
    CREATE DATABASE SistemaCitMedicasDB;
GO

USE SistemaCitMedicasDB;
GO

-- 1. ROLES
IF OBJECT_ID(N'dbo.Roles', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.Roles (
        IdRol INT IDENTITY(1,1) PRIMARY KEY,
        Nombre NVARCHAR(30) NOT NULL UNIQUE
    );
END;
GO

-- 2. USUARIOS
IF OBJECT_ID(N'dbo.Usuarios', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.Usuarios (
        IdUsuario INT IDENTITY(1,1) PRIMARY KEY,
        NombreUsuario NVARCHAR(40) NOT NULL UNIQUE,
        ContrasenaHash VARCHAR(100) NOT NULL,
        IdRol INT NOT NULL,
        Activo BIT NOT NULL DEFAULT 1,

        CONSTRAINT FK_Usuarios_Roles
            FOREIGN KEY (IdRol) REFERENCES dbo.Roles(IdRol)
    );
END;
GO

-- 3. PACIENTES
IF OBJECT_ID(N'dbo.Pacientes', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.Pacientes (
        IdPaciente INT IDENTITY(1,1) PRIMARY KEY,
        TipoDocumento VARCHAR(3) NOT NULL,
        NumeroDocumento VARCHAR(11) NOT NULL,
        Nombres NVARCHAR(100) NOT NULL,
        ApellidoPaterno NVARCHAR(60) NOT NULL,
        ApellidoMaterno NVARCHAR(60) NOT NULL,
        Telefono VARCHAR(9) NULL,
        FechaNacimiento DATE NOT NULL,
        Activo BIT NOT NULL DEFAULT 1,

        CONSTRAINT UQ_Pacientes_Documento
            UNIQUE (TipoDocumento, NumeroDocumento),

        CONSTRAINT CK_Pacientes_Documento
            CHECK (
                (
                    (TipoDocumento = 'DNI' AND LEN(NumeroDocumento) = 8)
                    OR
                    (TipoDocumento = 'CE' AND LEN(NumeroDocumento) BETWEEN 9 AND 11)
                )
                AND NumeroDocumento NOT LIKE '%[^0-9]%'
            ),

        CONSTRAINT CK_Pacientes_Telefono
            CHECK (
                Telefono IS NULL OR
                (LEN(Telefono) = 9 AND Telefono NOT LIKE '%[^0-9]%')
            )
    );
END;
GO

-- 4. ESPECIALIDADES
IF OBJECT_ID(N'dbo.Especialidades', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.Especialidades (
        IdEspecialidad INT IDENTITY(1,1) PRIMARY KEY,
        Nombre NVARCHAR(80) NOT NULL UNIQUE,
        Descripcion NVARCHAR(200) NULL,
        Activa BIT NOT NULL DEFAULT 1
    );
END;
GO

-- 5. MEDICOS
IF OBJECT_ID(N'dbo.Medicos', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.Medicos (
        IdMedico INT IDENTITY(1,1) PRIMARY KEY,
        TipoDocumento VARCHAR(3) NOT NULL,
        NumeroDocumento VARCHAR(11) NOT NULL,
        Nombres NVARCHAR(100) NOT NULL,
        ApellidoPaterno NVARCHAR(60) NOT NULL,
        ApellidoMaterno NVARCHAR(60) NOT NULL,
        Telefono VARCHAR(9) NULL,
        NumeroColegiatura NVARCHAR(30) NOT NULL UNIQUE,
        IdEspecialidad INT NOT NULL,
        Activo BIT NOT NULL DEFAULT 1,

        CONSTRAINT UQ_Medicos_Documento
            UNIQUE (TipoDocumento, NumeroDocumento),

        CONSTRAINT FK_Medicos_Especialidades
            FOREIGN KEY (IdEspecialidad)
            REFERENCES dbo.Especialidades(IdEspecialidad),

        CONSTRAINT CK_Medicos_Documento
            CHECK (
                (
                    (TipoDocumento = 'DNI' AND LEN(NumeroDocumento) = 8)
                    OR
                    (TipoDocumento = 'CE' AND LEN(NumeroDocumento) BETWEEN 9 AND 11)
                )
                AND NumeroDocumento NOT LIKE '%[^0-9]%'
            ),

        CONSTRAINT CK_Medicos_Telefono
            CHECK (
                Telefono IS NULL OR
                (LEN(Telefono) = 9 AND Telefono NOT LIKE '%[^0-9]%')
            )
    );
END;
GO

-- 6. HORARIOS DE ATENCIÓN
IF OBJECT_ID(N'dbo.HorariosAtencion', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.HorariosAtencion (
        IdHorario INT IDENTITY(1,1) PRIMARY KEY,
        IdMedico INT NOT NULL,
        DiaSemana TINYINT NOT NULL,
        HoraInicio TIME(0) NOT NULL,
        HoraFin TIME(0) NOT NULL,
        DuracionConsultaMinutos SMALLINT NOT NULL,
        Activo BIT NOT NULL DEFAULT 1,

        CONSTRAINT FK_Horarios_Medicos
            FOREIGN KEY (IdMedico) REFERENCES dbo.Medicos(IdMedico),

        CONSTRAINT CK_Horarios_Dia
            CHECK (DiaSemana BETWEEN 1 AND 7),

        CONSTRAINT CK_Horarios_Horas
            CHECK (HoraInicio < HoraFin),

        CONSTRAINT CK_Horarios_Duracion
            CHECK (
                DuracionConsultaMinutos > 0
                AND DuracionConsultaMinutos <=
                    DATEDIFF(MINUTE, HoraInicio, HoraFin)
            )
    );
END;
GO

-- 7. CITAS
IF OBJECT_ID(N'dbo.Citas', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.Citas (
        IdCita INT IDENTITY(1,1) PRIMARY KEY,
        IdPaciente INT NOT NULL,
        IdMedico INT NOT NULL,
        Fecha DATE NOT NULL,
        HoraInicio TIME(0) NOT NULL,
        DuracionMinutos SMALLINT NOT NULL,
        Estado VARCHAR(15) NOT NULL DEFAULT 'PROGRAMADA',
        Observaciones NVARCHAR(500) NULL,
        IdMedicoAtendio INT NULL,
        FechaRegistro DATETIME2(0) NOT NULL
            DEFAULT SYSUTCDATETIME(),

        CONSTRAINT FK_Citas_Pacientes
            FOREIGN KEY (IdPaciente) REFERENCES dbo.Pacientes(IdPaciente),

        CONSTRAINT FK_Citas_Medicos
            FOREIGN KEY (IdMedico) REFERENCES dbo.Medicos(IdMedico),

        CONSTRAINT FK_Citas_MedicoAtendio
            FOREIGN KEY (IdMedicoAtendio) REFERENCES dbo.Medicos(IdMedico),

        CONSTRAINT CK_Citas_Duracion
            CHECK (DuracionMinutos > 0),

        CONSTRAINT CK_Citas_Estado
            CHECK (Estado IN (
                'PROGRAMADA',
                'ATENDIDA',
                'CANCELADA',
                'NO_ASISTIO'
            ))
    );
END;
GO

-- INDICES PARA CONSULTAS Y DISPONIBILIDAD
IF NOT EXISTS (
    SELECT 1 FROM sys.indexes
    WHERE object_id = OBJECT_ID(N'dbo.Citas')
      AND name = N'IX_Citas_Fecha_Estado'
)
    CREATE INDEX IX_Citas_Fecha_Estado
        ON dbo.Citas (Fecha, Estado);
GO

IF NOT EXISTS (
    SELECT 1 FROM sys.indexes
    WHERE object_id = OBJECT_ID(N'dbo.Citas')
      AND name = N'IX_Citas_Paciente_Fecha'
)
    CREATE INDEX IX_Citas_Paciente_Fecha
        ON dbo.Citas (IdPaciente, Fecha);
GO

-- Evita duplicar exactamente la hora de inicio de un médico.
IF NOT EXISTS (
    SELECT 1 FROM sys.indexes
    WHERE object_id = OBJECT_ID(N'dbo.Citas')
      AND name = N'UX_Citas_Medico_Turno'
)
    CREATE UNIQUE INDEX UX_Citas_Medico_Turno
        ON dbo.Citas (IdMedico, Fecha, HoraInicio)
        WHERE Estado <> 'CANCELADA';
GO

-- Evita que el mismo paciente tenga dos citas con igual inicio.
IF NOT EXISTS (
    SELECT 1 FROM sys.indexes
    WHERE object_id = OBJECT_ID(N'dbo.Citas')
      AND name = N'UX_Citas_Paciente_Turno'
)
    CREATE UNIQUE INDEX UX_Citas_Paciente_Turno
        ON dbo.Citas (IdPaciente, Fecha, HoraInicio)
        WHERE Estado <> 'CANCELADA';
GO
