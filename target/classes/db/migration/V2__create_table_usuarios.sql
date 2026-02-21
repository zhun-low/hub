CREATE TABLE usuarios (
    id BIGINT NOT NULL AUTO_INCREMENT,
    login VARCHAR(100) NOT NULL UNIQUE,
    senha VARCHAR(255) NOT NULL,
    PRIMARY KEY (id)
);

-- Inserir usuario de teste (senha: 123456)
-- A senha esta em BCrypt
INSERT INTO usuarios (login, senha) VALUES ('admin', '$2a$10$Y50UaMFOxteibQEYLrwuAeewP.tvM.JVMdlQlpCjgZZYlOFyFqFPO');

