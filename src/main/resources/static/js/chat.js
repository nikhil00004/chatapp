let currentUser = null;
let activeChatId = null;      // number for a real chat, "ai" for the AI Assistant
let activeChatInfo = null;    // { name, status } for the header
let pollTimer = null;
const POLL_MS = 3000;

const chatListEl = document.getElementById('chatList');
const chatPanelEl = document.getElementById('chatPanel');
const chatListPanelEl = document.getElementById('chatListPanel');
const messagesScrollEl = document.getElementById('messagesScroll');
const messageInputEl = document.getElementById('messageInput');
const sendBtnEl = document.getElementById('sendBtn');
const typingIndicatorEl = document.getElementById('typingIndicator');
const searchInputEl = document.getElementById('searchInput');

function initials(name) {
  return (name || '?').trim().slice(0, 2);
}

async function init() {
  currentUser = await requireAuth();
  if (!currentUser) return;

  document.getElementById('logoutBtn').addEventListener('click', async () => {
    await api.logout();
    window.location.href = 'login.html';
  });

  document.getElementById('backBtn').addEventListener('click', closeActiveChat);
  sendBtnEl.addEventListener('click', sendCurrentMessage);
  messageInputEl.addEventListener('keydown', (e) => {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault();
      sendCurrentMessage();
    }
  });
  messageInputEl.addEventListener('input', autoGrowTextarea);

  let searchDebounce;
  searchInputEl.addEventListener('input', () => {
    clearTimeout(searchDebounce);
    searchDebounce = setTimeout(() => loadChatList(searchInputEl.value.trim()), 250);
  });

  await loadChatList('');

  // Keep the list (unread counts, online status) fresh in the background.
  setInterval(() => loadChatList(searchInputEl.value.trim()), POLL_MS * 2);

  window.addEventListener('beforeunload', () => { if (pollTimer) clearInterval(pollTimer); });
}

function autoGrowTextarea() {
  messageInputEl.style.height = 'auto';
  messageInputEl.style.height = Math.min(messageInputEl.scrollHeight, 120) + 'px';
}

async function loadChatList(query) {
  try {
    const [chats, searchResults] = await Promise.all([
      api.getChats(),
      query ? api.searchUsers(query) : Promise.resolve([]),
    ]);
    renderChatList(chats, query ? searchResults : []);
  } catch (err) {
    chatListEl.innerHTML = `<div class="empty-state">Couldn't load chats: ${escapeHtml(err.message)}</div>`;
  }
}

function renderChatList(chats, searchResults) {
  chatListEl.innerHTML = '';

  // Pinned AI Assistant entry - always first.
  const aiItem = document.createElement('div');
  aiItem.className = 'chat-list-item' + (activeChatId === 'ai' ? ' active' : '');
  aiItem.innerHTML = `
    <div class="avatar ai">🤖</div>
    <div class="chat-list-text">
      <div class="chat-list-name"><span>AI Assistant</span></div>
      <div class="chat-list-preview"><span>Ask me anything</span></div>
    </div>`;
  aiItem.addEventListener('click', () => openAiChat());
  chatListEl.appendChild(aiItem);

  if (searchResults.length > 0) {
    const label = document.createElement('div');
    label.className = 'section-label';
    label.textContent = 'Users';
    chatListEl.appendChild(label);

    searchResults.forEach((user) => {
      const item = document.createElement('div');
      item.className = 'chat-list-item';
      item.innerHTML = `
        <div class="avatar">${escapeHtml(initials(user.username))}
          <span class="status-dot ${user.status === 'online' ? 'online' : ''}"></span>
        </div>
        <div class="chat-list-text">
          <div class="chat-list-name"><span>${escapeHtml(user.username)}</span></div>
          <div class="chat-list-preview"><span>Start a conversation</span></div>
        </div>`;
      item.addEventListener('click', () => startChatWithUser(user));
      chatListEl.appendChild(item);
    });

    const label2 = document.createElement('div');
    label2.className = 'section-label';
    label2.textContent = 'Conversations';
    chatListEl.appendChild(label2);
  }

  if (chats.length === 0) {
    const empty = document.createElement('div');
    empty.className = 'empty-state';
    empty.textContent = 'No conversations yet. Search a username above to start one.';
    chatListEl.appendChild(empty);
    return;
  }

  chats.forEach((chat) => {
    const item = document.createElement('div');
    item.className = 'chat-list-item' + (activeChatId === chat.id ? ' active' : '');
    const unread = chat.unreadCount > 0
      ? `<span class="unread-badge">${chat.unreadCount}</span>` : '';
    item.innerHTML = `
      <div class="avatar">${escapeHtml(initials(chat.otherUsername))}
        <span class="status-dot ${chat.otherStatus === 'online' ? 'online' : ''}"></span>
      </div>
      <div class="chat-list-text">
        <div class="chat-list-name">
          <span>${escapeHtml(chat.otherUsername)}</span>
          <span class="chat-list-time">${formatTime(chat.lastMessageAt)}</span>
        </div>
        <div class="chat-list-preview">
          <span>${escapeHtml(chat.lastMessage || 'Say hello!')}</span>
          ${unread}
        </div>
      </div>`;
    item.addEventListener('click', () => openChat(chat.id, chat.otherUsername, chat.otherStatus));
    chatListEl.appendChild(item);
  });
}

