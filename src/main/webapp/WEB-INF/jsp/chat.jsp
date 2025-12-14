<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page isELIgnored="false" %>
<!DOCTYPE html>
<html>
<head>
    <title>在线聊天室</title>
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }

        body {
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            background: #f0f2f5;
            display: flex;
            flex-direction: column;
            height: 100vh;
        }

        .header {
            background: #667eea;
            color: white;
            padding: 15px 20px;
            display: flex;
            justify-content: space-between;
            align-items: center;
            box-shadow: 0 2px 5px rgba(0,0,0,0.1);
        }

        .header h1 {
            font-size: 24px;
        }

        .header-info {
            display: flex;
            align-items: center;
            gap: 15px;
        }

        .logout-btn {
            background: #ff4757;
            color: white;
            border: none;
            padding: 8px 16px;
            border-radius: 5px;
            cursor: pointer;
            font-size: 14px;
            transition: background 0.3s;
        }

        .logout-btn:hover {
            background: #ff3838;
        }

        #messages {
            flex: 1;
            overflow-y: auto;
            padding: 20px;
            background: white;
            margin: 20px;
            border-radius: 10px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
        }

        .msg-left, .msg-right, .msg-system {
            margin: 10px 0;
            display: flex;
            align-items: flex-start;
        }

        .msg-right {
            justify-content: flex-end;
        }

        .msg-system {
            justify-content: center;
        }

        .msg-bubble {
            max-width: 70%;
            padding: 10px 15px;
            border-radius: 10px;
            word-wrap: break-word;
            font-size: 15px;
            line-height: 1.4;
        }

        .msg-left .msg-bubble {
            background: #e9ecef;
            color: #333;
        }

        .msg-right .msg-bubble {
            background: #667eea;
            color: white;
        }

        .msg-system .msg-bubble {
            background: #f8f9fa;
            color: #6c757d;
            font-size: 13px;
            padding: 5px 15px;
            border: 1px solid #dee2e6;
        }

        .private-label {
            color: #ff6b6b;
            font-weight: bold;
            margin-right: 5px;
        }

        .input-area {
            background: white;
            padding: 15px 20px;
            margin: 0 20px 20px;
            border-radius: 10px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
            display: flex;
            gap: 10px;
            align-items: center;
        }

        #receiverSelect {
            padding: 10px;
            border: 2px solid #e9ecef;
            border-radius: 5px;
            font-size: 14px;
            min-width: 120px;
            background: white;
        }

        #msgInput {
            flex: 1;
            padding: 10px;
            border: 2px solid #e9ecef;
            border-radius: 5px;
            font-size: 14px;
            transition: border-color 0.3s;
        }

        #msgInput:focus {
            outline: none;
            border-color: #667eea;
        }

        button[type="submit"] {
            background: #667eea;
            color: white;
            border: none;
            padding: 10px 20px;
            border-radius: 5px;
            cursor: pointer;
            font-size: 14px;
            font-weight: bold;
            transition: background 0.3s;
        }

        button[type="submit"]:hover {
            background: #5568d3;
        }

        button[type="submit"]:disabled {
            background: #ccc;
            cursor: not-allowed;
        }

        .user-count {
            font-size: 14px;
            opacity: 0.9;
        }

        /* 滚动条美化 */
        #messages::-webkit-scrollbar {
            width: 8px;
        }

        #messages::-webkit-scrollbar-track {
            background: #f1f1f1;
            border-radius: 10px;
        }

        #messages::-webkit-scrollbar-thumb {
            background: #667eea;
            border-radius: 10px;
        }

        #messages::-webkit-scrollbar-thumb:hover {
            background: #5568d3;
        }
    </style>
</head>
<body>
<div class="header">
    <h1>💬 在线聊天室 2.0</h1>
    <div class="header-info">
        <span class="user-count">在线用户: <span id="onlineCount">0</span></span>
        <span>欢迎，${myUsername}</span>
        <button class="logout-btn" onclick="location.href='${pageContext.request.contextPath}/logout'">退出</button>
    </div>
</div>

<div id="messages"></div>

<div class="input-area">
    <select id="receiverSelect">
        <option value="all">所有人</option>
    </select>
    <input type="text" id="msgInput" placeholder="说点什么..." maxlength="500" required>
    <button type="submit" onclick="sendMessage()">发送</button>
