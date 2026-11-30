import { useState } from 'react';
import styles from './Login.module.css';
import { FiArrowRight } from 'react-icons/fi';

function Login({ sendCommand, messages, switchToRegister }) {
    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');

    const handleLogin = (e) => {
        e.preventDefault();
        if (email && password) {
            const command = `LOGIN ${email} ${password}`;
            sendCommand(command);
        } else {
            alert('Preencha email e senha!');
        }
    };

    return (
        <div className={styles.form}>
            <h2 className={styles.heading}>Bem-vindo ao Web Chat</h2>
            <form onSubmit={handleLogin}>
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
                <button type="submit" className={styles.btnSuccess}>
                    Entrar <FiArrowRight />
                </button>
                <button  onClick={switchToRegister} className={styles.switchButton} >
                    Não tem uma conta? Cadastre-se
                </button>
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

export default Login;