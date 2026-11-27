# 🚗 Locadora Só Bomba

Sistema de gerenciamento de locadora de veículos desenvolvido em Java, utilizando conceitos de Programação Orientada a Objetos (POO), persistência de dados em arquivos JSON e geração de documentos PDF.

---

## 👩‍💻 Desenvolvedora

**Nome:** Isis Lorca  
**Matrícula:** 1301392611007 

---

# 📌 Sobre o Projeto

O projeto consiste no desenvolvimento de um sistema para gerenciamento de uma locadora de veículos, substituindo controles manuais por uma aplicação capaz de realizar:

- Cadastro e gerenciamento de clientes;
- Controle de veículos e suas categorias;
- Gerenciamento de funcionários e autenticação;
- Processo completo de locação;
- Controle de contratos;
- Geração de relatórios;
- Exportação de contratos e relatórios em PDF;
- Persistência dos dados utilizando arquivos JSON.

A aplicação foi desenvolvida utilizando Java e executada através de uma interface de terminal.

---

# 🚀 Atualização do Sistema (Versão 2.0 - Banco de Dados & GUI)

Originalmente desenvolvido com interface em terminal e persistência local em arquivos JSON, o sistema foi atualizado para uma arquitetura robusta em camadas, mantendo a retrocompatibilidade com os menus de console e adicionando:

1. **Persistência Relacional (MariaDB / MySQL):** Substituição dos arquivos JSON por um banco de dados relacional com integridade referencial (`FOREIGN KEY`, `CASCADE`, `RESTRICT`) e controle transacional.
2. **Padrão DAO (Data Access Object):** Centralização de todas as operações SQL (`INSERT`, `SELECT`, `UPDATE`, `DELETE`) nos pacotes `DAO` e `conexaoBD`, garantindo desacoplamento total entre interface e banco de dados.
3. **Interface Gráfica do Usuário (Java Swing):** Implementação de janelas desktop (`JFrame` e `JInternalFrame`) com navegação dinâmica via `CardLayout`, layouts responsivos com `MigLayout`, máscaras de entrada (`MaskFormatter`) e tabelas visuais (`JTable`).
4. **Polimorfismo e Fechamento Dinâmico:** Cálculo automático de diárias, seguros, taxa de jovem condutor, multas de atraso, combustível e devolução em outra cidade diretamente nas regras de negócio (`Model`), com exibição de resumo do contrato e emissão de PDF ao encerrar a locação.

---

# 🏗️ Arquitetura do Sistema

O projeto foi estruturado utilizando separação por responsabilidades, dividindo as classes em diferentes pacotes.

## Organização dos pacotes

```
src/

├── carros/
│   ├── Carro.java
│   ├── Marca.java
│   ├── Popular.java
│   ├── Sedan.java
│   └── Suv.java
│
├── clientes/
│   ├── Cliente.java
│   └── Cnh.java
│
├── conexãoBD
│   └── GestorDeConexao.java
│
├── DAO
│   ├── DAO.java
│   ├── DAOCarro.java
│   ├── DAOCliente.java
│   ├── DAOContrato.java
│   ├── DAOFuncionario.java
│   ├── DAOLocacao.java
│   └── DAOMarca.java
│
├── documentos/
│   ├── Contrato.java
│   ├── Impressao.java
│   ├── Relatorio.java
│   ├── RelatorioFinanceiro.java
│   ├── RelatorioFrota.java
│   └── RelatorioLocacao.java
│
├── exceptions/
│   ├── CNHVencidaException.java
│   ├── ConfigNaoEncotradaException.java
│   ├── TipoSeguroInvalidoException.java
│   └── VeiculoIndisponivelException.java
│
├── exportacao/
│   └── GerarPdf.java
│
├── funcionarios/
│   ├── Funcionario.java
│   └── Login.java
│
├── locacoes/
│   └── Locacao.java
│
├── (persistencia/
│   ├── Arquivos.java
│   ├── CarroAdapter.java
│   ├── DadosSistema.java
│   ├── LocalDateAdapter.java
│   └── Persistencia.java) -> RETIRADO
│
│
├── testes/
│   └── Teste.java
│
└── ui/
    ├── console
    ├   ├── Main.java
    ├   ├── MenuLogin.java
    ├   ├── MenuPrincipal.java
    ├   ├── MenuCliente.java
    ├   ├── MenuCarro.java
    ├   ├── MenuLocacao.java
    ├   ├── MenuFinalizarLocacao.java
    ├   ├── MenuHistorico.java
    ├   ├── MenuContrato.java
    ├   └── MenuRelatorios.java
    ├── tableModels
    ├   ├── CarroTableModel
    ├   ├── ClienteTableModel
    ├   └── LocacaoTableModel
    ├── TelaCarro
    ├── TelaCliente
    ├── TelaLocacao
    ├── TelaPrincipal
```

