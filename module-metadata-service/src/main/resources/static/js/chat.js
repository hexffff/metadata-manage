/**
 * chat.js - AI 对话模块
 */

let currentSessionId = null;

/**
 * 加载聊天会话列表
 */
async function loadChatSessions() {
    const data = await api(`${API_BASE}/chat/sessions?limit=50`);
    const sessions = Array.isArray(data) ? data : [];
    document.getElementById('chatList').innerHTML = sessions.map(s => `
        <div onclick="loadChat('${s.id}')" class="p-2 rounded-lg cursor-pointer hover:bg-slate-700/50 ${s.id === currentSessionId ? 'bg-purple-600/30' : ''}">
            <div class="text-sm truncate">${s.title || '对话 ' + s.id?.slice(0, 8)}</div>
            <div class="text-xs text-slate-500">${new Date(s.createdAt || Date.now()).toLocaleDateString()}</div>
        </div>
    `).join('') || '<div class="text-slate-500 text-sm text-center py-4">暂无对话</div>';
}

/**
 * 创建新对话
 */
async function createChat() {
    const result = await api(`${API_BASE}/chat/sessions`, {
        method: 'POST',
        body: JSON.stringify({ title: '新对话' })
    });
    if (result) {
        currentSessionId = result.id;
        document.getElementById('chatTitle').textContent = result.title || '新对话';
        document.getElementById('chatMessages').innerHTML = '<div class="text-center text-slate-500 text-sm py-8">发送消息开始对话</div>';
        loadChatSessions();
    }
}

/**
 * 加载指定会话的消息
 */
async function loadChat(sessionId) {
    currentSessionId = sessionId;
    const messages = await api(`${API_BASE}/chat/sessions/${sessionId}/messages?limit=100`);
    const msgs = Array.isArray(messages) ? messages : [];

    document.getElementById('chatMessages').innerHTML = msgs.map(m => `
        <div class="${m.role === 'user' ? 'bg-cyan-600/20 ml-8' : 'bg-slate-700/50 mr-8'} p-3 rounded-lg">
            <div class="text-xs text-slate-500 mb-1">${m.role === 'user' ? '你' : 'AI'}</div>
            <div class="text-sm whitespace-pre-wrap">${m.content}</div>
        </div>
    `).join('') || '<div class="text-center text-slate-500 text-sm py-8">暂无消息</div>';

    loadChatSessions();
}

/**
 * 发送消息
 */
async function sendMessage() {
    const input = document.getElementById('chatInput');
    const msg = input.value.trim();
    if (!msg) return;

    if (!currentSessionId) {
        await createChat();
    }

    const messagesEl = document.getElementById('chatMessages');
    messagesEl.innerHTML += `
        <div class="bg-cyan-600/20 ml-8 p-3 rounded-lg">
            <div class="text-xs text-slate-500 mb-1">你</div>
            <div class="text-sm">${msg}</div>
        </div>
        <div class="bg-slate-700/50 mr-8 p-3 rounded-lg" id="typing">
            <div class="text-xs text-slate-500 mb-1">AI</div>
            <div class="text-sm text-slate-400">思考中...</div>
        </div>
    `;
    input.value = '';
    messagesEl.scrollTop = messagesEl.scrollHeight;

    const btn = document.getElementById('sendBtn');
    btn.disabled = true;

    const result = await api(`${API_BASE}/chat/ask`, {
        method: 'POST',
        body: JSON.stringify({ sessionId: currentSessionId, message: msg })
    });

    btn.disabled = false;

    const typingEl = document.getElementById('typing');
    if (typingEl) {
        typingEl.innerHTML = `<div class="text-xs text-slate-500 mb-1">AI</div><div class="text-sm whitespace-pre-wrap">${result?.answer || result?.content || '处理完成'}</div>`;
    }
    if (result?.sessionId) {
        currentSessionId = result.sessionId;
    }
    messagesEl.scrollTop = messagesEl.scrollHeight;
}
