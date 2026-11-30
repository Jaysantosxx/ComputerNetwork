import { useState, useEffect } from 'react';
import styles from './Lobby.module.css';
import { FaHome, FaLock, FaGlobe } from 'react-icons/fa';
import Update from '../Update/Update';

function Lobby({ sendCommand, messages, username, setMessages }) {
  const [roomInput, setRoomInput] = useState('');
  const [userPublicRooms, setUserPublicRooms] = useState([]);
  const [userPrivateRooms, setUserPrivateRooms] = useState([]);
  const [availablePublicRooms, setAvailablePublicRooms] = useState([]);
  const [showUpdate, setShowUpdate] = useState(false);

  useEffect(() => {
    let listRoomsData = '';
    let isParsing = false;

    messages.forEach((msg) => {
      if (msg.startsWith('=== Suas Salas ===')) {
        listRoomsData = msg;
        isParsing = true;
      } else if (isParsing && !msg.startsWith('ERRO:')) {
        listRoomsData += '\n' + msg;
      } else if (isParsing && msg.startsWith('=== Salas Públicas Disponíveis ===')) {
        listRoomsData += '\n' + msg;
      }
    });

    if (listRoomsData) {
      console.log('Parsing LIST_ROOMS:', listRoomsData);
      const lines = listRoomsData.split('\n');
      let currentSection = '';
      const parsedUserPublic = [];
      const parsedUserPrivate = [];
      const parsedAvailable = [];

      lines.forEach((line) => {
        line = line.trim();
        if (line === '--- Salas Públicas ---') {
          currentSection = 'userPublic';
        } else if (line === '--- Salas Privadas ---') {
          currentSection = 'userPrivate';
        } else if (line === '=== Salas Públicas Disponíveis ===') {
          currentSection = 'availablePublic';
        } else if (line.startsWith('• ')) {
          const room = line.substring(2).trim();
          if (currentSection === 'userPublic') parsedUserPublic.push(room);
          else if (currentSection === 'userPrivate') parsedUserPrivate.push(room);
          else if (currentSection === 'availablePublic') parsedAvailable.push(room);
        }
      });

      setUserPublicRooms(parsedUserPublic);
      setUserPrivateRooms(parsedUserPrivate);
      setAvailablePublicRooms(parsedAvailable);
    }
  }, [messages]);

  const handleCreateRoom = () => {
    if (roomInput) {
      const isPrivate = roomInput.startsWith('@');
      sendCommand(`CREATE_ROOM ${roomInput}`);
      setRoomInput('');
      setTimeout(() => {
        sendCommand('LIST_ROOMS');
        if (!isPrivate) sendCommand(`JOIN_ROOM ${roomInput}`);
      }, 500);
    } else {
      alert('Digite o nome da sala ou @username para uma sala privada!');
    }
  };

  const handleJoinRoom = (room) => {
    if (room.startsWith('@')) {
      sendCommand(`JOIN_PRIVATE_ROOM ${room}`);
    } else {
      sendCommand(`JOIN_ROOM ${room}`);
    }
  };

  const handleSendMessage = (room) => {
    const msg = prompt(`Digite a mensagem para ${room}:`);
    if (msg) {
      sendCommand(`SEND_MESSAGE ${room} "${msg}"`);
    }
  };

  const handleDeleteRoom = (room) => {
    if (window.confirm(`Tem certeza que deseja excluir ${room}?`)) {
      sendCommand(`DELETE_ROOM ${room}`);
      setTimeout(() => sendCommand('LIST_ROOMS'), 500);
    }
  };

  const handleShowUpdate = () => {
    setShowUpdate(true);
    setMessages([]);
  };

  if (showUpdate) {
    return (
      <Update
        sendCommand={sendCommand}
        messages={messages}
        username={username}
        onBack={() => setShowUpdate(false)}
      />
    );
  }

  const handleListRooms = () => {
    sendCommand('LIST_ROOMS');
  };

  const handleLogout = () => {
    sendCommand('LOGOUT');
  };

  return (
    <div className={styles.lobby}>
      <div className={styles.header}>
        <h2 className={styles.title}>Lobby - {username}</h2>
        <button
            onClick={handleShowUpdate}
            className={`${styles.btn} ${styles.btnPrimary}`}
            style={{ marginRight: '1rem' }}
          >
            Perfil
          </button>
        <button
          onClick={handleLogout}
          className={`${styles.btn} ${styles.btnPrimary}`}
        >
          Sair
        </button>
      </div>

      <div className={styles.inputGroup}>
        <input
          type="text"
          className={styles.formControl}
          placeholder="Nome da sala ou @username"
          value={roomInput}
          onChange={(e) => setRoomInput(e.target.value)}
        />
        <div className={styles.buttonGroup}>
          <button
            onClick={handleCreateRoom}
            className={`${styles.btn} ${styles.btnPrimary}`}
          >
            Criar Sala
          </button>
          <button
            onClick={handleListRooms}
            className={`${styles.btn} ${styles.btnSuccess}`}
          >
            Atualizar Salas
          </button>
        </div>
      </div>

      <div className={styles.roomsGrid}>
        <div className={styles.roomSection}>
          <h3 className={styles.sectionTitle}>Suas Salas Públicas</h3>
          {userPublicRooms.length > 0 ? (
            userPublicRooms.map((room) => (
              <div key={room} className={styles.roomCard}>
                <span><FaHome className={styles.icon} /> {room}</span>
                <button
                  onClick={() => handleJoinRoom(room)}
                  className={styles.btnSmall}
                >
                  Entrar
                </button>
                <button
                  onClick={() => handleSendMessage(room)}
                  className={styles.btnSmall}
                >
                  Mensagem
                </button>
                <button
                  onClick={() => handleDeleteRoom(room)}
                  className={`${styles.btnSmall} ${styles.btnDanger}`}
                >
                  Excluir
                </button>
              </div>
            ))
          ) : (
            <p className={styles.emptyMessage}>Nenhuma sala pública participando</p>
          )}
        </div>

        <div className={styles.roomSection}>
          <h3 className={styles.sectionTitle}>Suas Salas Privadas</h3>
          {userPrivateRooms.length > 0 ? (
            userPrivateRooms.map((room) => (
              <div key={room} className={styles.roomCard}>
                <span><FaLock className={styles.icon} /> {room.substring(1)}</span>
                <button
                  onClick={() => handleJoinRoom(room)}
                  className={styles.btnSmall}
                >
                  Entrar
                </button>
                <button
                  onClick={() => handleSendMessage(room)}
                  className={styles.btnSmall}
                >
                  Mensagem
                </button>
                <button
                  onClick={() => handleDeleteRoom(room)}
                  className={`${styles.btnSmall} ${styles.btnDanger}`}
                >
                  Excluir
                </button>
              </div>
            ))
          ) : (
            <p className={styles.emptyMessage}>Nenhuma sala privada</p>
          )}
        </div>

        <div className={styles.roomSection}>
          <h3 className={styles.sectionTitle}>Salas Públicas Disponíveis</h3>
          {availablePublicRooms.length > 0 ? (
            availablePublicRooms.map((room) => (
              <div key={room} className={`${styles.roomCard} ${styles.public}`}>
                <span><FaGlobe className={styles.icon} /> {room}</span>
                <button
                  onClick={() => handleJoinRoom(room)}
                  className={styles.btnSmall}
                >
                  Entrar
                </button>
                <button
                  onClick={() => handleSendMessage(room)}
                  className={styles.btnSmall}
                >
                  Mensagem
                </button>
              </div>
            ))
          ) : (
            <p className={styles.emptyMessage}>Nenhuma sala pública disponível</p>
          )}
        </div>
      </div>
    </div>
  );
}

export default Lobby;