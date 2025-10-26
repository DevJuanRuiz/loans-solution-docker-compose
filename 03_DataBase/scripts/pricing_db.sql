/* =========================================================
   Base y tablas para cmacica.juanruiz.ms_pricing_api
   ========================================================= */

IF DB_ID('pricing_db') IS NULL
BEGIN
  PRINT('Creando DB pricing_db...');
  CREATE DATABASE pricing_db;
END
GO

USE pricing_db;
GO

CREATE TABLE dbo.rate (
  [rateId]      UNIQUEIDENTIFIER NOT NULL
      CONSTRAINT DF_rate_rateId DEFAULT NEWSEQUENTIALID(),
  [currency]    CHAR(3)          NOT NULL,            -- "PEN","USD"
  [minAmount]   DECIMAL(18,2)    NOT NULL,            -- >= 0
  [maxAmount]   DECIMAL(18,2)    NULL,                -- NULL = sin tope
  [ratePercent] DECIMAL(5,2)     NOT NULL,            -- 20.00 = 20%

  CONSTRAINT PK_rate PRIMARY KEY ([rateId]),

  -- CHECKs a nivel de tabla (pueden referenciar varias columnas)
  CONSTRAINT CK_rate_min       CHECK ([minAmount] >= 0),
  CONSTRAINT CK_rate_max       CHECK ([maxAmount] IS NULL OR [maxAmount] > [minAmount]),
  CONSTRAINT CK_rate_percent   CHECK ([ratePercent] > 0 AND [ratePercent] <= 100)
);
GO

/* Índices */
CREATE INDEX IX_rate_currency_min ON dbo.rate([currency], [minAmount]);
GO

/* Semilla opcional */
INSERT INTO dbo.rate ([currency], [minAmount], [maxAmount], [ratePercent]) VALUES
 ('PEN', 100000.00, NULL,     10.00),
 ('PEN',  10000.00, 99999.99, 15.00),
 ('PEN',   1000.00,  9999.99, 20.00),
 ('USD', 33334.00, NULL,     10.00),
 ('USD',  3334.00, 33333.99, 15.00),
 ('USD',   333.00,  3333.99, 20.00);
GO

PRINT('Listo: pricing_db + tabla rate creada.');
