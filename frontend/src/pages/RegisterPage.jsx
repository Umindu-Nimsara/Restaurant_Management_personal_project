import React, { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { useAuth } from '../context/AuthContext';
import './RegisterPage.css';

/**
 * Register Page Component
 * Features:
 * - Mr/Ms/Mrs/Dr title selection
 * - Password strength validation (uppercase, lowercase, numbers, symbols)
 * - Password strength indicator
 * - Form validation with React Hook Form
 */
const RegisterPage = () => {
    const navigate = useNavigate();
    const { register: registerUser } = useAuth();
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState('');
    const [success, setSuccess] = useState(false);

    const {
        register,
        handleSubmit,
        watch,
        formState: { errors },
    } = useForm();

    const password = watch('password', '');

    // Password strength calculation
    const getPasswordStrength = (pwd) => {
        if (!pwd) return { score: 0, label: '', color: '#334155' };
        let score = 0;
        const checks = {
            length: pwd.length >= 8,
            uppercase: /[A-Z]/.test(pwd),
            lowercase: /[a-z]/.test(pwd),
            number: /[0-9]/.test(pwd),
            symbol: /[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?]/.test(pwd),
        };
        score = Object.values(checks).filter(Boolean).length;

        const levels = [
            { score: 0, label: '', color: '#334155' },
            { score: 1, label: 'Very Weak', color: '#f44336' },
            { score: 2, label: 'Weak', color: '#ff9800' },
            { score: 3, label: 'Fair', color: '#ffc107' },
            { score: 4, label: 'Good', color: '#8bc34a' },
            { score: 5, label: 'Strong', color: '#4caf50' },
        ];
        return { ...levels[score], checks };
    };

    const strength = getPasswordStrength(password);

    /**
     * Handle form submission
     */
    const onSubmit = async (data) => {
        setLoading(true);
        setError('');

        try {
            const fullName = `${data.title} ${data.firstName} ${data.lastName}`.trim();
            const userData = {
                username: data.username,
                email: data.email,
                password: data.password,
                fullName: fullName,
                role: data.role,
            };

            await registerUser(userData);

            setSuccess(true);

            // Redirect to login after 2 seconds
            setTimeout(() => {
                navigate('/login');
            }, 2000);
        } catch (err) {
            setError(err.message || err.error || 'Registration failed. Please try again.');
            setLoading(false);
        }
    };

    if (success) {
        return (
            <div className="register-container">
                <div className="register-card">
                    <div className="success-message">
                        <div className="success-icon">✅</div>
                        <h2>Registration Successful!</h2>
                        <p>Your account has been created successfully.</p>
                        <p>Redirecting to login...</p>
                    </div>
                </div>
            </div>
        );
    }

    return (
        <div className="register-container">
            <div className="register-card">
                <div className="register-header">
                    <div className="logo">
                        <span className="logo-icon">🌊</span>
                    </div>
                    <h1>Create Account</h1>
                    <p>Join The Blue Wave Co. management system</p>
                </div>

                {error && (
                    <div className="error-message">
                        <span className="error-icon">⚠️</span>
                        {error}
                    </div>
                )}

                <form onSubmit={handleSubmit(onSubmit)} className="register-form">
                    {/* Full Name with Title */}
                    <div className="form-group">
                        <label htmlFor="title">Full Name</label>
                        <div className="name-row">
                            <select
                                id="title"
                                className={`title-select ${errors.title ? 'input-error' : ''}`}
                                {...register('title', {
                                    required: 'Title is required',
                                })}
                                disabled={loading}
                            >
                                <option value="">Title</option>
                                <option value="Mr.">Mr.</option>
                                <option value="Ms.">Ms.</option>
                                <option value="Mrs.">Mrs.</option>
                                <option value="Dr.">Dr.</option>
                                <option value="Prof.">Prof.</option>
                            </select>
                            <input
                                id="firstName"
                                type="text"
                                className={`name-input ${errors.firstName ? 'input-error' : ''}`}
                                placeholder="First Name"
                                {...register('firstName', {
                                    required: 'First name is required',
                                    minLength: { value: 2, message: 'Min 2 characters' },
                                })}
                                disabled={loading}
                            />
                            <input
                                id="lastName"
                                type="text"
                                className={`name-input ${errors.lastName ? 'input-error' : ''}`}
                                placeholder="Last Name"
                                {...register('lastName', {
                                    required: 'Last name is required',
                                    minLength: { value: 2, message: 'Min 2 characters' },
                                })}
                                disabled={loading}
                            />
                        </div>
                        {(errors.title || errors.firstName || errors.lastName) && (
                            <span className="field-error">
                                {errors.title?.message || errors.firstName?.message || errors.lastName?.message}
                            </span>
                        )}
                    </div>

                    <div className="form-group">
                        <label htmlFor="username">Username</label>
                        <input
                            id="username"
                            type="text"
                            className={errors.username ? 'input-error' : ''}
                            placeholder="Choose a username"
                            {...register('username', {
                                required: 'Username is required',
                                minLength: {
                                    value: 3,
                                    message: 'Username must be at least 3 characters',
                                },
                                maxLength: {
                                    value: 50,
                                    message: 'Username must not exceed 50 characters',
                                },
                                pattern: {
                                    value: /^[a-zA-Z0-9_]+$/,
                                    message: 'Username can only contain letters, numbers, and underscores',
                                },
                            })}
                            disabled={loading}
                        />
                        {errors.username && (
                            <span className="field-error">{errors.username.message}</span>
                        )}
                    </div>

                    <div className="form-group">
                        <label htmlFor="email">Email Address</label>
                        <input
                            id="email"
                            type="email"
                            className={errors.email ? 'input-error' : ''}
                            placeholder="Enter your email"
                            {...register('email', {
                                required: 'Email is required',
                                pattern: {
                                    value: /^[A-Z0-9._%+-]+@[A-Z0-9.-]+\.[A-Z]{2,}$/i,
                                    message: 'Invalid email address',
                                },
                            })}
                            disabled={loading}
                        />
                        {errors.email && (
                            <span className="field-error">{errors.email.message}</span>
                        )}
                    </div>

                    <div className="form-group">
                        <label htmlFor="password">Password</label>
                        <input
                            id="password"
                            type="password"
                            className={errors.password ? 'input-error' : ''}
                            placeholder="Create a strong password"
                            {...register('password', {
                                required: 'Password is required',
                                minLength: {
                                    value: 8,
                                    message: 'Password must be at least 8 characters',
                                },
                                maxLength: {
                                    value: 100,
                                    message: 'Password must not exceed 100 characters',
                                },
                                validate: {
                                    hasUppercase: (v) =>
                                        /[A-Z]/.test(v) || 'Must contain at least one uppercase letter',
                                    hasLowercase: (v) =>
                                        /[a-z]/.test(v) || 'Must contain at least one lowercase letter',
                                    hasNumber: (v) =>
                                        /[0-9]/.test(v) || 'Must contain at least one number',
                                    hasSymbol: (v) =>
                                        /[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?]/.test(v) ||
                                        'Must contain at least one special character (!@#$%^&*...)',
                                },
                            })}
                            disabled={loading}
                        />
                        {errors.password && (
                            <span className="field-error">{errors.password.message}</span>
                        )}

                        {/* Password Strength Indicator */}
                        {password && (
                            <div className="password-strength">
                                <div className="strength-bar">
                                    <div
                                        className="strength-fill"
                                        style={{
                                            width: `${(strength.score / 5) * 100}%`,
                                            background: strength.color,
                                        }}
                                    />
                                </div>
                                <span className="strength-label" style={{ color: strength.color }}>
                                    {strength.label}
                                </span>
                            </div>
                        )}

                        {/* Password Requirements Checklist */}
                        {password && strength.checks && (
                            <div className="password-requirements">
                                <div className={`req-item ${strength.checks.length ? 'req-met' : ''}`}>
                                    {strength.checks.length ? '✅' : '⬜'} At least 8 characters
                                </div>
                                <div className={`req-item ${strength.checks.uppercase ? 'req-met' : ''}`}>
                                    {strength.checks.uppercase ? '✅' : '⬜'} Uppercase letter (A-Z)
                                </div>
                                <div className={`req-item ${strength.checks.lowercase ? 'req-met' : ''}`}>
                                    {strength.checks.lowercase ? '✅' : '⬜'} Lowercase letter (a-z)
                                </div>
                                <div className={`req-item ${strength.checks.number ? 'req-met' : ''}`}>
                                    {strength.checks.number ? '✅' : '⬜'} Number (0-9)
                                </div>
                                <div className={`req-item ${strength.checks.symbol ? 'req-met' : ''}`}>
                                    {strength.checks.symbol ? '✅' : '⬜'} Special character (!@#$%...)
                                </div>
                            </div>
                        )}
                    </div>

                    <div className="form-group">
                        <label htmlFor="confirmPassword">Confirm Password</label>
                        <input
                            id="confirmPassword"
                            type="password"
                            className={errors.confirmPassword ? 'input-error' : ''}
                            placeholder="Confirm your password"
                            {...register('confirmPassword', {
                                required: 'Please confirm your password',
                                validate: (value) =>
                                    value === password || 'Passwords do not match',
                            })}
                            disabled={loading}
                        />
                        {errors.confirmPassword && (
                            <span className="field-error">{errors.confirmPassword.message}</span>
                        )}
                    </div>

                    <div className="form-group">
                        <label htmlFor="role">Role</label>
                        <select
                            id="role"
                            className={errors.role ? 'input-error' : ''}
                            {...register('role', {
                                required: 'Please select a role',
                            })}
                            disabled={loading}
                        >
                            <option value="">Select your role</option>
                            <option value="ADMIN">Admin</option>
                            <option value="CHEF">Chef</option>
                            <option value="WAITER">Waiter</option>
                        </select>
                        {errors.role && (
                            <span className="field-error">{errors.role.message}</span>
                        )}
                        <small className="field-hint">Choose the role that best describes your position</small>
                    </div>

                    <button
                        type="submit"
                        className="register-button"
                        disabled={loading}
                    >
                        {loading ? (
                            <>
                                <span className="spinner"></span>
                                Creating account...
                            </>
                        ) : (
                            'Create Account'
                        )}
                    </button>
                </form>

                <div className="register-footer">
                    <p>
                        Already have an account?{' '}
                        <Link to="/login" className="login-link">
                            Sign in
                        </Link>
                    </p>
                </div>
            </div>
        </div>
    );
};

export default RegisterPage;
