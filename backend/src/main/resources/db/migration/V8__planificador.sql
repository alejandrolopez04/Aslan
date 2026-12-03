CREATE TABLE repasos (
    id                UUID PRIMARY KEY,
    estudiante_id     UUID             NOT NULL,
    materia_id        UUID             NOT NULL,
    tema_id           UUID             NOT NULL,
    fecha_programada  DATE             NOT NULL,
    intervalo_dias    INTEGER          NOT NULL,
    factor_facilidad  DOUBLE PRECISION NOT NULL,
    repeticion        INTEGER          NOT NULL,
    estado            VARCHAR(25)      NOT NULL,
    calificacion      INTEGER,
    fecha_realizacion DATE,
    CONSTRAINT ck_repasos_calificacion CHECK (calificacion IS NULL OR calificacion BETWEEN 1 AND 5)
);

CREATE INDEX idx_repasos_estudiante ON repasos (estudiante_id);
CREATE INDEX idx_repasos_tema ON repasos (tema_id);

CREATE TABLE planes_semanales (
    id            UUID PRIMARY KEY,
    estudiante_id UUID        NOT NULL,
    inicio_semana DATE        NOT NULL,
    generado_en   TIMESTAMPTZ NOT NULL,
    CONSTRAINT uk_planes_semanales_estudiante_semana UNIQUE (estudiante_id, inicio_semana)
);

CREATE TABLE sesiones_planificadas (
    plan_id      UUID        NOT NULL REFERENCES planes_semanales (id) ON DELETE CASCADE,
    posicion     INTEGER     NOT NULL,
    id           UUID        NOT NULL,
    materia_id   UUID        NOT NULL,
    tema_id      UUID        NOT NULL,
    fecha        DATE        NOT NULL,
    hora         TIME        NOT NULL,
    duracion_min INTEGER     NOT NULL,
    tipo         VARCHAR(10) NOT NULL,
    estado       VARCHAR(15) NOT NULL,
    PRIMARY KEY (plan_id, posicion)
);
