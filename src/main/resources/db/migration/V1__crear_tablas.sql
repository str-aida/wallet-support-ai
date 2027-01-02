-- V1: modelo inicial de Walletpay


CREATE TABLE clientes (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    apellido VARCHAR(100) NOT NULL,
    usuario VARCHAR(100) NOT NULL UNIQUE,
    email VARCHAR(150) NOT NULL UNIQUE,
    fecha_nacimiento DATE,
    password_hash VARCHAR(200) NOT NULL,
    estado BOOLEAN NOT NULL DEFAULT TRUE,
    creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE cuentas (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    numero_cuenta VARCHAR(30) NOT NULL UNIQUE,
    tipo_cuenta VARCHAR(10) NOT NULL CHECK (tipo_cuenta IN ('CORRIENTE', 'AHORRO')),
    saldo NUMERIC(12, 2) NOT NULL DEFAULT 0.00 CHECK (saldo >= 0),
    moneda VARCHAR(3) NOT NULL CHECK (moneda IN ('ARS', 'USD')),
    cvu CHAR(22) NOT NULL UNIQUE,
    alias VARCHAR(30) NOT NULL UNIQUE,
    cliente_id BIGINT NOT NULL REFERENCES clientes(id)
);

CREATE TABLE tarjetas (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    -- Nunca el número completo ni el CVV (norma PCI DSS)
    ultimos_4 CHAR(4) NOT NULL,
    fecha_inicio DATE NOT NULL,
    fecha_vencimiento DATE NOT NULL,
    estado VARCHAR(10) NOT NULL DEFAULT 'ACTIVA' CHECK (estado IN ('ACTIVA', 'BLOQUEADA', 'VENCIDA')),
    cuenta_id BIGINT NOT NULL REFERENCES cuentas(id),
    CHECK (fecha_vencimiento > fecha_inicio)
);

CREATE TABLE transacciones (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    tipo VARCHAR(20) NOT NULL CHECK (tipo IN ('COBRO', 'PAGO', 'TRANSFERENCIA_ENVIADA', 'TRANSFERENCIA_RECIBIDA')),
    monto NUMERIC(12, 2) NOT NULL CHECK (monto > 0),
    descripcion VARCHAR(200) NOT NULL,
    estado VARCHAR(10) NOT NULL CHECK (estado IN ('APROBADA', 'PENDIENTE', 'RECHAZADA')),
    fecha_hora TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    cuenta_id BIGINT NOT NULL REFERENCES cuentas(id),
    -- Opcional: solo si se pagó con tarjeta
    tarjeta_id BIGINT REFERENCES tarjetas(id)
);

CREATE TABLE tickets (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    mensaje VARCHAR(800) NOT NULL,
    categoria VARCHAR(15) NOT NULL CHECK (categoria IN ('COBRO', 'TARJETA', 'TRANSFERENCIA', 'CUENTA', 'OTRO')),
    urgencia SMALLINT NOT NULL CHECK (urgencia BETWEEN 1 AND 5),
    resumen VARCHAR(300) NOT NULL,
    estado VARCHAR(10) NOT NULL DEFAULT 'ABIERTO' CHECK (estado IN ('ABIERTO', 'EN_CURSO', 'RESUELTO')),
    fecha_hora TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    cliente_id BIGINT NOT NULL REFERENCES clientes(id)
);

CREATE INDEX idx_cuentas_cliente ON cuentas(cliente_id);
CREATE INDEX idx_tarjetas_cuenta ON tarjetas(cuenta_id);
CREATE INDEX idx_transacciones_cuenta_fecha ON transacciones(cuenta_id, fecha_hora DESC);
CREATE INDEX idx_tickets_cliente ON tickets(cliente_id);
