# Biblioteca Digital

Aplicação web para gestão de livros, desenvolvida em Angular no frontend e em Java com Spring Boot no backend. A ideia principal é permitir que o usuário visualize, cadastre, edite e exclua livros em uma interface simples, com os dados armazenados no MongoDB Atlas.

## Como o projeto funciona

O fluxo da aplicação é o seguinte:

1. O usuário acessa a interface em Angular.
2. A tela de livros consome a API REST do backend.
3. O backend Spring Boot recebe as requisições HTTP e executa a lógica de negócio.
4. Os dados são persistidos no MongoDB Atlas.
5. A resposta volta para o frontend e a interface é atualizada.

Em resumo:

- Frontend: Angular
- Backend: Java + Spring Boot
- Banco: MongoDB
- Comunicação: REST API

## Funcionalidades

A aplicação permite realizar as operações básicas de um catálogo de livros:

- Listar todos os livros
- Buscar livro por ID
- Cadastrar novo livro
- Atualizar informações do livro
- Excluir livro

## Tecnologias utilizadas

### Frontend

- Angular 22.1.7
- TypeScript
- HTML
- CSS
- Angular Router

### Backend

- Java 21
- Spring Boot 4.1.1
- Maven
- Spring Web MVC
- Spring Data MongoDB

### Banco de dados

- MongoDB Atlas

## Estrutura do projeto

```text
biblioteca-digital/
├── README.md
├── backend/
│   └── biblioteca-digital-api/
│       └── src/
│           ├── main/java/
│           └── test/java/
├── frontend/
│   └── biblioteca-digital/
│       ├── src/
│       ├── package.json
│       └── angular.json
├── mongo/
│   └── consultas.js
└── docs/
    └── images/
```

## Fluxo de execução do sistema

### 1) Configurar o MongoDB Atlas

A API conecta ao cluster MongoDB Atlas usando a URI fornecida em `MONGODB_URI` e o banco definido em `MONGODB_DATABASE` (padrão: `biblioteca-digital`). A URI é obrigatória: sem ela, o backend não usa silenciosamente uma instância local. Obtenha a URI em **MongoDB Atlas → Connect → Drivers**. Ela contém credenciais de acesso; não a compartilhe nem a inclua em arquivos versionados.

No Atlas, confirme que o usuário de banco tem permissão sobre o banco e que o endereço de saída da máquina que executa a API está permitido na lista de acesso de rede. Use a URI `mongodb+srv://` copiada das configurações de conexão do cluster.

`MONGODB_URI` deve conter o endpoint e a autenticação fornecidos pelo Atlas. `MONGODB_DATABASE` seleciona o banco usado pela API. As variáveis são definidas no mesmo terminal que iniciará o backend. Arquivos `.env` e variantes são ignorados pelo Git, mas a aplicação não os carrega automaticamente.

A API utiliza as coleções `livros` e `autores`. A conexão ao Atlas não copia dados de outra instância; os documentos já existentes no Atlas permanecem no banco selecionado.

### 2) Inicializar o backend

Abra um primeiro terminal na raiz do projeto. Quando solicitado, cole a URI completa obtida em **MongoDB Atlas → Connect → Drivers**. As variáveis ficam disponíveis para a API nessa sessão do PowerShell.

```powershell
cd "backend\biblioteca-digital-api"
$env:MONGODB_URI = Read-Host "Cole a URI completa do MongoDB Atlas"
$env:MONGODB_DATABASE = "biblioteca-digital"
.\mvnw.cmd spring-boot:run
```

A API ficará disponível em:

```text
http://localhost:8080
```

### 3) Inicializar o frontend

Abra um segundo terminal na raiz do projeto e execute:

```powershell
cd "frontend\biblioteca-digital"
npm.cmd install
npm.cmd start
```

O comando `npm.cmd` evita o bloqueio de execução do arquivo `npm.ps1` no PowerShell deste ambiente Windows.

O Angular iniciará a aplicação em:

```text
http://localhost:4200
```

## Endpoints da API

A API REST expõe os endpoints relacionados a livros:

- `GET /livros` → lista todos os livros
- `GET /livros/{id}` → busca um livro por ID
- `POST /livros` → cadastra um novo livro
- `PUT /livros/{id}` → atualiza um livro
- `DELETE /livros/{id}` → remove um livro

Esses endpoints são consumidos pela interface Angular, permitindo o gerenciamento completo do catálogo.

## Como a aplicação se comunica

