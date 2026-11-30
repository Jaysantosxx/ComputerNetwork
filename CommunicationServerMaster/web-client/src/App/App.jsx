import { useState, useEffect } from 'react';
import Login from '../Login/Login';
import Register from '../Register/Register';
import Lobby from '../Lobby/Lobby';
import ChatRoom from '../ChatRoom/ChatRoom';
import Update from '../Update/Update';
import styles from './App.module.css';

function App() {
  const [ws, setWs] = useState(null);
  const [isLoggedIn, setIsLoggedIn] = useState(false);
  const [currentRoom, setCurrentRoom] = useState(null);
  const [messages, setMessages] = useState([]);
  const [username, setUsername] = useState(''); 
  const [showRegister, setShowRegister] = useState(false);

  useEffect(() => {
    const websocket = new WebSocket('wss://localhost:8080');

    websocket.onopen = () => {
      console.log('Conectado ao servidor WSS');
      setMessages((prev) => addUniqueMessage(prev, 'Conexão estabelecida'));
    };

    websocket.onmessage = (event) => {
      const message = event.data;
      setMessages((prev) => addUniqueMessage(prev, message));
      if (message.startsWith('Login bem-sucedido')) {
        const usernameMatch = message.match(/Bem-vindo, (.+)$/);
        if (usernameMatch) {
          setUsername(usernameMatch[1]); // Extrai o username
        }
        setIsLoggedIn(true);
        setCurrentRoom(null);
        setMessages([]);
        websocket.send('LIST_ROOMS');
      } else if (message === 'LOGOUT_SUCCESS') {
        setIsLoggedIn(false);
        setCurrentRoom(null);
        setUsername(''); // Reseta o username ao logout
        setMessages([]);
      } else if (message.startsWith('Entrou na sala:')) {
        const roomName = message.split('Entrou na sala: ')[1];
        setCurrentRoom(roomName);
        setMessages([]);
      } else if (message.startsWith('Entrou na sala privada com')) {
        const username = message.split('Entrou na sala privada com ')[1];
        setCurrentRoom(`@${username}`);
        setMessages([]);
      } else if (message.startsWith('Você voltou ao lobby')) {
        setCurrentRoom(null);
        setMessages([]);
        websocket.send('LIST_ROOMS');
      } else if (message === 'ACCOUNT_DELETED') {
        setIsLoggedIn(false);
        setCurrentRoom(null);
        setUsername(''); // Reseta o username ao deletar conta
        setMessages([]);
      }
    };

    websocket.onerror = (error) => {
      console.error('Erro no WebSocket:', error);
      setMessages((prev) => addUniqueMessage(prev, 'Erro: Conexão falhou'));
    };

    websocket.onclose = (event) => {
      console.log('Conexão WSS fechada:', event.code, event.reason);
      setMessages((prev) => addUniqueMessage(prev, `Conexão fechada: ${event.reason || 'Motivo desconhecido'}`));
    };

    setWs(websocket);

    return () => {
      if (websocket.readyState === WebSocket.OPEN) {
        websocket.close();
      }
    };
  }, []);

  const sendCommand = (command) => {
    if (ws && ws.readyState === WebSocket.OPEN) {
      ws.send(command);
    } else {
      setMessages((prev) => addUniqueMessage(prev, 'Erro: Não conectado ao servidor'));
    }
  };

  const addUniqueMessage = (prevMessages, newMessage) => {
    if (prevMessages.includes(newMessage)) {
      return prevMessages;
    }
    return [...prevMessages, newMessage];
  };

  return (
    <div className={styles.app}>
        <h1 className={styles.title}>Chat Web</h1>
        {isLoggedIn ? (
            currentRoom ? (
                <ChatRoom sendCommand={sendCommand} messages={messages} roomName={currentRoom} />
            ) : (
              <Lobby 
              sendCommand={sendCommand} 
              messages={messages} 
              username={username}
              setMessages={setMessages} 
            />
            )
        ) : showRegister ? (
            <Register 
                sendCommand={sendCommand} 
                messages={messages}
                switchToLogin={() => setShowRegister(false)}
            />
        ) : (
            <Login 
                sendCommand={sendCommand} 
                messages={messages}
                switchToRegister={() => setShowRegister(true)}
            />
        )}
    </div>
);
}

export default App;