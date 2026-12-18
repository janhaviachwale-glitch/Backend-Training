# Docker Advanced – Container Learning Hub

## 1. Project Overview

This project demonstrates how to containerize a simple frontend web application using Docker and manage it using Docker Compose.

The application is a responsive webpage called **Container Learning Hub**. It introduces basic Docker concepts through a simple interface containing three sections:

- Docker Images
- Docker Containers
- Docker Compose

The project demonstrates building custom Docker images, running containers, updating an application, and managing the application lifecycle using Docker Compose.

## 2. Technologies Used

- Docker
- Docker Compose
- Nginx
- HTML
- CSS
- JavaScript

## 3. Project Structure

```text
Docker-Advanced/
│
├── index.html
├── style.css
├── script.js
├── Dockerfile
├── docker-compose.yml
```

## 4. Application Overview

The frontend application contains:

- A welcome section introducing the Container Learning Hub.
- Three cards explaining Docker Images, Containers and Docker Compose.
- An interactive Explore Docker button.
- Responsive styling for different screen sizes.

The application was tested locally before creating the Docker image.

## 5. Dockerfile

The Dockerfile uses the lightweight Nginx Alpine image as its base image.

```dockerfile
FROM nginx:1.29-alpine

WORKDIR /usr/share/nginx/html

COPY index.html .
COPY style.css .
COPY script.js .

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
```

### Dockerfile Instructions

- `FROM`: Specifies the base image.
- `WORKDIR`: Sets the working directory inside the container.
- `COPY`: Copies application files into the container.
- `EXPOSE`: Documents the port used by the application.
- `CMD`: Starts the Nginx server in the foreground.

## 6. Building the Docker Image

Build the first version of the custom image:

```bash
docker build -t docker-advanced-app:v1 .
```

Verify the image:

```bash
docker images docker-advanced-app
```

## 7. Running the Docker Container

Run the first version:

```bash
docker run -d --name docker-advanced-container -p 8082:80 docker-advanced-app:v1
```

Check running containers:

```bash
docker ps
```

Access the application:

```text
http://localhost:8082
```

The application was successfully accessed through the browser.

## 8. Updating the Application

The application heading was modified to display:

**Container Learning Hub - V2**

A new Docker image was built:

```bash
docker build -t docker-advanced-app:v2 .
```

Run the updated version:

```bash
docker run -d --name docker-advanced-container-v2 -p 8082:80 docker-advanced-app:v2
```

Verify the updated application in the browser:

```text
http://localhost:8082
```

This demonstrates how application changes can be included in a newly built Docker image.

## 9. Docker Compose Configuration

The `docker-compose.yml` file defines the web application service.

```yaml
services:
  web:
    build:
      context: .
      dockerfile: Dockerfile
    image: docker-advanced-app:compose
    ports:
      - "8082:80"
    restart: unless-stopped
```

### Configuration Explanation

- `services`: Defines the application services.
- `web`: Name of the web application service.
- `build`: Specifies the Docker build configuration.
- `context`: Uses the current directory as the build context.
- `dockerfile`: Specifies the Dockerfile.
- `image`: Names the resulting Docker image.
- `ports`: Maps host port 8082 to container port 80.
- `restart`: Restarts the container unless it has been explicitly stopped.

Environment variables were not required because this is a static frontend application served by Nginx.

## 10. Running the Application Using Docker Compose

Validate the Compose configuration:

```bash
docker compose config
```

Build the image and start the service:

```bash
docker compose up --build -d
```

Check the service status:

```bash
docker compose ps
```

View application logs:

```bash
docker compose logs web
```

Stop the service:

```bash
docker compose stop
```

Start the stopped service:

```bash
docker compose start
```

Restart the service:

```bash
docker compose restart
```

Stop and remove the containers and default network:

```bash
docker compose down
```

Verify that no Compose containers remain:

```bash
docker compose ps -a
```

## 11. Important Docker Commands

| Command | Purpose |
|---|---|
| `docker images` | Lists available Docker images |
| `docker build` | Builds a Docker image |
| `docker run` | Creates and starts a container |
| `docker ps` | Lists running containers |
| `docker ps -a` | Lists all containers |
| `docker stop` | Stops a container |
| `docker rm` | Removes a container |
| `docker rmi` | Removes an image |
| `docker logs` | Displays container logs |
| `docker compose config` | Validates Compose configuration |
| `docker compose up --build -d` | Builds and starts Compose services |
| `docker compose ps` | Displays Compose service status |
| `docker compose logs web` | Displays web service logs |
| `docker compose stop` | Stops Compose services |
| `docker compose start` | Starts stopped Compose services |
| `docker compose restart` | Restarts Compose services |
| `docker compose down` | Stops and removes Compose containers and networks |

## 12. Conclusion

This project demonstrates the complete process of containerizing a frontend application using Docker and managing it through Docker Compose. It covers creating a Dockerfile, building and tagging custom images, running containers, updating application versions, configuring Docker Compose, checking logs, restarting services and cleaning up containers and networks.
The application was successfully built, executed, updated and accessed through the browser using both standalone Docker containers and Docker Compose.