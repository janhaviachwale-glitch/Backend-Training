import { useState } from 'react'
import './App.css'

function App() {
  const [category, setCategory] = useState('electronics')
  const [quantity, setQuantity] = useState(1)
  const [loading, setLoading] = useState(false)
  const [response, setResponse] = useState(null)

  const handleSubmit = async (event) => {
    event.preventDefault()

    setLoading(true)
    setResponse(null)

    try {
      const apiResponse = await fetch(
        'http://localhost:8080/api/orders',
        {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
          },
          body: JSON.stringify({
            category,
            quantity: Number(quantity),
          }),
        }
      )

      const data = await apiResponse.json()

      if (!apiResponse.ok) {
        throw new Error(data.error || 'Unable to place order')
      }

      setResponse({
        type: 'success',
        message: data.message,
        orderId: data.orderId,
      })
    } catch (error) {
      setResponse({
        type: 'error',
        message:
          error.message === 'Failed to fetch'
            ? 'Unable to connect to the server. Please check that the backend is running.'
            : error.message,
      })
    } finally {
      setLoading(false)
    }
  }

  return (
    <main className="page">
      <header className="navbar">
        <div className="brand">
          <span className="brand-icon">O</span>
          <span>OrderFlow</span>
        </div>

        <span className="system-status">
          <span className="status-dot"></span>
          Order Processing System
        </span>
      </header>

      <section className="hero">
        <div className="hero-content">
          <span className="eyebrow">RABBITMQ DEMO PROJECT</span>

          <h1>
            Simple ordering.
            <br />
            <span>Smart processing.</span>
          </h1>

          <p>
            Place an order and let our event-driven backend
            handle inventory, analytics and order processing.
          </p>
        </div>
      </section>

      <section className="order-section">
        <div className="order-card">
          <div className="card-heading">
            <div>
              <span className="eyebrow">NEW ORDER</span>
              <h2>Place your order</h2>
              <p>Enter your order details below.</p>
            </div>
            <div className="cart-icon">🛍️</div>
          </div>

          <form onSubmit={handleSubmit}>
            <div className="form-group">
              <label htmlFor="category">Item category</label>

              <select
                id="category"
                value={category}
                onChange={(event) => setCategory(event.target.value)}
              >
                <option value="electronics">Electronics</option>
                <option value="clothing">Clothing</option>
                <option value="furniture">Furniture</option>
              </select>

              <small>Select the category of your order.</small>
            </div>

            <div className="form-group">
              <label htmlFor="quantity">Quantity</label>

              <input
                id="quantity"
                type="number"
                min="1"
                value={quantity}
                onChange={(event) => setQuantity(event.target.value)}
                required
              />

              <small>Enter the number of items.</small>
            </div>

            <button
              type="submit"
              className="submit-button"
              disabled={loading || quantity === '' || !Number.isInteger(Number(quantity))}
            >
              {loading ? 'Placing order...' : 'Place Order →'}
            </button>
          </form>

          {response && (
            <div
              className={`response-message ${response.type}`}
              role="status"
            >
              <strong>
                {response.type === 'success'
                  ? '✓ Order placed successfully'
                  : '✕ Order failed'}
              </strong>

              <p>{response.message}</p>

              {response.orderId && (
                <p className="order-id">
                  Order ID: <strong>{response.orderId}</strong>
                </p>
              )}
            </div>
          )}
        </div>
      </section>

      <footer>
        <p>OrderFlow · Powered by Spring Boot and RabbitMQ</p>
      </footer>
    </main>
  )
}

export default App