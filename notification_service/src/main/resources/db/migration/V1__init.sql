CREATE TABLE notificacion
(
    id              BIGINT        NOT NULL AUTO_INCREMENT,
    tipo            VARCHAR(20)   NOT NULL,
    diputado_id     INT           NOT NULL,
    nombre_diputado VARCHAR(255),
    descripcion     VARCHAR(1000),
    fecha_evento    DATETIME,
    fecha_creacion  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    url_detalle     VARCHAR(500),
    evento_ref_id   INT           NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_notificacion UNIQUE (tipo, diputado_id, evento_ref_id)
);
