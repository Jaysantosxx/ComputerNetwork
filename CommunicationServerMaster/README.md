# Chat Server - README

Bem-vindo ao **Chat Server**, um servidor de chat básico em Java com persistência em PostgreSQL usando Hibernate. Este guia explica como configurar o ambiente para rodar o projeto.

## Pré-requisitos

Certifique-se de ter as seguintes ferramentas instaladas:

- **Java 17** - [Download JDK](https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html)
- **Maven 3.8.x** (ou superior) - [Download Maven](https://maven.apache.org/download.cgi)
- **Docker** (com Docker Compose) - [Download Docker](https://docs.docker.com/get-docker/)
- **Node.js 18+** (com npm) - [Download Node.js](https://nodejs.org/en/download/)
- Um terminal (Bash, PowerShell ou do seu IDE).

## Configuração do Ambiente

Siga os passos abaixo para configurar e executar o projeto.

### 1. Clone o Repositório

Clone o projeto do repositório (substitua a URL pelo link correto, se aplicável):

```bash
git clone https://github.com/seu-usuario/chat-server.git
cd chat-server
```

### 2. Verifique as Ferramentas

- **Java:**
  ```bash
  java -version
  ```
  Deve mostrar algo como `java version "17.0.x"`.

- **Maven:**
  ```bash
  mvn -version
  ```
  Deve mostrar a versão do Maven (ex.: `Apache Maven 3.8.6`).

- **Docker:**
  ```bash
  docker --version
  ```
  Confirme que o Docker está instalado.

- **Node.js:**
  ```bash
  node --version
  ```
  Deve mostrar algo como `v18.x.x`.

- **npm:**
  ```bash
  npm --version
  ```
  Confirme que o npm está instalado (ex.: `9.x.x`).


### 3. Configure as Variáveis de Ambiente

1. O projeto inclui um arquivo `.env.example` com variáveis padrão.
2. Crie um arquivo `.env` baseado nele:
   ```bash
   cp .env.example .env
   ```
3. Abra o `.env` e ajuste os valores, se necessário (os padrões geralmente funcionam localmente):
   ```
   DB_NAME=chatdb
   DB_USER=chatuser
   DB_PASSWORD=chatpass123
   DB_PORT=5432
   DB_URL=jdbc:postgresql://localhost:5432/chatdb
   DB_DRIVER=org.postgresql.Driver
   ```

### 4. Inicie o Banco de Dados com Docker

O projeto usa um container PostgreSQL definido no `docker-compose.yml`.

1. Inicie o container:
   ```bash
   docker-compose up -d
   ```
    - `-d` roda em segundo plano.

2. Verifique se está ativo:
   ```bash
   docker ps
   ```
    - Deve listar o container `chat-postgres`.

### 5. Configure e Execute o Servidor

1. No diretório raiz do projeto (`chat-server`), instale as dependências:
   ```bash
   mvn clean install
   ```

---

### 2. Execute o Servidor

**Observação**: No Windows, pode ocorrer falha ao executar os comandos no PowerShell devido a problemas de parsing de argumentos. Nesse caso, use o Prompt de Comando (CMD). No Linux, os comandos funcionam normalmente no terminal.

**Comando**:
- No Linux ou Windows (via CMD):
  ```bash
  mvn clean compile exec:java -Dexec.mainClass=org.chat.server.ChatServer
  ```
- Alternativa (se preferir usar aspas, compatível com alguns ambientes):
  ```bash
  mvn compile exec:java -Dexec.mainClass="org.chat.server.ChatServer"
  ```

**Firewall**:
- Certifique-se de que a porta **12345** (não 1234) está liberada no firewall do Windows ou Linux para permitir conexões TCP com TLS/SSL.
    - No Windows:
        1. Abra o "Firewall do Windows com Segurança Avançada" (`wf.msc`).
        2. Crie uma regra de entrada para a porta 12345 (TCP).
    - No Linux:
      ```bash
      sudo ufw allow 12345/tcp
      ```

### 3. Saída Esperada

Ao executar o servidor, você deve ver a seguinte saída:

```
Conexão com o banco de dados estabelecida com sucesso!
Keystore carregado com sucesso.
KeyManagerFactory inicializado com sucesso.
SSLContext inicializado com sucesso.
Servidor de chat iniciado na porta 12345 com TLS/SSL...
Protocolo SSL/TLS: TLSv1.3
Cipher Suite: TLS_AES_256_GCM_SHA384
Novo cliente conectado: /127.0.0.1
Novo cliente conectado: /0:0:0:0:0:0:0:1
[Hibernate Connection Pool Validation Thread] DEBUG - Connection pool now considered primed; min-size will be maintained
```

**Nota**: Após iniciar o servidor, você pode se conectar de duas formas:
- Via **cliente terminal** (TCP socket puro) - veja o tópico 6.
- Via **cliente web** (WebSocket) usando:
    1. **Módulo Node.js** como intermediário (tópico 7).
    2. **Interface web** React (tópico 8).

---

### 6. Configure e Execute o Cliente Terminal

1. Certifique-se de que o servidor está rodando (veja tópico 2).
2. No mesmo diretório (`chat-server`), execute o cliente:

**Comando**:
- No Linux ou Windows (via CMD):
  ```bash
  mvn clean compile exec:java -Dexec.mainClass=org.chat.client.ChatClient
  ```
- Alternativa (se preferir usar aspas, compatível com alguns ambientes):
  ```bash
  mvn compile exec:java -Dexec.mainClass="org.chat.client.ChatClient"
  ```

**Observação**: No Windows, execute o comando no Prompt de Comando (CMD) para evitar problemas de parsing no PowerShell. Abra o CMD, navegue até o diretório do projeto (`cd C:\caminho\para\chat-server`), e execute o comando acima.

3. **Saída Esperada**:

```
Truststore carregado com sucesso.
TrustManagerFactory inicializado com sucesso.
SSLContext inicializado com sucesso.
Conectado ao servidor com TLS/SSL.
Protocolo SSL/TLS: TLSv1.3
Cipher Suite: TLS_AES_256_GCM_SHA384
Interface gráfica iniciada com sucesso.
Comandos disponíveis:
  - CREATE_ROOM <nome> <private>true/false
  - JOIN_ROOM <nome>
  - SEND_MESSAGE <room_name> <mensagem>
```

### 7. Configure e Execute o Módulo Node.js

O módulo Node.js atua como ponte para o cliente web e está em um diretório separado (ex.: `node-module`).

1. Navegue até o diretório do módulo Node.js:
   ```bash
   cd node-module
   ```

2. Instale as dependências pela primeira vez:
   ```bash
   npm install
   ```
    - Isso instala bibliotecas como `ws` e `net`, definidas no `package.json`.

3. Execute o módulo:
   ```bash
   node server.js
   ```

4. **Saída esperada:**
   ```
   Servidor WSS rodando na porta 8080
   Conectado ao servidor Java via TLS
   Protocolo TLS: TLSv1.3
   Cipher Suite: TLS_AES_256_GCM_SHA384
   Aguardando conexões de clientes web...
   ```

    - O módulo está ativo, conectado ao servidor Java e pronto para clientes web.
    -
### 8. Configure o Certificado no Firefox

Para garantir a comunicação segura com o servidor WebSocket (WSS), é necessário importar o certificado de autoridade (CA) localizado em `node-module/certs/ca.crt` no Firefox. Siga os passos abaixo:

1. **Abra o Firefox**:
    - Certifique-se de que o Firefox está instalado e atualizado.

2. **Acesse as Configurações de Certificados**:
    - No Firefox, clique no menu (três linhas no canto superior direito) e selecione **Configurações**.
    - Vá para **Privacidade e Segurança**.
    - Role até a seção **Certificados** e clique em **Ver Certificados**.

3. **Importe o Certificado**:
    - Na janela **Gerenciador de Certificados**, clique na aba **Autoridades**.
    - Clique em **Importar** e navegue até o diretório `node-module/certs/`.
    - Selecione o arquivo `ca.crt` e clique em **Abrir**.
    - Na janela que aparecer, marque a opção **Confiar neste CA para identificar websites** e clique em **OK**.

4. **Verifique a Importação**:
    - O certificado deve aparecer na lista de autoridades com o nome definido no `ca.crt`.
    - Feche o Gerenciador de Certificados.

5. **Nota**:
    - Este passo é necessário apenas uma vez por instalação do Firefox ou se o certificado `ca.crt` for alterado.
    - O certificado permite que o Firefox confie na conexão TLS/SSL estabelecida com o servidor WebSocket.

### 9. Execute o Cliente Web

1. Em um novo terminal, navegue até o diretório do cliente web:
   ```bash
   cd web-client
   ```

2. Instale as dependências (apenas na primeira execução):
   ```bash
   npm install
   ```

3. Inicie o servidor de desenvolvimento:
   ```bash
   npm run dev
   ```

4. Acesse no navegador:
   ```
   http://localhost:5173
   ```

### 10. Pare o Ambiente

- Para parar o container:
  ```bash
  docker-compose down
  ```
- Para remover os dados persistidos (opcional):
  ```bash
  docker-compose down -v
  ```

## Comandos Disponíveis

Os comandos abaixo podem ser usados no cliente terminal para interagir com o servidor. Eles são processados pelo servidor e permitem registro, autenticação, gerenciamento de salas e envio de mensagens.

| Comando                  | Descrição                                                                 | Sintaxe                                             | Exemplo                          |
|--------------------------|---------------------------------------------------------------------------|----------------------------------------------------|----------------------------------|
| `REGISTER`              | Registra um novo usuário no sistema com nome, email e senha.             | `REGISTER <username> <email> <password>`          | `REGISTER felipezk felipe@example.com senha123` |
| `LOGIN`                 | Autentica um usuário existente usando email e senha.                    | `LOGIN <email> <password>`                        | `LOGIN felipe@example.com senha123` |
| `UPDATE_USER`           | Atualiza os dados (email, username, senha) do usuário autenticado.      | `UPDATE_USER <email> <username> <password>`       | `UPDATE_USER newemail@example.com felipe2 nova123` |
| `CREATE_ROOM`           | Cria uma sala pública ou privada. Use `@<username>` para privada.       | `CREATE_ROOM <nome> (pública) ou @<username> (privada)` | `CREATE_ROOM sala1` ou `CREATE_ROOM @marinaxp` |
| `JOIN_ROOM`             | Entra em uma sala pública existente pelo nome, exibindo seu histórico.  | `JOIN_ROOM <nome>`                                | `JOIN_ROOM sala1`               |
| `JOIN_PRIVATE_ROOM`     | Entra em uma sala privada existente com outro usuário, exibindo histórico. | `JOIN_PRIVATE_ROOM @<username>`                | `JOIN_PRIVATE_ROOM @marinaxp`   |
| `SEND_MESSAGE`          | Envia uma mensagem para uma sala pública ou privada, mesmo estando fora dela. | `SEND_MESSAGE <room_name> <mensagem>` ou `SEND_MESSAGE @<username> <mensagem>` | `SEND_MESSAGE sala1 Olá!` ou `SEND_MESSAGE @marinaxp Oi!` |
| `BACK_LOBBY`           | Sai da sala atual, retorna ao lobby e exibe a lista de salas novamente. | `BACK_LOBBY`                                      | `BACK_LOBBY`                   |
| `LIST_ROOMS`            | Lista salas públicas e privadas do usuário e públicas disponíveis.      | `LIST_ROOMS`                                      | `LIST_ROOMS`                   |
| `DELETE_ROOM`           | Exclui uma sala pública (se criador) ou privada (qualquer participante).| `DELETE_ROOM <nome> (pública) ou @<username> (privada)` | `DELETE_ROOM sala1` ou `DELETE_ROOM @marinaxp` |
| `LOGOUT`               | Desconecta o usuário autenticado e encerra a sessão.                    | `LOGOUT`                                          | `LOGOUT`                       |
| `DELETE_USER`           | Exclui a conta do usuário autenticado após verificar email e senha.     | `DELETE_USER <email> <password>`                  | `DELETE_USER felipe@example.com senha123` |

### Exemplo de Fluxo Completo
```
REGISTER carolzk carol@example.com senha123
> Registro bem-sucedido! Faça login.
LOGIN carol@example.com senha123
> Login bem-sucedido! Bem-vindo, carolzk
CREATE_ROOM @felipezk
> Sala privada com felipezk criada!
LIST_ROOMS
> === Suas Salas ===
> --- Salas Públicas ---
> Nenhuma sala pública participando
> --- Salas Privadas ---
> • @felipezk
> === Salas Públicas Disponíveis ===
> • sala1
SEND_MESSAGE @felipezk Olá, Felipe!
> [2025-04-05 09:00:00] carolzk: Olá, Felipe!
JOIN_PRIVATE_ROOM @felipezk
> Entrou na sala privada com felipezk
> === Histórico da Sala ===
> [09:00:00] carolzk: Olá, Felipe!
BACK_LOBBY
> Você voltou ao lobby
> === Suas Salas ===
> --- Salas Públicas ---
> Nenhuma sala pública participando
> --- Salas Privadas ---
> • @felipezk
> === Salas Públicas Disponíveis ===
> • sala1
SEND_MESSAGE @felipezk Oi de novo!
> [2025-04-05 09:05:00] carolzk: Oi de novo!
DELETE_ROOM @felipezk
> Sala privada com felipezk excluída com sucesso
LOGOUT
> LOGOUT_SUCCESS
```

---

### Notas
- **Autenticação**: Todos os comandos, exceto `REGISTER` e `LOGIN`, requerem que o usuário esteja autenticado.
- **Salas Privadas**: São identificadas pelo nome do outro usuário (com `@`) ao listar ou interagir, já que não possuem nome próprio.
- **SEND_MESSAGE**: Funciona independentemente de o usuário estar dentro da sala, permitindo envio de mensagens diretamente do lobby.
- **BACK_LOBBY**: Sempre retorna ao lobby e atualiza a lista de salas, mesmo que o usuário já esteja no lobby (neste caso, apenas exibe a lista novamente).
- **Erros**: Se um comando falhar (ex.: usuário já existe, sala não encontrada), o cliente recebe uma mensagem como `ERRO: <mensagem>`.