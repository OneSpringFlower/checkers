# Checkers Web Application

A two-player checkers web application built as a practical introduction to backend development with Java and Spring Boot.

The project focused on two primary challenges:

- Designing a server-authoritative game engine in Java
- Implementing real-time communication using Spring Boot, REST, WebSocket, and STOMP

### Screenshots
<img src="images/static.png" alt="Board at the start of a game" width="100%">
<img src="images/played-game.png" alt="Game won, with kings on the board" width="49%">

## Features

- Two-player private lobbies
- Automatically generated lobby codes
- Real-time board synchronization
- Server-side move validation
- Mandatory captures
- Checkers promotion
- Opposite board perspectives for both players
- Game-result notifications
- Session restoration after refreshing the page

## Technology

### Frontend

- HTML
- CSS
- Vanilla JavaScript
- STOMP.js

### Backend

- Java 21
- Spring Boot
- REST endpoints for lobby management
- WebSocket and STOMP for real-time game updates
- Maven

## Running the Application

### Requirements

- Java 21
- A modern web browser
- Python 3 or another local HTTP server for serving the frontend

Maven does not need to be installed separately because the repository includes the Maven Wrapper.

### Start the backend

From the repository root:

```bash
cd checkers
./mvnw spring-boot:run
```

The backend will start at:

```text
http://localhost:8080
```

### Start the frontend

Open another terminal in the repository root:

```bash
python3 -m http.server 5500
```

Then open:

```text
http://localhost:5500
```

## Playing the Game

When the application loads, it creates a private lobby and displays its three-digit code.

To begin a game:

1. The first player sends their lobby code to another player through an external communication channel.
2. The second player selects **Join lobby** and enters that code.
3. Both players are connected to the same match, and the board is displayed from each player’s perspective.

The application does not provide public matchmaking.

## Making Moves

Select one of your pieces to display its available moves. Select a highlighted destination to submit the move.

Moves are validated by the backend before the board state is updated. If a capture is available, capturing is mandatory, and pieces without a valid capture cannot be moved.

## Rules

The application is based on English draughts, also known as American checkers:

- (Changed) Pieces move diagonally on _light_ squares.
- Regular pieces move and capture forward.
- Captures are mandatory.
- A piece reaching the opposite end of the board becomes a king.
- Kings may move and capture in either direction.

More information is available on the [Checkers Wikipedia page](https://en.wikipedia.org/wiki/Checkers).

## Current Limitations

- No automatic matchmaking
- No spectators
- No draw offers or automatic draw detection
- No resignation option
- The game currently ends only when one player has no pieces remaining
- Game and lobby data are stored in memory and are lost when the backend restarts
- Lobby cleanup is not implemented; abandoned and completed lobbies remain in memory until the backend restarts

## Architecture

Lobby creation, joining, and session restoration use REST requests.

Moves and board updates use a persistent STOMP-over-WebSocket connection:

```text
Player action
    ↓
Spring WebSocket controller
    ↓
Lobby service
    ↓
Game engine validation
    ↓
Updated board broadcast to both players
```

The backend owns the authoritative board state. The frontend displays that state and sends requested actions but does not determine whether moves are legal.

## License

This project is licensed under the MIT License. See [LICENSE](LICENSE) for details.