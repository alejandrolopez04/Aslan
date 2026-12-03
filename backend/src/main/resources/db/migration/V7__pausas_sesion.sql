CREATE TABLE pausas_sesion (
    sesion_id   UUID         NOT NULL REFERENCES sesiones_estudio (id) ON DELETE CASCADE,
    posicion    INTEGER      NOT NULL,
    motivo      VARCHAR(30)  NOT NULL,
    descripcion VARCHAR(120) NOT NULL,
    fecha       TIMESTAMPTZ  NOT NULL,
    PRIMARY KEY (sesion_id, posicion)
);

ALTER TABLE registros_sesion ADD COLUMN pausas INTEGER NOT NULL DEFAULT 0;
