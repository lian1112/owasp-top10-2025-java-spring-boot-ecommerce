import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useCart } from '../context/CartContext';
import { useAuth } from '../context/AuthContext';
import { ordersAPI } from '../services/api';

const Checkout = () => {
    const { items, totalPrice, clearCart } = useCart();
    const { user } = useAuth();
    const navigate = useNavigate();

    const [formData, setFormData] = useState({
        shippingAddress: '',
        paymentMethod: 'Credit Card'
    });
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState('');

    const handleChange = (e) => {
        setFormData(prev => ({
            ...prev,
            [e.target.name]: e.target.value
        }));
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError('');
        setLoading(true);

        try {
            const orderData = {
                items: items.map(item => ({
                    productId: item.id,
                    quantity: item.quantity
                })),
                shippingAddress: formData.shippingAddress,
                paymentMethod: formData.paymentMethod
            };

            await ordersAPI.create(orderData);
            clearCart();
            navigate('/orders');
        } catch (err) {
            setError(err.response?.data?.message || 'Failed to place order');
        } finally {
            setLoading(false);
        }
    };

    if (!user) {
        navigate('/login?redirect=/checkout');
        return null;
    }

    if (items.length === 0) {
        navigate('/cart');
        return null;
    }

    return (
        <div className="checkout-page">
            <h1>Checkout</h1>

            <div className="checkout-container">
                <form onSubmit={handleSubmit} className="checkout-form">
                    {error && <div className="alert alert-error">{error}</div>}

                    <div className="form-section">
                        <h2>Shipping Information</h2>
                        <div className="form-group">
                            <label htmlFor="shippingAddress">Shipping Address</label>
                            <textarea
                                id="shippingAddress"
                                name="shippingAddress"
                                value={formData.shippingAddress}
                                onChange={handleChange}
                                placeholder="Enter your full shipping address"
                                rows={3}
                                required
                            />
                        </div>
                    </div>

                    <div className="form-section">
                        <h2>Payment Method</h2>
                        <div className="payment-options">
                            {['Credit Card', 'PayPal', 'Bank Transfer'].map(method => (
                                <label key={method} className="payment-option">
                                    <input
                                        type="radio"
                                        name="paymentMethod"
                                        value={method}
                                        checked={formData.paymentMethod === method}
                                        onChange={handleChange}
                                    />
                                    <span>{method}</span>
                                </label>
                            ))}
                        </div>
                    </div>

                    <button type="submit" className="btn btn-primary btn-large" disabled={loading}>
                        {loading ? 'Processing...' : `Place Order - $${totalPrice.toFixed(2)}`}
                    </button>
                </form>

                <div className="order-summary">
                    <h2>Order Summary</h2>
                    <div className="summary-items">
                        {items.map(item => (
                            <div key={item.id} className="summary-item">
                                <span>{item.name} x{item.quantity}</span>
                                <span>${(item.price * item.quantity).toFixed(2)}</span>
                            </div>
                        ))}
                    </div>
                    <div className="summary-total">
                        <span>Total</span>
                        <span>${totalPrice.toFixed(2)}</span>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default Checkout;