A interface Angular envia requisições HTTP para a API Spring Boot. A API, por sua vez, acessa o MongoDB e devolve os dados para a tela.

A comunicação segue o padrão:

```text
Angular -> API REST -> MongoDB
```

## Como conectar ao MongoDB Atlas

### Passo 1 — Acessar o MongoDB Atlas

1. Entre em https://cloud.mongodb.com/.
2. Acesse o projeto e selecione o cluster.
3. Clique em **Connect**.
4. Escolha a opção de conexão pelo **MongoDB Shell**.
5. Copie o comando apresentado pelo Atlas.

### Passo 2 — Executar o comando

No terminal, execute o comando copiado. O exemplo abaixo usa valores genéricos:

```powershell
mongosh "mongodb+srv://SEU_CLUSTER.mongodb.net/" --apiVersion 1 --username SEU_USUARIO
```

- Substitua `SEU_CLUSTER` pelo endereço do cluster.
- Substitua `SEU_USUARIO` pelo usuário do banco de dados.
- Quando aplicável, o `mongosh` solicitará a senha durante a conexão.
- O usuário e a senha são credenciais do banco de dados e podem ser diferentes dos dados de acesso à conta MongoDB Atlas.

Não coloque senhas ou credenciais reais neste README nem em comandos compartilhados.

### Passo 3 — Selecionar o banco

Após conectar, selecione o banco usado pela aplicação e confira o nome:

```javascript
use('biblioteca-digital');

db.getName();
```

O comando `db.getName()` confirma qual banco está selecionado.

### Passo 4 — Consultar os dados

```javascript
show collections

db.livros.find()

db.autores.find()
```

`show collections` lista as coleções do banco; `find()` consulta os documentos de cada coleção.

> **Atenção:** A aplicação utiliza o banco `biblioteca-digital`. O script `mongo/consultas.js` utiliza o banco `biblioteca_digital`. São bancos diferentes. Para executar o script da entrega NoSQL, selecione o banco com underline:
>
> ```javascript
> use('biblioteca_digital');
> ```

## Entrega NoSQL (MongoDB)

A entrega NoSQL utiliza as entidades `Livro` e `Autor` e contém exemplos de consultas para execução com `mongosh`. O script seleciona `biblioteca_digital`, enquanto a API usa `biblioteca-digital`; são bancos distintos.

O arquivo [`mongo/consultas.js`](mongo/consultas.js) reúne consultas com operações como:

- `insertOne`
- `insertMany`
- `find`
- `updateOne`
- `deleteOne`
- operadores como `$eq`, `$ne`, `$gt`, `$gte`, `$lt`, `$lte`, `$in`, `$nin`, `$or`, `$and` e `$exists`

### Executar as consultas MongoDB

Com o `mongosh` instalado, conecte ao cluster Atlas usando uma URI mantida em variável de ambiente. Atenção: o script contém inserções, atualizações e exclusão de dados de demonstração e seleciona `biblioteca_digital`; revise o alvo antes de executá-lo. Ele não deve ser usado para migrar nem para acessar os documentos existentes da API em `biblioteca-digital`.

```powershell
mongosh $env:MONGODB_URI ".\mongo\consultas.js"
```

## Screenshots

### Antes e depois: adicionar livro

<div align="center">
  <table>
    <tr>
      <td align="center">
        <img src="docs/images/tela-inicial.png" alt="Acervo antes de adicionar o livro 1984, com dois livros cadastrados" width="420">
        <br>
        <sub>Antes: dois livros no acervo</sub>
      </td>
      <td align="center">
        <img src="docs/images/lista-livros.png" alt="Acervo depois de adicionar o livro 1984, agora com três livros cadastrados" width="420">
        <br>
        <sub>Depois: livro 1984 adicionado ao acervo</sub>
      </td>
    </tr>
  </table>
</div>

### Cadastro de livro

<div align="center">
  <img src="docs/images/cadastro-livro.png" alt="Formulário de cadastro preenchido com os dados do livro 1984" width="420">
</div>

### Dados no MongoDB

<div align="center">
  <img src="docs/images/mongo-atlas.png" alt="Coleção de livros no MongoDB Atlas" width="420">
</div>

## Observações finais

Este projeto foi desenvolvido como uma aplicação de gerenciamento de acervo bibliográfico e serve como exemplo de integração entre:

- frontend moderno em Angular
- backend em Java com Spring Boot
- banco NoSQL em MongoDB
- comunicação via API REST
