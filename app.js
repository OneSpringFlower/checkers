// -----
// DECLARATION 
// -----

let state = [
        [null, "black", null, "black", null, "black", null, "black"],
        ["black", null, "black", null, "black", null, "black", null],
        [null, "black", null, "black", null, "black", null, "black"],
        [null, null, null, null, null, null, null, null],
        [null, null, null, null, null, null, null, null],
        ["white", null, "white", null, "white", null, "white", null],
        [null, "white", null, "white", null, "white", null, "white"],
        ["white", null, "white", null, "white", null, "white", null],
];

const joinButton = document.querySelector('.join_button');
let insertedElementPresent = false;

const typeConvert = {
    0: null,
    1: "white",
    2: "black",
    3: "king white",
    4: "king black"
};

let playerSide = 1;
let lobbyId;
let playerToken;

const cells = document.querySelectorAll("board-cell");
let pieceCoord = [0, 0];

// -----
// CONNECTION 
// ----

function saveSession() {
    localStorage.setItem("lobbyId", lobbyId);
    localStorage.setItem("playerSide", playerSide);
    localStorage.setItem("playerToken", playerToken);
}

function clearSession() {
    localStorage.removeItem("lobbyId");
    localStorage.removeItem("playerSide");
    localStorage.removeItem("playerToken");
}

async function setupSession() {
    const savedLobby = localStorage.getItem("lobbyId");
    const savedSide = localStorage.getItem("playerSide");
    const savedToken = localStorage.getItem("playerToken");

    if (!savedLobby || !savedSide || !savedToken) {
        clearSession();
        createLobby();
        return;
    }

    lobbyId = Number(savedLobby);
    playerSide = Number(savedSide);
    playerToken = savedToken;

    updateLobbyText(lobbyId);

    if (!stompClient.active) {
        stompClient.activate();
    }

    const response = await fetch("http://localhost:8080/rejoinLobby", {
        method: "POST",
        body: lobbyId.toString()
    });

    const data = await response.json();

    if (!data.success) {
        clearSession();
        createLobby();
        return;
    }

    updateState(data.board);
    renderBoard();
}

let lobbySubscription;

function connectWebSocket(){
    lobbySubscription = stompClient.subscribe('/lobby/' + lobbyId, (moveResponse) => {
        let wsData = JSON.parse(moveResponse.body);

        if (wsData.success){
            updateState(wsData.board);
            renderBoard();

            if (wsData.sideWon == typeConvert[playerSide]){
                showWin();
            }
            else if(wsData.sideWon != "none"){
                showDefeat();
            }
        }

        console.log(wsData.success, wsData.message);
    });
}

const stompClient = new StompJs.Client({
    brokerURL: 'ws://localhost:8080/checkers',
    reconnectDelay: 0
});

stompClient.onConnect = (frame) => {
    console.log('Connected: ' + frame);

    connectWebSocket();
};

// -----
// HELPERS 
// -----

function updateLobbyText(lobbyId){
    const lobbyId_text = document.querySelector("#lobby_info");
    lobbyId_text.innerHTML = "Your lobby: " + lobbyId;
}

function coord(row, col){
    return (row + col * 8);
}

async function activateButton(){
    const button = document.querySelector(".confirm");
    button.addEventListener("click", joinLobby);
}

function removeOptions(){
    options = document.querySelectorAll("game-option");
    options.forEach(element => {
        element.remove()
    });
}

function clearSelected(){
    options = document.querySelectorAll(".selected");
    options.forEach(element => {
        element.classList.remove("selected");
    });
}

function opponentOf(player){
    return typeConvert[Math.abs(player - 3)]
}

function isOpponent(piece){
    if(piece == null) return;

    const opponent = opponentOf(playerSide);
    if (piece == opponent || piece == "king " + opponent ) return true;

    return false;
}
// -----
// NOTIFICATIONS 
// -----

