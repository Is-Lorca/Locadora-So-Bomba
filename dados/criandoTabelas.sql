-- MARCA
CREATE TABLE MARCA(
	id_marca int auto_increment primary key,
    nome varchar(100) not null unique
);

-- CARRO
CREATE TABLE Carro (
    id_carro INT AUTO_INCREMENT PRIMARY KEY,
    placa VARCHAR(10) NOT NULL UNIQUE,
    id_marca INT NOT NULL,
    modelo VARCHAR(60) NOT NULL,
    ano INT NOT NULL,
    cor VARCHAR(30) NOT NULL,
    quilometragem INT NOT NULL DEFAULT 0,
    disponivel BOOLEAN NOT NULL DEFAULT TRUE,
    cidade_atual VARCHAR(60) NOT NULL,
    ultima_manutencao DATE NOT NULL,
    ultima_revisao INT NOT NULL,
    precisa_revisao BOOLEAN NOT NULL DEFAULT FALSE,
    tipo ENUM('POPULAR','SEDAN','SUV') NOT NULL,
    CONSTRAINT fk_carro_marca FOREIGN KEY(id_marca) REFERENCES Marca(id_marca) ON UPDATE CASCADE ON DELETE RESTRICT
);

-- CLIENTE
CREATE TABLE Cliente (
    id_cliente INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    cpf VARCHAR(14) NOT NULL UNIQUE,
    telefone VARCHAR(20),
    email VARCHAR(100),
    endereco VARCHAR(150),
    idade INT NOT NULL
);

-- CNH
CREATE TABLE CNH (
    id_cliente INT PRIMARY KEY,
    registro VARCHAR(30) NOT NULL UNIQUE,
    categoria VARCHAR(5) NOT NULL,
    data_primeira_habilitacao DATE NOT NULL,
    data_ultima_renovacao DATE NOT NULL,
    validade DATE NOT NULL,
    CONSTRAINT fk_cnh_cliente FOREIGN KEY(id_cliente) REFERENCES Cliente(id_cliente) ON UPDATE CASCADE ON DELETE CASCADE
);
ALTER TABLE CNH MODIFY data_ultima_renovacao DATE NULL;


-- FUNCIONARIO
CREATE TABLE Funcionario (
    id_funcionario INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    cpf VARCHAR(14) UNIQUE NOT NULL,
    telefone VARCHAR(20),
    usuario INT UNIQUE NOT NULL,
    senha INT NOT NULL
);

-- LOCACAO
CREATE TABLE Locacao (
    id_locacao INT AUTO_INCREMENT PRIMARY KEY,
    id_cliente INT NOT NULL,
    id_carro INT NOT NULL,
    id_funcionario INT NOT NULL,
    data_retirada DATE NOT NULL,
    data_prevista DATE NOT NULL,
    data_devolucao DATE,
    km_retirada INT NOT NULL,
    km_devolucao INT,
    status ENUM('EM_VIGOR', 'FINALIZADA', 'CANCELADA') NOT NULL,
    seguro ENUM('BASICO', 'INTERMEDIARIO', 'PREMIUM') NOT NULL,
    valor_total DECIMAL(10,2) DEFAULT 0,
    adicional_atraso BOOLEAN DEFAULT FALSE,
    CONSTRAINT fk_locacao_cliente FOREIGN KEY(id_cliente) REFERENCES Cliente(id_cliente)ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_locacao_carro FOREIGN KEY(id_carro) REFERENCES Carro(id_carro) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_locacao_funcionario FOREIGN KEY(id_funcionario) REFERENCES Funcionario(id_funcionario) ON UPDATE CASCADE ON DELETE RESTRICT
);

-- CONTRATO
CREATE TABLE Contrato (
    id_contrato INT AUTO_INCREMENT PRIMARY KEY,
    id_locacao INT NOT NULL UNIQUE,
    data_emissao DATE NOT NULL,
    termos TEXT NOT NULL,
    assinado BOOLEAN NOT NULL,
    CONSTRAINT fk_contrato_locacao FOREIGN KEY(id_locacao) REFERENCES Locacao(id_locacao) ON UPDATE CASCADE ON DELETE CASCADE
);