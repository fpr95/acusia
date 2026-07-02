CREATE TABLE votacion
(
    id               INT NOT NULL,
    descripcion      VARCHAR(500),
    fecha            TIMESTAMP,
    total_si         INT DEFAULT 0,
    total_no         INT DEFAULT 0,
    total_abstencion INT DEFAULT 0,
    total_dispensado INT DEFAULT 0,
    quorum           VARCHAR(100),
    resultado        VARCHAR(100),
    tipo             VARCHAR(100),
    CONSTRAINT pk_votacion PRIMARY KEY (id)
);

CREATE TABLE voto_diputado
(
    diputado_id INT NOT NULL,
    votacion_id INT NOT NULL,
    opcion_voto VARCHAR(50),
    CONSTRAINT pk_voto_diputado PRIMARY KEY (diputado_id, votacion_id),
    CONSTRAINT fk_voto_votacion FOREIGN KEY (votacion_id) REFERENCES votacion (id)
);