</div>

<script>
    // 从EL表达式获取数据
    const mySessionId = '${mySessionId}';
    const myUsername = '${myUsername}';
    const contextPath = '${pageContext.request.contextPath}';

    // 定时器ID
    let messageTimer, userTimer, heartbeatTimer;

    // 初始化
    window.onload = function() {
        loadMessages();
        loadUsers();
        sendHeartbeat();

        messageTimer = setInterval(loadMessages, 2000);
        userTimer = setInterval(loadUsers, 5000);
        heartbeatTimer = setInterval(sendHeartbeat, 5000);

        // 绑定回车键
        document.getElementById('msgInput').addEventListener('keypress', function(e) {
            if (e.key === 'Enter') {
                sendMessage();
            }
        });
    };

    // 加载消息
    function loadMessages() {
        fetch(contextPath + '/chat')
            .then(r => {
                if (r.status === 401) {
                    location.href = contextPath + '/login';
                    return;
                }
                return r.json();
            })
            .then(messages => {
                if (!messages) return;

                const container = document.getElementById('messages');
                container.innerHTML = messages.map(msg => {
                    const isMine = msg.senderId === mySessionId;
                    const isSystem = msg.type === 1;
                    const isPrivate = msg.type === 2;

                    let sideClass = 'msg-left';
                    if (isSystem) sideClass = 'msg-system';
                    else if (isMine) sideClass = 'msg-right';

                    const senderName = isMine ? '我' : (msg.senderName || '匿名');
                    const privateLabel = isPrivate ? '<span class="private-label">[私聊]</span>' : '';

                    return `<div class="${sideClass}">
                                    <div class="msg-bubble">${privateLabel}${senderName}: ${msg.text}</div>
                                </div>`;
                }).join('');

                container.scrollTop = container.scrollHeight;
            })
            .catch(err => console.error('加载消息失败:', err));
    }

    // 加载在线用户列表
    function loadUsers() {
        fetch(contextPath + '/users')
            .then(r => {
                if (r.status === 401) {
                    location.href = contextPath + '/login';
                    return;
                }
                return r.json();
            })
            .then(users => {
                if (!users) return;

                const select = document.getElementById('receiverSelect');
                const currentValue = select.value;

                // 保留"所有人"选项
                let html = '<option value="all">所有人</option>';
                users.forEach(user => {
                    if (user.sessionId !== mySessionId) {
                        const selected = user.sessionId === currentValue ? 'selected' : '';
                        html += `<option value="${user.sessionId}" ${selected}>${user.username}#${user.displayId}</option>`;
                    }
                });

                select.innerHTML = html;
                document.getElementById('onlineCount').textContent = users.length;
            })
            .catch(err => console.error('加载用户列表失败:', err));
    }

    // 发送心跳
    function sendHeartbeat() {
        fetch(contextPath + '/heartbeat')
            .then(r => {
                if (r.status === 401) {
                    location.href = contextPath + '/login';
                }
            })
            .catch(err => console.error('心跳失败:', err));
    }

    // 发送消息
    function sendMessage() {
        const input = document.getElementById('msgInput');
        const receiverSelect = document.getElementById('receiverSelect');
        const text = input.value.trim();

        if (!text) {
            input.focus();
            return;
        }

        const sendBtn = document.querySelector('button[type="submit"]');
        sendBtn.disabled = true;

        const formData = new URLSearchParams();
        formData.append('msg', text);
        formData.append('receiverId', receiverSelect.value);

        fetch(contextPath + '/chat', {
            method: 'POST',
            headers: {'Content-Type': 'application/x-www-form-urlencoded'},
            body: formData
        })
            .then(r => {
                if (r.ok) {
                    input.value = '';
                    loadMessages(); // 立即刷新
                }
            })
            .catch(err => console.error('发送消息失败:', err))
            .finally(() => {
                sendBtn.disabled = false;
                input.focus();
            });
    }

    // 页面关闭时清理（可选）
    window.onbeforeunload = function() {
        clearInterval(messageTimer);
        clearInterval(userTimer);
        clearInterval(heartbeatTimer);
    };
</script>
</body>
</html>