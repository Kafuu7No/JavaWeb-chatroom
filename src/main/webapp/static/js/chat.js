let currentTarget = "ALL";
let messageCount = 0;
let latestMessages = [];

setInterval(fetchData, 1000);
fetchData();

function fetchData() {
    fetch(ctx + '/chatAction')
        .then(response => {
            if (response.status === 401) {
                window.location.href = ctx + '/login';
                return;
            }
            return response.json();
        })
        .then(data => {
            if (!data) return;
            renderUsers(Array.from(data.users || []), data.count || 0);
            renderMessages(data.messages || []);
        })
        .catch(err => console.error('fetchData error:', err));
}

function renderUsers(users, count) {
    document.getElementById('user-count').innerText = count;
    const ul = document.getElementById('user-list-ul');
    const select = document.getElementById('target-select');

    let ulHtml =
        "<li onclick=\"selectUser('ALL')\" class=\"" +
        (currentTarget === 'ALL' ? 'active' : '') +
        "\"><div class=\"status-dot\" style=\"background:orange\"></div> 群聊 (所有人)</li>";

    users.forEach(u => {
        if (u !== currentUser) {
            ulHtml +=
                "<li onclick=\"selectUser('" + escapeHtml(u) + "')\" class=\"" +
                (currentTarget === u ? 'active' : '') +
                "\"><div class=\"status-dot\"></div> " +
                escapeHtml(u) +
                "</li>";
        }
    });

    ul.innerHTML = ulHtml;

    let selHtml = '<option value="ALL">所有人</option>';
    users.forEach(u => {
        if (u !== currentUser) {
            selHtml += '<option value="' + escapeHtml(u) + '">' + escapeHtml(u) + '</option>';
        }
    });
    select.innerHTML = selHtml;
    select.value = currentTarget;
    select.onchange = function() {
        selectUser(this.value);
    }
}

function renderMessages(messages) {
    const box = document.getElementById('msg-box');
    if (!box) return;

    if (messages.length === messageCount) return;

    let html = '';
    messages.forEach(msg => {
        if (msg.isSystem) {
            html += '<div style="text-align:center;color:#666;margin:8px 0;font-size:13px;">' + escapeHtml(msg.content) + '</div>';
            return;
        }
        const isSelf = msg.sender === currentUser;
        const alignClass = isSelf ? 'self' : 'other';
        const privateBadge = msg.isPrivate ? '<span class="private-tag">[私聊]</span> ' : '';
        let bubble = '<div class="bubble">' + privateBadge + escapeHtml(msg.content) + '</div>';
        html += '<div class="message ' + alignClass + '">' + bubble + '<div class="msg-info">' + escapeHtml(msg.sender) + ' ' + escapeHtml(msg.time) + '</div></div>';
    });

    box.innerHTML = html;
    box.scrollTop = box.scrollHeight;
    messageCount = messages.length;
    latestMessages = messages;
}

function selectUser(user) {
    currentTarget = user;
    const select = document.getElementById('target-select');
    if (select) select.value = user;
}

function sendMessage() {
    const input = document.getElementById('msg-input');
    const content = input.value;
    if (!content || !content.trim()) return;

    const params = new URLSearchParams();
    params.append('content', content.trim());
    params.append('receiver', currentTarget || 'ALL');

    fetch(ctx + '/chatAction', {
        method: 'POST',
        headers: {'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8'},
        body: params
    }).then(() => {
        input.value = '';
        // 立即拉取一次，尽量缩短延迟
        fetchData();
    }).catch(err => console.error('sendMessage error', err));
}

function handleEnter(e) {
    if (e.key === 'Enter') {
        e.preventDefault();
        sendMessage();
    }
}

function escapeHtml(str) {
    if (!str) return '';
    return String(str).replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;').replace(/"/g,'&quot;');
}

window.addEventListener('unload', function () {
    const url = ctx + '/logout';
    // navigator.sendBeacon 发送 POST（包含 cookie），不阻塞页面卸载
    if (navigator.sendBeacon) {
        try {
            navigator.sendBeacon(url);
        } catch (e) {
        }
    } else {
        try {
            fetch(url, { method: 'POST', keepalive: true });
        } catch (e) {}
    }
});
