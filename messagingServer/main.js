const WebSocket = require('ws');

const port = process.env.PORT || 8082;
const wss = new WebSocket.WebSocketServer({ port }, () => {
    console.log(`Signalling server is now listening on port ${port}`);
})

const clients = {};

wss.on('connection', function connection(ws) {
    const clientId = generateUniqueID();
    clients[clientId] = ws;

    ws.on('error', console.error);

    ws.on('message', function message(data) {
        const dataObj = JSON.parse(data);
        let { payload, destID } = dataObj;
        let recipientWs = clients[destID];
        if (recipientWs && recipientWs.readyState === WebSocket.OPEN) {
            recipientWs.send(payload);
        }
    });

    ws.on('close', function () {
        delete clients[clientId];
        console.log('Client disconnected');
        console.log(`Total connected clients: ${Object.keys(clients).length}`);
    });

    ws.send('Connection established. Your client ID is ' + clientId);
});

function generateUniqueID() {
    return Math.random().toString(36).slice(2, 9);
}

