import { useState, useEffect } from 'react';
import { useParams, Link } from 'react-router-dom';
import { productsAPI } from '../services/api';
import { useCart } from '../context/CartContext';

const ProductDetail = () => {
    const { id } = useParams();
    const { addToCart } = useCart();
    const [product, setProduct] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [quantity, setQuantity] = useState(1);
    const [added, setAdded] = useState(false);

    useEffect(() => {
        loadProduct();
    }, [id]);

    const loadProduct = async () => {
        setLoading(true);
        try {
            const response = await productsAPI.getById(id);
            setProduct(response.data.data);
            setError(null);
        } catch (err) {
            setError('Product not found');
        } finally {
            setLoading(false);
        }
    };

    const handleAddToCart = () => {
        addToCart(product, quantity);
        setAdded(true);
        setTimeout(() => setAdded(false), 2000);
    };

    if (loading) {
        return (
            <div className="loading-container">
                <div className="spinner"></div>
                <p>Loading product...</p>
            </div>
        );
    }

    if (error || !product) {
        return (
            <div className="error-page">
                <h2>Product Not Found</h2>
                <Link to="/" className="btn btn-primary">Back to Products</Link>
            </div>
        );
    }

    return (
        <div className="product-detail-page">
            <Link to="/" className="back-link">← Back to Products</Link>

            <div className="product-detail-container">
                <div className="product-image-wrapper">
                    <img
                        src={product.imageUrl || 'https://via.placeholder.com/500x400?text=Product'}
                        alt={product.name}
                        className="product-detail-image"
                    />
                </div>

                <div className="product-detail-info">
                    {product.categoryName && (
                        <span className="product-category">{product.categoryName}</span>
                    )}
                    <h1 className="product-title">{product.name}</h1>
                    <p className="product-sku">SKU: {product.sku || 'N/A'}</p>

                    <div className="product-price-section">
                        <span className="product-price-large">${product.price?.toFixed(2)}</span>
                        <span className="product-stock">
                            {product.stockQuantity > 0
                                ? `${product.stockQuantity} in stock`
                                : 'Out of stock'}
                        </span>
                    </div>

                    <p className="product-description">{product.description}</p>

                    <div className="add-to-cart-section">
                        <div className="quantity-selector">
                            <button onClick={() => setQuantity(q => Math.max(1, q - 1))}>-</button>
                            <span>{quantity}</span>
                            <button onClick={() => setQuantity(q => Math.min(product.stockQuantity, q + 1))}>+</button>
                        </div>

                        <button
                            className={`btn btn-primary btn-large ${added ? 'added' : ''}`}
                            onClick={handleAddToCart}
                            disabled={product.stockQuantity === 0}
                        >
                            {added ? '✓ Added to Cart!' : 'Add to Cart'}
                        </button>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default ProductDetail;
