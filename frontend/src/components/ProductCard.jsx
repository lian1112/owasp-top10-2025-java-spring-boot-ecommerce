import { Link } from 'react-router-dom';
import { useCart } from '../context/CartContext';

const ProductCard = ({ product }) => {
    const { addToCart } = useCart();

    const handleAddToCart = (e) => {
        e.preventDefault();
        addToCart(product);
    };

    return (
        <div className="product-card">
            <Link to={`/products/${product.id}`} className="product-link">
                <div className="product-image-container">
                    <img
                        src={product.imageUrl || 'https://via.placeholder.com/300x200?text=Product'}
                        alt={product.name}
                        className="product-image"
                    />
                    {product.stockQuantity < 10 && product.stockQuantity > 0 && (
                        <span className="stock-badge low">Low Stock</span>
                    )}
                    {product.stockQuantity === 0 && (
                        <span className="stock-badge out">Out of Stock</span>
                    )}
                </div>

                <div className="product-info">
                    {product.categoryName && (
                        <span className="product-category">{product.categoryName}</span>
                    )}
                    <h3 className="product-name">{product.name}</h3>
                    <p className="product-description">
                        {product.description?.substring(0, 80)}
                        {product.description?.length > 80 ? '...' : ''}
                    </p>
                    <div className="product-footer">
                        <span className="product-price">${product.price?.toFixed(2)}</span>
                        <button
                            className="btn btn-add-cart"
                            onClick={handleAddToCart}
                            disabled={product.stockQuantity === 0}
                        >
                            Add to Cart
                        </button>
                    </div>
                </div>
            </Link>
        </div>
    );
};

export default ProductCard;