---

# 🔧 Descrição das Camadas

## 🚘 Camada de Modelo / Entidades (`Model`)
Contém as classes de domínio e todas as regras de negócio da locadora (cálculo polimórfico de tarifas, validação de CPF/e-mail/CNH, cálculo de validade por idade e simulação de devolução):
- `Carro` (abstrata), `Popular`, `Sedan`, `Suv` e `Marca`
- `Cliente` e `Cnh`
- `Funcionario` e `Login`
- `Locacao` e `Contrato`

## 🗄️ Camada de Persistência (`conexaoBD` & `DAO`)
- **`GestorDeConexao.java`:** Implementa o padrão *Singleton* para gerenciar a conexão JDBC com o MariaDB/MySQL a partir das credenciais externas.
- **Classes `DAO`:** Estendem a classe genérica `DAO<E>` e gerenciam o mapeamento objeto-relacional, `JOIN`s, `TableModel`s e transações de atualização simultânea entre `Locacao` e `Carro`.

## 🖥️ Camada de Visão (`ui` - Swing GUI & Console)
- **Interface Gráfica (Swing):** Utiliza `JDesktopPane` e `JInternalFrame` com `CardLayout` para alternar entre Menu, Cadastro/Edição e Listagem (`JTable`) dentro da mesma janela, validando campos e exibindo alertas via `JOptionPane`.
- **Interface de Terminal (Legado):** Mantida no pacote `ui` para execução alternativa via linha de comando.

## 📑 Camada de Documentos e Exportação
Utiliza a interface `Impressao` e a biblioteca **Apache PDFBox** (`GerarPdf.java`) para gerar contratos e relatórios em PDF.

---

# 📊 Diagrama de Classes

Diagrama principal do software:

![Diagrama Principal](img/diagramaPrincipal.png)

Diagrama da geração de documentos:

![Diagrama Documentos](img/diagramaGeracaoDocumentos.png)

---

# 🛢️ Configuração do Banco de Dados

## 1. Criação do Banco e Tabelas (SQL)
Execute o script abaixo no seu servidor **MariaDB** ou **MySQL** antes de iniciar a aplicação:

```sql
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
```

## 2. Arquivo de Configuração (`configs.txt`)
Certifique-se de que o arquivo `configs.txt` na raiz do projeto contenha 4 linhas na seguinte ordem (driver, URL, usuário e senha do banco):

```text
org.mariadb.jdbc.Driver
jdbc:mariadb://localhost:3306/sobomba?sslMode=disable
seu_usuario
sua_senha
```

---

# ▶️ Como Executar o Projeto

## Pré-requisitos
- **Java JDK 17** ou superior;
- Servidor **MariaDB** ou **MySQL** ativo;
- IDE compatível com Java (IntelliJ IDEA, Eclipse ou VS Code).