async function startChatWithUser(user) {
  try {
    const chat = await api.createChat(user.id);
    searchInputEl.value = '';
    await loadChatList('');
    openChat(chat.id, user.username, user.status);
  } catch (err) {
    alert(err.message);
  }
}

function showChatPanelOnMobile() {
  chatPanelEl.classList.add('active');
  chatListPanelEl.classList.add('hide-on-mobile');
}

function closeActiveChat() {
  chatPanelEl.classList.remove('active');
  chatListPanelEl.classList.remove('hide-on-mobile');
  activeChatId = null;
  if (pollTimer) clearInterval(pollTimer);
}

function setChatHeader(name, statusText, isAi) {
  document.getElementById('chatHeaderName').textContent = name;
  document.getElementById('chatHeaderStatus').textContent = statusText;
  const avatar = document.getElementById('chatAvatar');
  if (isAi) {
    avatar.className = 'avatar ai';
    avatar.textContent = '🤖';
  } else {
    avatar.className = 'avatar';
    avatar.textContent = initials(name);
  }
}

async function openChat(chatId, otherUsername, otherStatus) {
  activeChatId = chatId;
  activeChatInfo = { name: otherUsername, status: otherStatus };
  setChatHeader(otherUsername, otherStatus === 'online' ? 'Online' : 'Offline', false);
  showChatPanelOnMobile();
  typingIndicatorEl.textContent = '';
  await loadAndRenderMessages();
  document.querySelectorAll('.chat-list-item').forEach(el => el.classList.remove('active'));

  if (pollTimer) clearInterval(pollTimer);
  pollTimer = setInterval(loadAndRenderMessages, POLL_MS);
}

async function openAiChat() {
  activeChatId = 'ai';
  setChatHeader('AI Assistant', 'Always available', true);
  showChatPanelOnMobile();
  typingIndicatorEl.textContent = '';
  await loadAndRenderAiHistory();
  if (pollTimer) clearInterval(pollTimer);
}

async function loadAndRenderMessages() {
  if (activeChatId === 'ai' || activeChatId === null) return;
  try {
    const messages = await api.getMessages(activeChatId);
    renderMessages(messages.map(m => ({
      id: m.id,
      mine: m.senderId === currentUser.id,
      text: m.message,
      time: m.createdAt,
      read: m.isRead,
      deletable: m.senderId === currentUser.id,
    })));
  } catch (err) {
    messagesScrollEl.innerHTML = `<div class="empty-state">${escapeHtml(err.message)}</div>`;
  }
}

