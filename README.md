<div align="center">

# Secure Multi-Client Messaging

**Comunicação em tempo real criptografada de ponta a ponta com TLSv1.3, Java Sockets, Node.js Bridge, React e PostgreSQL.**

[![Java](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html)
[![Hibernate](https://img.shields.io/badge/Hibernate-ORM-59666C?style=for-the-badge&logo=hibernate&logoColor=white)](https://hibernate.org/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Docker-316192?style=for-the-badge&logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![Node.js](https://img.shields.io/badge/Node.js-18%2B-339933?style=for-the-badge&logo=nodedotjs&logoColor=white)](https://nodejs.org/)
[![React](https://img.shields.io/badge/React-Web%20Client-61DAFB?style=for-the-badge&logo=react&logoColor=black)](https://react.dev/)
[![Security](https://img.shields.io/badge/Security-TLSv1.3%20%2F%20WSS-success?style=for-the-badge&logo=letsencrypt&logoColor=white)](#-arquitetura--fluxo-de-comunicação)

<br/>

> *"Um ecossistema completo de mensageria: do socket TCP puro no terminal até uma interface web moderna conectada via WebSockets seguros."*

</div>

---

## Visão Geral

O **Chat Server** é um servidor de mensagens robusto desenvolvido em **Java 17** com persistência relacional via **Hibernate + PostgreSQL**. Projetado com foco em segurança e flexibilidade, toda a comunicação ocorre sobre canais criptografados (**TLSv1.3** / `TLS_AES_256_GCM_SHA384`), suportando múltiplos clientes simultaneamente:

🖥️ **Cliente Terminal (CLI / GUI Java):** Conexão direta via TCP Sockets com SSL/TLS.

🌐 **Cliente Web (React):** Conexão moderna via WebSocket Seguro (**WSS**), intermediada por uma ponte em **Node.js**.

---

## Arquitetura & Fluxo de Comunicação

O sistema opera em camadas desacopladas, permitindo que diferentes interfaces consumam o mesmo núcleo de regras de negócio e persistência:

<img width="1039" height="300" alt="chtas" src="https://github.com/user-attachments/assets/845c2bc3-38a3-475c-b81b-0d2a4c1bae88" />

---

## Pré-requisitos

Antes de começar, certifique-se de ter instalado e verificado no seu terminal:

| Ferramenta | Versão Mínima | Comando de Verificação | Link Oficial |
| :--- | :---: | :--- | :--- |
| **Java JDK** | `17+` | `java -version` | [Download JDK 17](https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html) |
| **Apache Maven** | `3.8.x+` | `mvn -version` | [Download Maven](https://maven.apache.org/download.cgi) |
| **Docker & Compose** | Recente | `docker --version` | [Download Docker](https://docs.docker.com/get-docker/) |
| **Node.js & npm** | `18+` / `9+` | `node -v && npm -v` | [Download Node.js](https://nodejs.org/en/download/) |

---

## Guia de Instalação e Execução

### 1️- Clonar o Repositório & Variáveis de Ambiente

```bash
git clone https://github.com/seu-usuario/chat-server.git
cd chat-server

# Crie o arquivo .env a partir do exemplo
cp .env.example .env
```

Verifique se o `.env` contém as credenciais padrão para o banco de dados local:
```env
DB_NAME=chatdb
DB_USER=chatuser
DB_PASSWORD=chatpass123
DB_PORT=5432
DB_URL=jdbc:postgresql://localhost:5432/chatdb
DB_DRIVER=org.postgresql.Driver
```

### 2️- Subir o Banco de Dados (PostgreSQL via Docker)

Inicie o container em segundo plano e confirme sua execução:
```bash
docker-compose up -d
docker ps
```
> *Você deverá visualizar o container **`chat-postgres`** ativo na porta `5432`.*

### 3- Compilar e Iniciar o Servidor Java (Porta `12345`)

> ⚠️ **Nota para usuários Windows:** Recomenda-se utilizar o **Prompt de Comando (CMD)** em vez do PowerShell para evitar problemas de interpretação nos argumentos `-Dexec.mainClass`.

1. Instale as dependências e compile o projeto:
   ```bash
   mvn clean install
   ```
2. Inicie o servidor:
   ```bash
   mvn clean compile exec:java -Dexec.mainClass=org.chat.server.ChatServer
   ```
   *(Alternativa com aspas: `mvn compile exec:java -Dexec.mainClass="org.chat.server.ChatServer"`)*

** Liberação de Firewall (Porta TCP `12345`):**
* **Linux (UFW):** `sudo ufw allow 12345/tcp`
* **Windows:** Abra o *Firewall do Windows com Segurança Avançada* (`wf.msc`) e crie uma regra de entrada TCP para a porta `12345`.

** Saída esperada no console:**
```text
Conexão com o banco de dados estabelecida com sucesso!
Keystore carregado com sucesso.
KeyManagerFactory inicializado com sucesso.
SSLContext inicializado com sucesso.
Servidor de chat iniciado na porta 12345 com TLS/SSL...
Protocolo SSL/TLS: TLSv1.3
Cipher Suite: TLS_AES_256_GCM_SHA384
```

---

## Conectando os Clientes

Com o servidor Java rodando, você pode conectar-se pelo **Terminal** ou pelo **Navegador**.

### Opção A: Cliente Terminal (TCP Socket Direto)

Em um novo terminal na raiz do projeto (`chat-server`), execute:
```bash
mvn clean compile exec:java -Dexec.mainClass=org.chat.client.ChatClient
```

** Saída esperada:**
```text
Truststore carregado com sucesso.
TrustManagerFactory inicializado com sucesso.
SSLContext inicializado com sucesso.
Conectado ao servidor com TLS/SSL.
Protocolo SSL/TLS: TLSv1.3
Cipher Suite: TLS_AES_256_GCM_SHA384
Interface gráfica iniciada com sucesso.
```

---

### Opção B: Cliente Web (Ponte Node.js + React)

Para usar a interface web, siga os 3 passos abaixo:

#### Passo 1: Iniciar a Ponte WebSocket (Node.js)
```bash
cd node-module
npm install
node server.js
```
> **Saída esperada:** `Servidor WSS rodando na porta 8080` e `Conectado ao servidor Java via TLS`.

#### Passo 2: Importar o Certificado CA no Firefox
Para que o navegador confie na conexão segura local (`WSS`), importe a Autoridade Certificadora uma única vez:
1. Abra o **Firefox** e acesse **Configurações** ➔ **Privacidade e Segurança**.
2. Role até **Certificados** e clique em **Ver Certificados...**
3. Na aba **Autoridades**, clique em **Importar...** e selecione `node-module/certs/ca.crt`.
4. Marque **"Confiar neste CA para identificar websites"** e clique em **OK**.

#### Passo 3: Iniciar o Front-end React
Em outro terminal:
```bash
cd web-client
npm install
npm run dev
```
Acesse no navegador: **[http://localhost:5173](http://localhost:5173)**

---

## Manual de Comandos (Protocolo do Chat)

Os comandos abaixo controlam todas as ações no servidor. Exceto `REGISTER` e `LOGIN`, **todos exigem autenticação prévia**.

### Gestão de Conta e Sessão

| Comando | Descrição | Sintaxe | Exemplo |
| :--- | :--- | :--- | :--- |
| **`REGISTER`** | Cria uma nova conta de usuário | `REGISTER <user> <email> <senha>` | `REGISTER felipezk felipe@example.com senha123` |
| **`LOGIN`** | Autentica o usuário no servidor | `LOGIN <email> <senha>` | `LOGIN felipe@example.com senha123` |
| **`UPDATE_USER`** | Atualiza e-mail, username e senha | `UPDATE_USER <email> <user> <senha>` | `UPDATE_USER novo@example.com felipe2 nova123` |
| **`LOGOUT`** | Encerra a sessão atual | `LOGOUT` | `LOGOUT` |
| **`DELETE_USER`** | Exclui permanentemente a conta | `DELETE_USER <email> <senha>` | `DELETE_USER felipe@example.com senha123` |

### 🏠 Salas e Mensagens

| Comando | Descrição | Sintaxe | Exemplo |
| :--- | :--- | :--- | :--- |
| **`CREATE_ROOM`** | Cria sala pública ou privada (`@user`) | `CREATE_ROOM <nome \| @user>` | `CREATE_ROOM geral` ou `CREATE_ROOM @marinaxp` |
| **`LIST_ROOMS`** | Lista suas salas e salas públicas abertas | `LIST_ROOMS` | `LIST_ROOMS` |
| **`JOIN_ROOM`** | Entra em sala pública e exibe histórico | `JOIN_ROOM <nome>` | `JOIN_ROOM geral` |
| **`JOIN_PRIVATE_ROOM`** | Entra em chat privado e exibe histórico | `JOIN_PRIVATE_ROOM @<user>` | `JOIN_PRIVATE_ROOM @marinaxp` |
| **`SEND_MESSAGE`** | Envia mensagem (mesmo estando no lobby) | `SEND_MESSAGE <sala \| @user> <msg>` | `SEND_MESSAGE @marinaxp Olá, tudo bem?` |
| **`BACK_LOBBY`** | Sai da sala atual e atualiza o lobby | `BACK_LOBBY` | `BACK_LOBBY` |
| **`DELETE_ROOM`** | Apaga sala pública (criador) ou privada | `DELETE_ROOM <sala \| @user>` | `DELETE_ROOM geral` |

---

### Exemplo de Sessão Completa

```text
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

DELETE_ROOM @felipezk
> Sala privada com felipezk excluída com sucesso

LOGOUT
> LOGOUT_SUCCESS
```

###  Notas Importantes
* **Salas Privadas:** Não possuem nome próprio; são sempre referenciadas pelo `@username` do destinatário.
* **Mensagens Rápidas:** O comando `SEND_MESSAGE` permite enviar mensagens para qualquer sala ou usuário diretamente do lobby, sem precisar entrar na sala antes.
* **Tratamento de Erros:** Falhas de validação ou permissão retornam mensagens padronizadas no formato `ERRO: <descrição>`.

---

## Encerrando o Ambiente

Para desligar os serviços do banco de dados ao finalizar os testes:

```bash
# Parar os containers mantendo os dados salvos
docker-compose down

# Parar os containers e apagar todo o banco de dados (reset completo)
docker-compose down -v
```

---
<div align="center">
  Desenvolvido com direitos autorais e boas práticas de engenharia de software por <a href="https://github.com/Jaysantosxx">Jaysantosxx</a>.
</div>
