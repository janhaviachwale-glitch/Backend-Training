# GraphQL Authentication and Caching Demo

## Overview

This project demonstrates how to use GraphQL with authentication and client-side caching. Users must log in before accessing protected data. The backend verifies the user's JWT token, while Apollo Client manages caching on the frontend. The project uses mock data and does not require a database.

## Technologies Used

### Frontend
- React
- TypeScript
- Apollo Client
- GraphQL
- Vite

### Backend
- Node.js
- Apollo Server
- GraphQL
- JSON Web Token (JWT)

## Features

### 1. User Authentication
- Users can log in using their email and password.
- Passwords are checked using bcrypt.
- Successful login returns a JWT token.
- Invalid credentials display an error message.

### 2. Protected GraphQL Query
- Protected data can only be accessed by authenticated users.
- The frontend sends the JWT token in the Authorization header.
- The backend verifies the token before returning protected data.
- Unauthenticated requests receive an authorization error.

### 3. Apollo Client Caching
The application demonstrates two fetching strategies:

- **Cache First:** Checks Apollo Client's cache before requesting data from the GraphQL server.
- **Network Only:** Always requests fresh data from the GraphQL server and updates the cache.

The application displays whether the fetched data came from the Apollo Cache or GraphQL Server.

### 4. Logout
- Clears the Apollo Client cache.
- Removes the authentication token from the application state.
- Clears the displayed protected data.
- Returns the user to the login screen.

## Prerequisites

- Node.js
- npm

## Setup Instructions

### 1. Backend Setup

Open a terminal and navigate to the backend folder:

```bash
cd graphql-assignment/backend
```

Install dependencies:

```bash
npm install
```

Create your environment file:

```bash
cp .env.example .env
```

Configure the following values in `.env`:

```env
PORT=4000
JWT_SECRET=your_private_secret
```

Use your own private JWT secret. Do not commit the `.env` file.

Start the backend:

```bash
npm run dev
```

The GraphQL server will be available at:

```text
http://localhost:4000/
```

### 2. Frontend Setup

Open another terminal and navigate to the frontend folder:

```bash
cd graphql-assignment/frontend
```

Install dependencies:

```bash
npm install
```

Start the frontend:

```bash
npm run dev
```

Open the application at:

```text
http://localhost:5173/
```

## Test Credentials

Use the following credentials to test successful login:

| Field | Value |
|---|---|
| Email | student@example.com |
| Password | password123 |

These are sample credentials for the mock user configured in the backend.

## Testing the Application

### 1. Successful Login
- Enter the valid test credentials.
- Click Login.
- Verify that the protected data screen appears.

### 2. Invalid Login
- Log out.
- Enter an incorrect password.
- Verify that an invalid credentials error is displayed.

### 3. Protected Data Access
- The backend requires a valid JWT token to return protected data.
- Requests without a valid token should receive an authentication error.

### 4. Cache First
- Log in and click **Fetch Data (Cache First)**.
- On the first request, the data should come from the GraphQL Server.
- Click the same button again.
- The data should now come from the Apollo Cache.

### 5. Network Only
- Click **Fetch Data (Network Only)**.
- The application should fetch the data directly from the GraphQL Server.
- The backend terminal should display the server-side fetch log.

### 6. Logout and Cache Clearing
- Click Logout.
- Verify that protected data disappears and the login screen returns.
- Log in again and select Cache First.
- The first fetch should come from the GraphQL Server because the previous cache was cleared.

## Expected Result

The application demonstrates:

- GraphQL login mutation.
- JWT-based authentication.
- Server-side protection of GraphQL data.
- Apollo Client cache-first and network-only fetching.
- Cache clearing during logout.
- Visible identification of the data source.

## Notes

- The application uses mock user and protected data.
- No database is required.
- The JWT secret is stored in the backend `.env` file and should not be committed to Git.