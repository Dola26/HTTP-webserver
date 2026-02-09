# HTTP Webserver

A custom multithreaded HTTP web server implementation in Java, featuring middleware chain architecture, request handling with timeouts, and basic routing capabilities.

## Features

- **Multithreaded Request Handling**: Utilizes a fixed thread pool (10 threads) to handle concurrent client connections efficiently
- **Middleware Chain Pattern**: Implements a flexible middleware architecture for request/response processing
- **Built-in Middleware**:
  - Timing Middleware: Tracks request execution time
  - Logging Middleware: Logs HTTP requests for debugging and monitoring
  - Routing Middleware: Routes requests to appropriate handlers
- **Timeout Management**:
  - Socket read timeout (5 seconds)
  - Handler execution timeout (10 seconds)
- **Basic HTTP Routing**: Supports multiple endpoints with custom responses
- **Error Handling**: Graceful error handling with appropriate HTTP status codes

## Technology Stack

- **Java 21**
- **Spring Boot 4.0.1**
- **Maven** for dependency management

## Project Structure

```
src/
└── main/
    └── java/
        └── com/dola/webserver/
            ├── middleware/
            │   ├── mainServer.java           # Main server entry point
            │   ├── HttpRequest.java          # HTTP request wrapper
            │   ├── HttpResponse.java         # HTTP response wrapper
            │   ├── Middleware.java           # Middleware interface
            │   ├── Chain.java                # Chain interface
            │   ├── MiddlewareChain.java      # Middleware chain implementation
            │   ├── LoggingMiddleware.java    # Logging middleware
            │   ├── TimmingMiddleware.java    # Timing middleware
            │   └── RoutingMiddleware.java    # Routing middleware
            ├── MyFirstServer.java            # Basic server implementation
            ├── MyFirstMultithreadedServer.java # Multithreaded server version
            ├── Routing.java                  # Routing utilities
            └── WebserverApplication.java     # Spring Boot application
```

## Available Endpoints

- `GET /` - Welcome page
- `GET /about` - About page
- `GET /contact` - Contact information
- `GET /slow` - Endpoint that tests timeout handling (sleeps for 15 seconds)

## Getting Started

### Prerequisites

- Java 21 or higher
- Maven 3.x

### Installation

1. Clone the repository:
```bash
git clone https://github.com/Dola26/Http-Webserver.git
cd Http-Webserver
```

2. Build the project:
```bash
mvn clean install
```

### Running the Server

Run the main server class:
```bash
mvn exec:java -Dexec.mainClass="com.dola.webserver.middleware.mainServer"
```

Or compile and run directly:
```bash
javac src/main/java/com/dola/webserver/middleware/*.java
java com.dola.webserver.middleware.mainServer
```

The server will start on port `8080`.

### Testing the Server

Open your browser or use curl to test the endpoints:

```bash
# Welcome page
curl http://localhost:8080/

# About page
curl http://localhost:8080/about

# Contact page
curl http://localhost:8080/contact

# Test timeout handling
curl http://localhost:8080/slow
```

## Middleware Architecture

The server implements a chain of responsibility pattern for middleware:

1. **TimmingMiddleware**: Measures and logs request execution time
2. **LoggingMiddleware**: Logs incoming HTTP requests
3. **RoutingMiddleware**: Routes requests to appropriate handlers

Each middleware can:
- Process the request/response
- Pass control to the next middleware in the chain
- Short-circuit the chain by not calling `chain.next()`

## Error Handling

The server handles various error scenarios:
- **408 Request Timeout**: When socket read operation exceeds 5 seconds
- **500 Internal Server Error**: When handler execution exceeds 10 seconds or throws an exception
- **404 Not Found**: When requested path doesn't match any route

## Development Versions

The project includes multiple server implementations showing evolution:
1. `MyFirstServer.java` - Basic single-threaded server
2. `MyFirstMultithreadedServer.java` - Multithreaded version
3. `mainServer.java` - Full-featured server with middleware and timeouts

## License

This project is available for educational purposes.

## Author

Dola Pavankumar Kabotula