async function showWin(){
    const winAlert = document.querySelector('.win-alert');

    winAlert.classList.add("active");
    await new Promise(r => setTimeout(r, 1500));
    
    winAlert.classList.remove("active");
}

async function showDefeat(){
    const defeatAlert = document.querySelector('.defeat-alert');

    defeatAlert.classList.add("active");
    await new Promise(r => setTimeout(r, 1500));
    
    defeatAlert.classList.remove("active");
}

// -----
// MANAGING LOBBIES 
// -----

async function createLobby(){
    const response = await fetch("http://localhost:8080/createLobby", {
        method: "POST"
    });
    const data = await response.json();
    lobbyId = data.lobbyId;
    playerSide = data.player;
    playerToken = data.playerToken;

    updateLobbyText(lobbyId);
    stompClient.activate();

    saveSession();
}

async function joinLobby(event){
        event.preventDefault();

        // Joining lobby
        const lobbyField = document.querySelector("#lobby_field");
        const requestedLobbyId = lobbyField.value;
        
        const input_section = document.querySelector(".input_section");

        if (requestedLobbyId) {
            const response = await fetch("http://localhost:8080/joinLobby", {
                method: "POST",
                body: requestedLobbyId
            });
            const restData = await response.json();

            if (restData.success){
                lobbyId = restData.lobbyId;
                playerSide = restData.player;
                playerToken = restData.playerToken;

                if (lobbySubscription) {
                    lobbySubscription.unsubscribe();
                }

                // Receive moves
                connectWebSocket();

                updateState(restData.board);
                renderBoard();

                updateLobbyText(lobbyId);

                input_section.remove();
                insertedElementPresent = false;

                saveSession();
                renderBoard();
            }
        }
}


// -----
// LOOKING FOR POSSIBLE MOVES
// -----

function playerHasCapture(player) {
    for (let row = 0; row < 8; row++) {
        for (let col = 0; col < 8; col++) {
            const piece = state[row][col];

            if (pieceHasCapture(row, col, player)) {
                return true;
            }
        }
    }

    return false;
}

function pieceHasCapture(row, col, player) {
    const piece = state[row][col];

    if (!piece) return false;

    if (piece === "white" && "white" === typeConvert[playerSide]) {
        return canCapture(row, col, -1, -1) ||
               canCapture(row, col, -1, 1);
    } else if (piece === "black" && "black" === typeConvert[playerSide]) {
        return canCapture(row, col, 1, -1) ||
               canCapture(row, col, 1, 1);
    }

    if (piece === typeConvert[player + 2]) {
        return canCapture(row, col, -1, -1) ||
               canCapture(row, col, -1, 1) ||
               canCapture(row, col, 1, -1) ||
               canCapture(row, col, 1, 1);
    }

    return false;
}

function canCapture(row, col, rowDir, colDir) {
    const enemyRow = row + rowDir;
    const enemyCol = col + colDir;

    const landingRow = row + 2 * rowDir;
    const landingCol = col + 2 * colDir;

    if (!insideBoard(enemyRow, enemyCol) || !insideBoard(landingRow, landingCol)) {
        return false;
    }

    const piece = state[row][col];
    const enemy = state[enemyRow][enemyCol];

    return isOpponent(enemy) && !state[landingRow][landingCol];
}

function insideBoard(row, col) {
    return row >= 0 && row < 8 && col >= 0 && col < 8;
}


// -----
// RENDERING BOARD 
// -----


function renderBoard() {
    cells.forEach(cell => {
        cell.innerHTML = "";
    });

    const isReversed = playerSide === 2;

    for (let row = 0; row < 8; row++) {
        for (let col = 0; col < 8; col++) {
            if (!state[row][col]) continue;

            const piece = document.createElement("game-piece");
            piece.className = state[row][col];

            const displayRow = isReversed ? 7 - row : row;
            const displayCol = isReversed ? 7 - col : col;

            cells[coord(displayRow, displayCol)].appendChild(piece);
        }
    }
}

