<%@ page contentType="text/html; charset=UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <title>在线聊天室</title>
    <link rel="stylesheet" type="text/css" href="Style.css">
</head>
<body>
    <h1>在线聊天室</h1>
    <div id="messages">加载中...</div>
    <form id="msgForm">
        <input type="text" id="msgInput" placeholder="说点什么..." required style="width: 300px;">
        <button type="submit">发送</button>
    </form>
    <script>
        const mySessionId = '<%= session.getId() %>';
    </script>
    <script src="JavaScript.js"></script>
</body>
</html>