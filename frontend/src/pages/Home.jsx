import { useState, useEffect } from 'react';
import { productsAPI, categoriesAPI } from '../services/api';
import ProductCard from '../components/ProductCard';

const Home = () => {
    const [products, setProducts] = useState([]);
    const [categories, setCategories] = useState([]);
    const [selectedCategory, setSelectedCategory] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [page, setPage] = useState(0);
    const [totalPages, setTotalPages] = useState(0);

    useEffect(() => {
        loadCategories();
    }, []);

    useEffect(() => {
        loadProducts();
    }, [selectedCategory, page]);

    const loadCategories = async () => {
        try {
            const response = await categoriesAPI.getAll();
            setCategories(response.data.data || []);
        } catch (err) {
            console.error('Failed to load categories:', err);
        }
    };

    const loadProducts = async () => {
        setLoading(true);
        try {
            const response = selectedCategory
                ? await productsAPI.getByCategory(selectedCategory, page)
                : await productsAPI.getAll(page);

            const data = response.data.data;
            setProducts(data.content || []);
            setTotalPages(data.totalPages || 0);
            setError(null);
        } catch (err) {
            setError('Failed to load products. Make sure the backend server is running.');
            console.error(err);
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="home-page">
            {/* Hero Section */}
            <section className="hero">
                <div className="hero-content">
                    <h1>Welcome to OWASP Shop</h1>
                    <p>A secure e-commerce demonstration showcasing OWASP Top 10 2025 best practices</p>
                </div>
            </section>

            {/* Categories Filter */}
            <div className="categories-bar">
                <button
                    className={`category-btn ${!selectedCategory ? 'active' : ''}`}
                    onClick={() => { setSelectedCategory(null); setPage(0); }}
                >
                    All Products
                </button>
                {categories.map(cat => (
                    <button
                        key={cat.id}
                        className={`category-btn ${selectedCategory === cat.id ? 'active' : ''}`}
                        onClick={() => { setSelectedCategory(cat.id); setPage(0); }}
                    >
                        {cat.name}
                    </button>
                ))}
            </div>

            {/* Products Grid */}
            <section className="products-section">
                {loading ? (
                    <div className="loading-container">
                        <div className="spinner"></div>
                        <p>Loading products...</p>
                    </div>
                ) : error ? (
                    <div className="error-container">
                        <p>{error}</p>
                        <button onClick={loadProducts} className="btn btn-primary">Retry</button>
                    </div>
                ) : products.length === 0 ? (
                    <div className="empty-container">
                        <p>No products found</p>
                    </div>
                ) : (
                    <>
                        <div className="products-grid">
                            {products.map(product => (
                                <ProductCard key={product.id} product={product} />
                            ))}
                        </div>

                        {/* Pagination */}
                        {totalPages > 1 && (
                            <div className="pagination">
                                <button
                                    onClick={() => setPage(p => p - 1)}
                                    disabled={page === 0}
                                    className="btn btn-outline"
                                >
                                    Previous
                                </button>
                                <span className="page-info">Page {page + 1} of {totalPages}</span>
                                <button
                                    onClick={() => setPage(p => p + 1)}
                                    disabled={page >= totalPages - 1}
                                    className="btn btn-outline"
                                >
                                    Next
                                </button>
                            </div>
                        )}
                    </>
                )}
            </section>
        </div>
    );
};

export default Home;
