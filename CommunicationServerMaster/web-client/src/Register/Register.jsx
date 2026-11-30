import { useState, useEffect } from 'react';
import styles from './Register.module.css';
import { FiArrowRight } from 'react-icons/fi';

function Register({ sendCommand, messages, switchToLogin }) {
    const [username, setUsername] = useState('');
    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');

    const handleRegister = (e) => {
        e.preventDefault();
        if (username && email && password) {
            const command = `REGISTER ${username} ${email} ${password}`;
            sendCommand(command);
        } else {
            alert('Preencha todos os campos!');
        }
    };

    useEffect(() => {
        if (messages.includes('Registro bem-sucedido! Faça login.')) {
            switchToLogin();
        }
    }, [messages, switchToLogin]);

    return (
        <div className={styles.form}>
            <h2 className={styles.heading}>Criar nova conta</h2>
            <form onSubmit={handleRegister}>
                <div className={styles.inputGroup}>
                    <label className={styles.label}>Nome de usuário:</label>
                    <input
                        type="text"
                        className={styles.formControl}
                        placeholder="Seu nome"
                        value={username}
                        onChange={(e) => setUsername(e.target.value)}
                        required
                    />
                </div>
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
                    Criar conta <FiArrowRight />
                </button>
            </form>
            <button 
                onClick={switchToLogin}
                className={styles.switchButton}
            >
                Já tem uma conta? Faça login
            </button>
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

export default Register;