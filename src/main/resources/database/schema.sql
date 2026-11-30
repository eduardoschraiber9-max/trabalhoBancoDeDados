CREATE DATABASE IF NOT EXISTS sigpesq;
USE sigpesq;

CREATE TABLE IF NOT EXISTS usuario (
    cpf CHAR(11) NOT NULL,
    nome VARCHAR(150) NOT NULL,
    email_institucional VARCHAR(254) NOT NULL,
    nivel_acesso VARCHAR(50) NOT NULL,
    senha VARCHAR(255) NOT NULL,
    PRIMARY KEY (cpf),
    UNIQUE KEY uk_usuario_email (email_institucional)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS coordenador (
    cpf CHAR(11) NOT NULL,
    PRIMARY KEY (cpf),
    CONSTRAINT fk_coordenador_usuario
        FOREIGN KEY (cpf) REFERENCES usuario (cpf)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS participante (
    cpf_colaborador CHAR(11) NOT NULL,
    nome VARCHAR(150) NOT NULL,
    email VARCHAR(254) NOT NULL,
    tipo VARCHAR(50) NOT NULL,
    PRIMARY KEY (cpf_colaborador),
    UNIQUE KEY uk_participante_email (email)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS projeto (
    id_projeto INT NOT NULL AUTO_INCREMENT,
    cpf_coordenador CHAR(11) NOT NULL,
    titulo VARCHAR(200) NOT NULL,
    descricao TEXT,
    data_inicio DATE NOT NULL,
    data_termino DATE,
    situacao VARCHAR(20) NOT NULL DEFAULT 'Em andamento',
    PRIMARY KEY (id_projeto),
    KEY idx_projeto_coordenador (cpf_coordenador),
    CONSTRAINT fk_projeto_coordenador
        FOREIGN KEY (cpf_coordenador) REFERENCES coordenador (cpf)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_projeto_datas
        CHECK (data_termino IS NULL OR data_termino >= data_inicio)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS historico_proj (
    id_projeto INT NOT NULL,
    cpf_colaborador CHAR(11) NOT NULL,
    funcao VARCHAR(100) NOT NULL,
    data_inicio DATE NOT NULL,
    data_fim DATE,
    PRIMARY KEY (id_projeto, cpf_colaborador),
    KEY idx_historico_participante (cpf_colaborador),
    CONSTRAINT fk_historico_projeto
        FOREIGN KEY (id_projeto) REFERENCES projeto (id_projeto)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_historico_participante
        FOREIGN KEY (cpf_colaborador) REFERENCES participante (cpf_colaborador)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_historico_datas
        CHECK (data_fim IS NULL OR data_fim >= data_inicio)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS agencia (
    cnpj_agencia CHAR(14) NOT NULL,
    nome VARCHAR(150) NOT NULL,
    descricao VARCHAR(255),
    PRIMARY KEY (cnpj_agencia)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS contrato (
    id_contrato INT NOT NULL AUTO_INCREMENT,
    cnpj_agencia CHAR(14) NOT NULL,
    tipo VARCHAR(100) NOT NULL,
    valor DECIMAL(12, 2) NOT NULL,
    vigencia DATE NOT NULL,
    id_projeto INT NOT NULL,
    PRIMARY KEY (id_contrato),
    KEY idx_contrato_agencia (cnpj_agencia),
    KEY idx_contrato_projeto (id_projeto),
    CONSTRAINT fk_contrato_agencia
        FOREIGN KEY (cnpj_agencia) REFERENCES agencia (cnpj_agencia)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_contrato_projeto
        FOREIGN KEY (id_projeto) REFERENCES projeto (id_projeto)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_contrato_valor
        CHECK (valor >= 0)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS producao (
    id_producao INT NOT NULL AUTO_INCREMENT,
    id_projeto INT NOT NULL,
    titulo VARCHAR(250) NOT NULL,
    tipo VARCHAR(100) NOT NULL,
    data_publicacao VARCHAR(20) NOT NULL,
    meio_divulgacao VARCHAR(200),
    PRIMARY KEY (id_producao),
    KEY idx_producao_projeto (id_projeto),
    CONSTRAINT fk_producao_projeto
        FOREIGN KEY (id_projeto) REFERENCES projeto (id_projeto)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS autoria (
    id_producao INT NOT NULL,
    cpf_particip CHAR(11) NOT NULL,
    PRIMARY KEY (id_producao, cpf_particip),
    KEY idx_autoria_participante (cpf_particip),
    CONSTRAINT fk_autoria_producao
        FOREIGN KEY (id_producao) REFERENCES producao (id_producao)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_autoria_participante
        FOREIGN KEY (cpf_particip) REFERENCES participante (cpf_colaborador)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE = InnoDB;

INSERT INTO agencia (cnpj_agencia, nome, descricao) VALUES
    ('05232970000138', 'FAPES', 'Fundação de Amparo à Pesquisa e Inovação do Espírito Santo'),
    ('33654831000136', 'CNPq', 'Conselho Nacional de Desenvolvimento Científico e Tecnológico'),
    ('00889834000108', 'CAPES', 'Coordenação de Aperfeiçoamento de Pessoal de Nível Superior'),
    ('33749086000109', 'FINEP', 'Financiadora de Estudos e Projetos')
ON DUPLICATE KEY UPDATE nome = VALUES(nome);

INSERT INTO usuario (cpf, nome, email_institucional, nivel_acesso, senha) VALUES
    ('12345678901', 'Carlos Eduardo Moronari', 'carlos.eduardo@ufes.br', 'Coordenador de Projeto', '123456'),
    ('10987654321', 'Gestor Administrativo', 'gestor@ufes.br', 'Gestor Administrativo', '123456')
ON DUPLICATE KEY UPDATE nome = VALUES(nome);
