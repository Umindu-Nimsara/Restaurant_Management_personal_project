import React, { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { useAuth } from '../context/AuthContext';
import './LoginPage.css';

/**
 * Login Page Component
 * Features:
 * - Form validation with React Hook Form
 * - Loading states
 * - Error handling
 * - Remember me functionality
 * - Responsive design
 */
const LoginPage = () => {
    const navigate = useNavigate();
    const { login } = useAuth();
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState('');
    const [rememberMe, setRememberMe] = useState(false);

    const {
        register,
        handleSubmit,
        formState: { errors },
    } = useForm();

    /**
     * Handle form submission
     */
    const onSubmit = async (data) => {
        setLoading(true);
        setError('');

        try {
            const credentials = {
                username: data.username,
                password: data.password,
            };

            // Remember me functionality
            if (rememberMe) {
                localStorage.setItem('remember_username', data.username);
            } else {
                localStorage.removeItem('remember_username');
            }

            await login(credentials);

            // Redirect to dashboard
            navigate('/dashboard');
        } catch (err) {
            setError(err.message || 'Invalid username or password');
            setLoading(false);
        }
    };

    /**
     * Load remembered username on mount
     */
    React.useEffect(() => {
        const rememberedUsername = localStorage.getItem('remember_username');
        if (rememberedUsername) {
            setRememberMe(true);
        }
    }, []);

    return (
        <div className="login-container">
            <div className="login-card">
                <div className="login-header">
                    <div className="logo">
                        <span className="logo-icon">🌊</span>
                    </div>
                    <h1>The Blue Wave Co.</h1>
                    <p>Sign in to your account</p>
                </div>

                {error && (
                    <div className="error-message">
                        <span className="error-icon">⚠️</span>
                        {error}
                    </div>
                )}

                <form onSubmit={handleSubmit(onSubmit)} className="login-form">
                    <div className="form-group">
                        <label htmlFor="username">Username or Email</label>
                        <input
                            id="username"
                            type="text"
                            className={errors.username ? 'input-error' : ''}
                            placeholder="Enter your username"
                            defaultValue={localStorage.getItem('remember_username') || ''}
                            {...register('username', {
                                required: 'Username is required',
                                minLength: {
                                    value: 3,
                                    message: 'Username must be at least 3 characters',
                                },
                            })}
                            disabled={loading}
                        />
                        {errors.username && (
                            <span className="field-error">{errors.username.message}</span>
                        )}
                    </div>

                    <div className="form-group">
                        <label htmlFor="password">Password</label>
                        <input
                            id="password"
                            type="password"
                            className={errors.password ? 'input-error' : ''}
                            placeholder="Enter your password"
                            {...register('password', {
                                required: 'Password is required',
                                minLength: {
                                    value: 6,
                                    message: 'Password must be at least 6 characters',
                                },
                            })}
                            disabled={loading}
                        />
                        {errors.password && (
                            <span className="field-error">{errors.password.message}</span>
                        )}
                    </div>

                    <div className="remember-forgot">
                        <label className="remember-me">
                            <input
                                type="checkbox"
                                checked={rememberMe}
                                onChange={(e) => setRememberMe(e.target.checked)}
                                disabled={loading}
                            />
                            <span>Remember me</span>
                        </label>
                        <Link to="/forgot-password" className="forgot-link">
                            Forgot password?
                        </Link>
                    </div>

                    <button
                        type="submit"
                        className="login-button"
                        disabled={loading}
                    >
                        {loading ? (
                            <>
                                <span className="spinner"></span>
                                Signing in...
                            </>
                        ) : (
                            'Sign In'
                        )}
                    </button>
                </form>

                <div className="login-footer">
                    <p>
                        Don't have an account?{' '}
                        <Link to="/register" className="register-link">
                            Sign up
                        </Link>
                    </p>
                </div>

                <div className="demo-credentials">
                    <h3>Demo Credentials:</h3>
                    <div className="demo-grid">
                        <div className="demo-card">
                            <strong>ADMIN</strong>
                            <small>admin / Admin@123</small>
                        </div>
                        <div className="demo-card">
                            <strong>CHEF</strong>
                            <small>chef / Chef@123</small>
                        </div>
                        <div className="demo-card">
                            <strong>WAITER</strong>
                            <small>waiter / Waiter@123</small>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default LoginPage;
