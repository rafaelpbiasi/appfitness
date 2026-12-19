CREATE TABLE IF NOT EXISTS perfil (
    id               INT PRIMARY KEY,
    nome             VARCHAR(80),
    idade            INT          NOT NULL,
    sexo             VARCHAR(20)  NOT NULL,
    altura_cm        DOUBLE       NOT NULL,
    peso_kg          DOUBLE       NOT NULL,
    nivel_atividade  VARCHAR(30)  NOT NULL,
    objetivo         VARCHAR(30)  NOT NULL,
    preferencia      VARCHAR(30)  NOT NULL,
    alergias         VARCHAR(300) NOT NULL,
    evitar           VARCHAR(500) NOT NULL,
    dias_treino      INT          NOT NULL,
    local_treino     VARCHAR(20)  NOT NULL,
    experiencia      VARCHAR(20)  NOT NULL,
    atualizado_em    TIMESTAMP    NOT NULL
);

CREATE TABLE IF NOT EXISTS registro_peso (
    id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    dia      DATE   NOT NULL UNIQUE,
    peso_kg  DOUBLE NOT NULL
);

CREATE TABLE IF NOT EXISTS registro_treino (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    dia          DATE        NOT NULL,
    nome_treino  VARCHAR(40) NOT NULL
);