async function loadAndRenderAiHistory() {
  try {
    const history = await api.aiHistory();
    const rendered = [];
    history.forEach((h) => {
      rendered.push({ id: 'u' + h.id, mine: true, text: h.userMessage, time: h.createdAt, deletable: false });
      if (h.aiResponse) {
        rendered.push({ id: 'a' + h.id, mine: false, text: h.aiResponse, time: h.createdAt, deletable: false });
      }
    });
    renderMessages(rendered);
    addAiClearOption();
  } catch (err) {
    messagesScrollEl.innerHTML = `<div class="empty-state">${escapeHtml(err.message)}</div>`;
  }
}

function addAiClearOption() {
  const header = document.getElementById('chatHeaderStatus');
  header.innerHTML = 'Always available &middot; <span id="clearAiLink" style="cursor:pointer;text-decoration:underline;">Clear conversation</span>';
  const link = document.getElementById('clearAiLink');
  if (link) {
    link.addEventListener('click', async () => {
      if (!confirm('Clear your entire AI conversation history?')) return;
      await api.aiClear();
      await loadAndRenderAiHistory();
    });
  }
}

function renderMessages(messages) {
  const wasNearBottom = isScrolledNearBottom();
  messagesScrollEl.innerHTML = '';
  if (messages.length === 0) {
    messagesScrollEl.innerHTML = '<div class="empty-state">No messages yet. Say hello!</div>';
    return;
  }
  messages.forEach((m) => {
    const row = document.createElement('div');
    row.className = 'message-row ' + (m.mine ? 'mine' : 'theirs');
    const readLabel = m.mine && m.read !== undefined ? (m.read ? ' &middot; Read' : ' &middot; Sent') : '';
    const deleteLink = m.deletable ? ` <span class="bubble-delete" data-id="${m.id}">Delete</span>` : '';
    row.innerHTML = `
      <div class="bubble">
        <div>${escapeHtml(m.text)}</div>
        <span class="bubble-meta">${formatTime(m.time)}${readLabel}${deleteLink}</span>
      </div>`;
    messagesScrollEl.appendChild(row);
  });

  messagesScrollEl.querySelectorAll('.bubble-delete').forEach((el) => {
    el.addEventListener('click', async () => {
      if (!confirm('Delete this message?')) return;
      try {
        await api.deleteMessage(el.dataset.id);
        await loadAndRenderMessages();
      } catch (err) {
        alert(err.message);
      }
    });
  });

  if (wasNearBottom) scrollToBottom();
}

function isScrolledNearBottom() {
  return messagesScrollEl.scrollHeight - messagesScrollEl.scrollTop - messagesScrollEl.clientHeight < 120;
}

function scrollToBottom() {
  messagesScrollEl.scrollTop = messagesScrollEl.scrollHeight;
}

async function sendCurrentMessage() {
  const text = messageInputEl.value.trim();
  if (!text || activeChatId === null) return;

  messageInputEl.value = '';
  autoGrowTextarea();
  sendBtnEl.disabled = true;

  try {
    if (activeChatId === 'ai') {
      // Optimistically show the user's message, then show a typing indicator.
      appendOptimisticUserBubble(text);
      typingIndicatorEl.textContent = 'AI is typing...';
      const reply = await api.aiChat(text);
      typingIndicatorEl.textContent = '';
      await loadAndRenderAiHistory();
    } else {
      await api.sendMessage(activeChatId, text);
      await loadAndRenderMessages();
      loadChatList(searchInputEl.value.trim());
    }
  } catch (err) {
    typingIndicatorEl.textContent = '';
    alert(err.message);
  } finally {
    sendBtnEl.disabled = false;
  }
}

function appendOptimisticUserBubble(text) {
  const row = document.createElement('div');
  row.className = 'message-row mine';
  row.innerHTML = `<div class="bubble"><div>${escapeHtml(text)}</div><span class="bubble-meta">Sending...</span></div>`;
  messagesScrollEl.appendChild(row);
  scrollToBottom();
}

init();
