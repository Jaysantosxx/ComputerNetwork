import { useState } from 'react';
import styles from './Update.module.css';
import { FiSave } from 'react-icons/fi';

function Update({ sendCommand, messages, username, onBack }) {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [newUsername, setNewUsername] = useState(username || '');

  const handleUpdate = (e) => {
    e.preventDefault();
    if (email && password) {
      // Assuming your backend supports an UPDATE_USER command
      const command = `UPDATE_USER ${email} ${newUsername} ${password}`;
      sendCommand(command);
    } else {
      alert('Preencha pelo menos email e senha!');
    }
  };

  return (
    <div className={styles.form}>
      <h2 className={styles.heading}>Atualizar Perfil</h2>
      <form onSubmit={handleUpdate}>
        <div className={styles.inputGroup}>
          <label className={styles.label}>Email:</label>
          <input
            type="email"
            className={styles.formControl}
            placeholder="seu@email.com"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            required
          />
        </div>
        <div className={styles.inputGroup}>
          <label className={styles.label}>Senha:</label>
          <input
            type="password"
            className={styles.formControl}
            placeholder="••••••••"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            required
          />
        </div>
        <div className={styles.inputGroup}>
          <label className={styles.label}>Nome de Usuário:</label>
          <input
            type="text"
            className={styles.formControl}
            placeholder="Seu nome de usuário"
            value={newUsername}
            onChange={(e) => setNewUsername(e.target.value)}
            required
          />
        </div>
        <div className={styles.buttonGroup}>
          <button type="submit" className={styles.btnSuccess}>
            Atualizar <FiSave />
          </button>
          <button 
            type="button" 
            className={styles.btnSecondary}
            onClick={onBack}
          >
            Voltar ao Lobby
          </button>
        </div>
      </form>
      <div className={styles.messagesContainer}>
        {messages.map((msg, index) => (
          <div
            key={index}
            className={msg.startsWith('ERRO:') ? styles.error : styles.system}
          >
            {msg}
          </div>
        ))}
      </div>
    </div>
  );
}

export default Update;