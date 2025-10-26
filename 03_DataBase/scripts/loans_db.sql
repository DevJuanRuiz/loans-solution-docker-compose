/* =========================================================
   Base y tablas para cmacica.juanruiz.ms_loans_api (R2DBC)
   ========================================================= */
IF DB_ID('loans_db') IS NULL
BEGIN
  PRINT('Creando DB loans_db...');
  CREATE DATABASE loans_db;
END
GO

USE loans_db;
GO

/* CUSTOMER */
CREATE TABLE dbo.customer (
  [id]               UNIQUEIDENTIFIER  NOT NULL CONSTRAINT DF_customer_id DEFAULT NEWID(), -- quita el DEFAULT si el UUID lo pone la app
  [first_name]       VARCHAR(80)       NOT NULL,
  [last_name]        VARCHAR(120)      NOT NULL,
  [document_number]  VARCHAR(32)       NOT NULL,
  [phone_number]     VARCHAR(32)       NULL,
  [email]            VARCHAR(190)      NULL,
  [created_at]       DATETIME2(0)      NOT NULL CONSTRAINT DF_customer_created DEFAULT SYSUTCDATETIME(),
  [updated_at]       DATETIME2(0)      NULL,
  CONSTRAINT PK_customer PRIMARY KEY ([id]),
  CONSTRAINT UX_customer_document UNIQUE ([document_number])
);
GO

/* LOANS */
CREATE TABLE dbo.loans (
  [id]                UNIQUEIDENTIFIER  NOT NULL CONSTRAINT DF_loans_id DEFAULT NEWID(),  -- quita el DEFAULT si el UUID lo pone la app
  [customer_id]       UNIQUEIDENTIFIER  NOT NULL,
  [currency]          CHAR(3)           NOT NULL,
  [requested_amount]  DECIMAL(18,2)     NOT NULL,
  [term_months]       INT               NOT NULL CONSTRAINT DF_loans_term DEFAULT 12,
  [rate_id]           UNIQUEIDENTIFIER  NULL,
  [annual_rate]       DECIMAL(5,2)      NOT NULL,
  [status]            VARCHAR(20)       NOT NULL CONSTRAINT DF_loans_status DEFAULT 'PENDING',
  [requested_at]      DATETIME2(0)      NOT NULL CONSTRAINT DF_loans_requested DEFAULT SYSUTCDATETIME(),
  [created_at]        DATETIME2(0)      NOT NULL CONSTRAINT DF_loans_created DEFAULT SYSUTCDATETIME(),
  [updated_at]        DATETIME2(0)      NULL,
  CONSTRAINT PK_loans PRIMARY KEY ([id]),
  CONSTRAINT FK_loans_customer FOREIGN KEY ([customer_id]) REFERENCES dbo.customer([id]),
  CONSTRAINT CK_loans_amount CHECK ([requested_amount] > 0),
  CONSTRAINT CK_loans_term   CHECK ([term_months] > 0),
  CONSTRAINT CK_loans_rate   CHECK ([annual_rate] > 0 AND [annual_rate] <= 100)
);
GO

/* Índices */
CREATE INDEX IX_customer_created_at ON dbo.customer([created_at]);
CREATE INDEX IX_loans_customer      ON dbo.loans([customer_id]);
CREATE INDEX IX_loans_requested_at  ON dbo.loans([requested_at]);
GO

PRINT('Listo: loans_db + tablas customer y loans creadas.');
