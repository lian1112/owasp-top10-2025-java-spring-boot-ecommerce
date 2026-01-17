import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useCart } from '../context/CartContext';

const Navbar = () => {
    const { user, logout } = useAuth();
    const { totalItems } = useCart();

    return (
        <nav className="navbar">
            <div className="navbar-container">
                <Link to="/" className="navbar-brand">
                    <span className="brand-icon">🛡️</span>
                    <span className="brand-text">OWASP Shop</span>
                </Link>

                <div className="navbar-links">
                    <Link to="/" className="nav-link">Products</Link>

                    <Link to="/cart" className="nav-link cart-link">
                        <svg className="cart-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2}
                                d="M3 3h2l.4 2M7 13h10l4-8H5.4M7 13L5.4 5M7 13l-2.293 2.293c-.63.63-.184 1.707.707 1.707H17m0 0a2 2 0 100 4 2 2 0 000-4zm-8 2a2 2 0 11-4 0 2 2 0 014 0z" />
                        </svg>
                        {totalItems > 0 && <span className="cart-badge">{totalItems}</span>}
                    </Link>

                    {user ? (
                        <div className="user-menu">
                            <Link to="/orders" className="nav-link">My Orders</Link>
                            <span className="user-name">Hi, {user.fullName?.split(' ')[0]}</span>
                            <button onClick={logout} className="btn btn-outline">Logout</button>
                        </div>
                    ) : (
                        <div className="auth-links">
                            <Link to="/login" className="nav-link">Login</Link>
                            <Link to="/register" className="btn btn-primary">Register</Link>
                        </div>
                    )}
                </div>
            </div>
        </nav>
    );
};

export default Navbar;
