import { useState, useRef, useEffect } from 'react';
import styles from './ChatRoom.module.css';
import { FiArrowLeft } from 'react-icons/fi';

function ChatRoom({ sendCommand, messages, roomName }) {
  const [message, setMessage] = useState('');
  const messagesEndRef = useRef(null);

  const scrollToBottom = () => {
    messagesEndRef.current?.scrollIntoView({ behavior: "smooth" });
  };

  useEffect(() => {
    scrollToBottom();
  }, [messages]);

  const handleSendMessage = (e) => {
    e.preventDefault();
    if (message) {
      sendCommand(`SEND_MESSAGE ${roomName} "${message}"`);
      setMessage('');
    }
  };

  return (
    <div className={styles.chatContainer}>
      <div className={styles.chatHeader}>
        <h2 className={styles.roomTitle}>
          <span>{roomName.startsWith('@') ? '🔒' : '🏠'}</span>
          {roomName.startsWith('@') ? roomName.substring(1) : roomName}
        </h2>
        <button
          onClick={() => sendCommand('BACK_LOBBY')}
          className={styles.btnSend}
        >
          <FiArrowLeft /> Voltar
        </button>
      </div>

      <div className={styles.messagesContainer}>
        {messages.map((msg, index) => (
          <div
            key={index}
            className={`${styles.message} ${msg.startsWith('ERRO:') ? styles.error : ''}`}
          >
            <span className={styles.messageTime}>
              {new Date().toLocaleTimeString()}
            </span>
            <div className={styles.messageContent}>{msg}</div>
          </div>
        ))}
        <div ref={messagesEndRef} />
      </div>

      <form onSubmit={handleSendMessage} className={styles.messageInput}>
        <input
          type="text"
          className={styles.formControl}
          placeholder="Digite sua mensagem..."
          value={message}
          onChange={(e) => setMessage(e.target.value)}
        />
        <button type="submit" className={styles.btnSend}>
          Enviar
        </button>
      </form>
    </div>
  );
}

export default ChatRoom;