function updateState(board){
    for (let row = 0; row < 8; row++) {
            for (let col = 0; col < 8; col++) {
                piece = board[row][col];

                
                state[row][col] = typeConvert[piece];
            }
        }
}

function switchSides(){
    playerSide == 1? playerSide = 2 : playerSide = 1;

    renderBoard();
}

// -----
// MOVE HELPERS 
// -----

function movePossible(fromRow, fromCol, dRow, dCol) {
    const toRow = fromRow + dRow;
    const toCol = fromCol + dCol;

    return (
        insideBoard(toRow, toCol) &&
        !playerHasCapture(playerSide) &&
        cells[coord(toRow, toCol)].childElementCount === 0
    );
}

function capturePossible(fromRow, fromCol, dRow, dCol) {
    const midRow = fromRow + dRow;
    const midCol = fromCol + dCol;
    const toRow = fromRow + dRow * 2;
    const toCol = fromCol + dCol * 2;

    if (!insideBoard(toRow, toCol)) return false;

    const middlePiece = cells[coord(midRow, midCol)].querySelector("game-piece");
    const landingCell = cells[coord(toRow, toCol)];

    return (
        landingCell.childElementCount === 0 &&
        middlePiece?.classList.contains(opponentOf(playerSide))
    );
}

// ----
// MOVES
// ----

function sendMove(fromRow, fromCol, toRow, toCol, playerSide, lobbyId, playerToken){
    stompClient.publish({
        destination: "/app/move",
        body: JSON.stringify({
            fromRow: fromRow,
            fromCol: fromCol,
            toRow: toRow,
            toCol: toCol,
            playerSide: playerSide,
            lobbyId: lobbyId,
            playerToken: playerToken
        })
    })
}

document.querySelectorAll("board-cell")
    .forEach(cell => {
        cell.addEventListener("click", () => {
            const row = Number(cell.dataset.row) - 1;
            const col = Number(cell.dataset.col) - 1;

            if (cell.childElementCount > 0){
                if (cell.children[0]?.tagName === "GAME-OPTION"){
                    removeOptions();
                    clearSelected();

                    sendMove(
                        pieceCoord[0],
                        pieceCoord[1],
                        row,
                        col,
                        playerSide,
                        lobbyId,
                        playerToken
                    );

                } else{
                    removeOptions();
                    clearSelected();

                    if (cell.children[0].classList.contains(typeConvert[playerSide])){
                        pieceCoord = [row, col];
                        cell.children[0].classList.add("selected");

                        [[movePossible,    -1, -1, 1],
                        [movePossible,    -1,  1, 1],
                        [capturePossible, -1, -1, 2],
                        [capturePossible, -1,  1, 2]].forEach(([check, dRow, dCol, distance]) => {
                            if (!check(row, col, dRow, dCol)) return;

                            const option = document.createElement("game-option");
                            cells[coord(row + dRow * distance, col + dCol * distance)].appendChild(option);
                        });

                        if (cell.children[0].classList.contains("king")){
                            [[movePossible,    1, -1, 1],
                            [movePossible,    1,  1, 1],
                            [capturePossible, 1, -1, 2],
                            [capturePossible, 1,  1, 2]].forEach(([check, dRow, dCol, distance]) => {
                                if (!check(row, col, dRow, dCol)) return;

                                const option = document.createElement("game-option");
                                cells[coord(row + dRow * distance, col + dCol * distance)].appendChild(option);
                            });
                        }
                    }
                }
            }
        })
    })

joinButton.addEventListener("click", () => {
    if (!insertedElementPresent){
        joinButton.insertAdjacentHTML(
            "afterend",
            
            `<div class="input_section">
                <input type="number"
                    id="lobby_field"
                    maxlength="3"
                    placeholder="code">
                <button class="confirm" type = "button">✓</button>
            </div>`
        );

        activateButton();
        insertedElementPresent = true;
    }
})

renderBoard();
setupSession();
