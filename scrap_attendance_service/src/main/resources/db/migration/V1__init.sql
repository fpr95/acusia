CREATE TABLE sesion
(
    id             INT         NOT NULL,
    legislatura_id INT         NOT NULL,
    numero         INT,
    tipo           VARCHAR(50),
    estado         VARCHAR(50),
    fecha_inicio   DATETIME,
    fecha_termino  DATETIME,
    PRIMARY KEY (id)
);

CREATE TABLE asistencia
(
    diputado_id     INT        NOT NULL,
    sesion_id       INT        NOT NULL,
    tipo_asistencia VARCHAR(50),
    PRIMARY KEY (diputado_id, sesion_id),
    CONSTRAINT fk_asistencia_sesion FOREIGN KEY (sesion_id) REFERENCES sesion (id)
);
