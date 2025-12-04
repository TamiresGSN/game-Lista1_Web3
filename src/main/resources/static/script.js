let socket;
let myPlayerId = 0;
const boardEl = document.getElementById('board');
const statusEl = document.getElementById('status');

function connect() {
    socket = new WebSocket("ws://localhost:8080/ws/game");
    
    socket.onmessage = function(event) {
        const data = JSON.parse(event.data);
        handleMessage(data);
    };

    socket.onclose = function() {
        statusEl.innerText = "Desconectado.";
        document.getElementById('btnConnect').style.display = 'inline';
    };

    document.getElementById('btnConnect').style.display = 'none';
}

function handleMessage(data) {
    if (data.type === 'WAIT') {
        statusEl.innerText = data.msg;
        myPlayerId = data.player;
    } 
    else if (data.type === 'START') {
        statusEl.innerText = data.msg;
        myPlayerId = data.player;
        document.getElementById('btnRestart').style.display = 'inline';
    } 
    else if (data.type === 'UPDATE') {
        renderBoard(data.board);
        document.getElementById('score1').innerText = data.s1;
        document.getElementById('score2').innerText = data.s2;
        
        if (data.turn === myPlayerId) {
            statusEl.innerText = "Sua vez! (" + (myPlayerId === 1 ? "Vertical" : "Horizontal") + ")";
        } else {
            statusEl.innerText = "Aguardando oponente...";
        }
    } 
    else if (data.type === 'ERROR') {
        alert(data.msg);
    }
}

function renderBoard(board) {
    boardEl.innerHTML = '';
    for (let r = 0; r < 8; r++) {
        for (let c = 0; c < 8; c++) {
            let cell = document.createElement('div');
            cell.className = 'cell';
            
            if (board[r][c] === 1) cell.classList.add('p1');
            if (board[r][c] === 2) cell.classList.add('p2');
            if (board[r][c] === 3) { cell.innerText = 'X'; cell.classList.add('captured-p1'); }
            if (board[r][c] === 4) { cell.innerText = 'X'; cell.classList.add('captured-p2'); }

            cell.onclick = () => sendMove(r, c);
            boardEl.appendChild(cell);
        }
    }
}

function sendMove(r, c) {
    if (socket && socket.readyState === WebSocket.OPEN) {
        socket.send(JSON.stringify({ type: 'MOVE', row: r, col: c }));
    }
}

function restart() {
    if (socket) socket.send(JSON.stringify({ type: 'RESTART' }));
}