## Bibliotecas utilizadas (pasta `lib/`)
- **MariaDB Connector/J** (`mariadb-java-client`) — Conexão JDBC;
- **MigLayout** (`miglayout-swing`) — Gerenciamento de layout das telas;
- **Apache PDFBox** — Geração de contratos e relatórios em PDF;
- **Gson** — Suporte à versão legada em JSON.

## Compilação e Execução via Terminal

1. Acesse a pasta raiz do projeto:
```bash
cd Locadora
```

2. Compile todos os arquivos incluindo as bibliotecas da pasta `lib/`:
```bash
javac -cp "lib/*" -d bin src/**/*.java
```

3. Execute a aplicação:
- **Para iniciar a Interface Gráfica (Swing - Versão Atual):**
```bash
java -cp "bin;lib/*" ui.TelaPrincipal
```

- **Para iniciar a Interface de Console (Versão Legada):**
```bash
java -cp "bin;lib/*" ui.Main
```

> **Nota de Primeira Execução:** Caso o banco esteja vazio, a rotina inicial cria automaticamente as marcas padrão e um funcionário administrador (`Usuário: 12345` | `Senha: 12345678`).

---

# 🧪 Cenários de Teste Realizados

## Teste 1 - Cadastro e Persistência

### Objetivo

Verificar se os objetos criados são corretamente armazenados no arquivo JSON.

### Processo realizado

Foram cadastrados:

- Marca Renault;
- Veículo Renault Kwid;
- Cliente Amanda Silva;
- CNH do cliente;
- Funcionário;
- Login do funcionário;
- Locação;
- Contrato.

Resultado esperado:

Os dados devem ser salvos em:

```
dados/dadosSistema.json
```

Resultado:

✅ Dados persistidos corretamente.

---

# Teste 2 - Carregamento dos Dados

### Objetivo

Verificar se os dados salvos podem ser recuperados posteriormente.

Resultado:

```
Marcas: 1
Carros: 1
Clientes: 1
Funcionários: 1
Locações: 1
```

Resultado:

✅ Dados carregados corretamente.

---

# Teste 3 - Exibição dos Objetos

### Objetivo

Verificar os métodos `toString()` e recuperação das informações.

Foram exibidos:

- Cliente;
- CNH;
- Veículo;
- Funcionário.

Resultado:

✅ Informações apresentadas corretamente.

---

# Teste 4 - Geração de Contratos PDF

### Objetivo

Validar a criação automática de contratos.

Processo:

- Criada uma locação;
- Gerado contrato;
- Exportado para PDF.

Resultado:

✅ PDF criado corretamente.

---

# Teste 5 - Geração de Relatórios PDF

Foram testados:

## Relatório Financeiro

Verificação:

- Receita total;
- Quantidade de locações finalizadas;
- Média de valores.

Resultado:

✅ Funcionando.

---

## Relatório Frota

Verificação:

- Quantidade total de veículos;
- Veículos disponíveis;
- Veículos alugados;
- Categorias dos veículos.

Resultado:

✅ Funcionando.

---

## Relatório Locação

Verificação:

- Período informado;
- Clientes;
- Veículos;
- Seguro;
- Status da locação.

Resultado:

✅ Funcionando.

---

# 📚 Tecnologias Utilizadas

-  Linguagem: Java (JDK 17+)
-  Interface Gráfica: Java Swing (JFrame, JInternalFrame, CardLayout, JTable) & MigLayout
-  Banco de Dados: MariaDB / MySQL & JDBC
-  Padrões de Projeto: DAO (Data Access Object), Singleton e MVC / Camadas
-  Documentação & Exportação: Apache PDFBox & Gson
-  Versionamento: Git / GitHub


---

# 👩‍💻 Considerações Finais

A evolução do projeto consolidou a aplicação prática de Programação Orientada a Objetos (encapsulamento, herança, polimorfismo, abstração e interfaces) integrada à engenharia de software moderna, com persistência relacional, controle de integridade transacional, interface gráfica intuitiva e rigoroso desacoplamento entre camadas.