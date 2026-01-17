import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { ordersAPI } from '../services/api';
import { useAuth } from '../context/AuthContext';

const Orders = () => {
    const { user } = useAuth();
    const [orders, setOrders] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    useEffect(() => {
        if (user) {
            loadOrders();
        }
    }, [user]);

    const loadOrders = async () => {
        setLoading(true);
        try {
            const response = await ordersAPI.getMyOrders();
            setOrders(response.data.data.content || []);
            setError(null);
        } catch (err) {
            setError('Failed to load orders');
        } finally {
            setLoading(false);
        }
    };

    const getStatusClass = (status) => {
        switch (status) {
            case 'DELIVERED': return 'status-success';
            case 'CANCELLED':
            case 'REFUNDED': return 'status-error';
            case 'SHIPPED': return 'status-info';
            default: return 'status-warning';
        }
    };

    if (!user) {
        return (
            <div className="auth-required">
                <h2>Please log in to view your orders</h2>
                <Link to="/login?redirect=/orders" className="btn btn-primary">Login</Link>
            </div>
        );
    }

    if (loading) {
        return (
            <div className="loading-container">
                <div className="spinner"></div>
                <p>Loading orders...</p>
            </div>
        );
    }

    return (
        <div className="orders-page">
            <h1>My Orders</h1>

            {error && <div className="alert alert-error">{error}</div>}

            {orders.length === 0 ? (
                <div className="empty-orders">
                    <p>You haven't placed any orders yet</p>
                    <Link to="/" className="btn btn-primary">Start Shopping</Link>
                </div>
            ) : (
                <div className="orders-list">
                    {orders.map(order => (
                        <div key={order.id} className="order-card">
                            <div className="order-header">
                                <div>
                                    <span className="order-number">{order.orderNumber}</span>
                                    <span className="order-date">
                                        {new Date(order.createdAt).toLocaleDateString()}
                                    </span>
                                </div>
                                <span className={`order-status ${getStatusClass(order.status)}`}>
                                    {order.status}
                                </span>
                            </div>

                            <div className="order-items">
                                {order.items?.map((item, idx) => (
                                    <div key={idx} className="order-item">
                                        <span>{item.productName}</span>
                                        <span>x{item.quantity}</span>
                                        <span>${item.subtotal?.toFixed(2)}</span>
                                    </div>
                                ))}
                            </div>

                            <div className="order-footer">
                                <span className="order-total">Total: ${order.totalAmount?.toFixed(2)}</span>
                            </div>
                        </div>
                    ))}
                </div>
            )}
        </div>
    );
};

export default Orders;
