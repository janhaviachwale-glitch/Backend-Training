# Pub-Sub Architecture – User Registration System

## 1. Project Overview

This project demonstrates the Publish-Subscribe (Pub/Sub) architecture through a simple User Registration System.

When a new user registers, the User Service publishes a `user.registered` event. Multiple independent services subscribe to this event and process it without the User Service directly calling them.

The application demonstrates the Fan-Out pattern, where a single published event is received by multiple subscribers.

## 2. Architecture and Event Flow

The application consists of the following components:

- **Frontend:** React registration form that collects the user's name and email.
- **Publisher (User Service):** Express API that receives registration details and publishes the `user.registered` event.
- **Event Broker:** Node.js EventEmitter that manages event publishing and subscriptions.
- **Email Service:** Subscribes to the registration event and simulates sending a welcome email.
- **Audit Service:** Subscribes to the same event and logs the registration timestamp.

### Event Flow

1. User enters their name and email in the registration form.
2. Frontend sends a POST request to the backend.
3. User Service validates the registration details.
4. Publisher emits the `user.registered` event.
5. Email Service receives the event and prints a welcome email message.
6. Audit Service receives the same event and logs the registration timestamp.
7. Frontend displays the registration success message.

Both subscribers independently process the same event.

## 3. Technologies Used

- React
- Vite
- Node.js
- Express.js
- Node.js EventEmitter
- CORS
- JavaScript

## 4. Project Structure

```text
Pub-Sub/
├── backend/
│   ├── src/
│   │   ├── events/
│   │   │   └── eventEmitter.js
│   │   ├── services/
│   │   │   ├── emailService.js
│   │   │   └── auditService.js
│   │   ├── routes/
│   │   │   └── userRoutes.js
│   │   └── server.js
│   └── package.json
│
├── frontend/
│   ├── src/
│   │   ├── App.jsx
│   │   ├── App.css
│   │   └── main.jsx
│   └── package.json
```

## 5. Prerequisites

- Node.js
- npm
- Web browser

## 6. Installation and Setup

### Backend Setup

Navigate to the backend directory:

```bash
cd backend
```

Install dependencies:

```bash
npm install
```

### Frontend Setup

Open another terminal and navigate to the frontend directory:

```bash
cd frontend
```

Install dependencies:

```bash
npm install
```

## 7. Running the Application

### Start the Backend

From the backend directory, execute:

```bash
npm run dev
```

The backend server runs at:

`http://localhost:5000`

### Start the Frontend

From the frontend directory, execute:

```bash
npm run dev
```

Open the local URL provided by Vite, usually:

`http://localhost:5173`

## 8. API Endpoint and Example Request

### User Registration

- **Method:** POST
- **Endpoint:** `/api/register`
- **URL:** `http://localhost:5000/api/register`

**Request Body:**

```json
{
  "name": "Rahul",
  "email": "rahul@example.com"
}
```

**cURL Command:**

```bash
curl -X POST http://localhost:5000/api/register \
-H "Content-Type: application/json" \
-d '{"name":"Rahul","email":"rahul@example.com"}'
```

**Successful Response:**

HTTP Status: `201 Created`

```json
{
  "message": "User registered successfully!",
  "user": {
    "id": "generated-uuid",
    "name": "Rahul",
    "email": "rahul@example.com"
  }
}
```

Invalid registration details return HTTP `400 Bad Request` with a validation message.

## 9. Expected Subscriber Output

When a user registers successfully, both subscribers process the published event.

**Email Service:**

```text
Sending Welcome Email to Rahul (rahul@example.com)
```

**Audit Service:**

```text
Logging: New user Rahul signed up at <timestamp>
```

The timestamp is generated when the Audit Service processes the event.

## 10. Implementation Note

This project uses Node.js EventEmitter as an in-memory implementation of the Pub/Sub pattern.

It demonstrates event publishing, multiple subscribers and fan-out processing. However, events are not persisted. If the application stops, pending events are not retained. This implementation is intended for demonstrating the architecture rather than providing a production-ready distributed message broker.