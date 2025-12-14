function loadMessages() {
    fetch('chat')
        .then(r => r.json())
        .then(messages => {
            const container = document.querySelector('#messages');
            container.innerHTML = messages.map(msg => {
                const isMine = msg.senderId === mySessionId;
                const sideClass = isMine ? 'msg-right' : 'msg-left';
                const senderName = isMine ? '我' : '用户' + msg.senderId.substring(0, 8);

                return `<div class="${sideClass}">
                            <div class="msg-bubble">${senderName}: ${msg.text}</div>
                        </div>`;
            }).join('');
            container.scrollTop = container.scrollHeight;
        });
}

document.querySelector('#msgForm').addEventListener('submit', function(e) {
    e.preventDefault();
    const msg = document.querySelector('#msgInput').value;
    if (!msg.trim()) return;

    fetch('chat', {
        method: 'POST',
        headers: {'Content-Type': 'application/x-www-form-urlencoded'},
        body: 'msg=' + encodeURIComponent(msg)
    })
        .then(r => r.json())
        .then(() => {
            document.querySelector('#msgInput').value = '';
            loadMessages();
        });
});

loadMessages();
setInterval(loadMessages, 2000);