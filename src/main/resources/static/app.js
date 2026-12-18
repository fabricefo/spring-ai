const messages = document.querySelector('#messages');
const form = document.querySelector('#chat-form');
const input = document.querySelector('#message');
const status = document.querySelector('#status');
const send = form.querySelector('button');
const newChat = document.querySelector('#new-chat');
let conversationId = sessionStorage.getItem('spring-ai-conversation');
let conversationGeneration = 0;

function showMessage(role, text) {
  const bubble = document.createElement('div');
  bubble.className = `bubble ${role}`;
  bubble.textContent = text;
  messages.append(bubble);
  messages.scrollTop = messages.scrollHeight;
}

function showItems(selector, items) {
  const list = document.querySelector(selector);
  list.replaceChildren();
  for (const item of items) {
    const li = document.createElement('li');
    const title = document.createElement('strong');
    title.textContent = item.name;
    const detail = document.createElement('span');
    detail.textContent = item.description;
    li.append(title, detail);
    list.append(li);
  }
}

async function loadAgent() {
  try {
    const response = await fetch('/api/agent');
    if (!response.ok) throw new Error('Configuration indisponible.');
    const data = await response.json();
    showItems('#skills', data.skills);
    showItems('#tools', data.tools);
    document.querySelector('#model').textContent = data.model;
    document.querySelector('#memory').textContent = data.memory;
    document.querySelector('#availability').textContent = data.modelAvailable
      ? 'Modèle configuré' : 'Chat indisponible : configurez GEMINI_API_KEY.';
  } catch (error) {
    document.querySelector('#availability').textContent = error.message;
  }
}

form.addEventListener('submit', async event => {
  event.preventDefault();
  const message = input.value.trim();
  if (!message) return;
  status.textContent = '';
  send.disabled = true;
  newChat.disabled = true;
  const requestGeneration = conversationGeneration;
  showMessage('user', message);
  input.value = '';
  try {
    const response = await fetch('/api/chat', {
      method: 'POST', headers: {'Content-Type': 'application/json'},
      body: JSON.stringify({message, conversationId})
    });
    const data = await response.json();
    if (requestGeneration !== conversationGeneration) return;
    if (!response.ok) throw new Error(data.error || 'Erreur du serveur.');
    conversationId = data.conversationId;
    sessionStorage.setItem('spring-ai-conversation', conversationId);
    showMessage('assistant', data.reply);
  } catch (error) {
    if (requestGeneration === conversationGeneration) status.textContent = error.message;
  } finally {
    send.disabled = false;
    newChat.disabled = false;
    input.focus();
  }
});

newChat.addEventListener('click', () => {
  conversationGeneration++;
  conversationId = null;
  sessionStorage.removeItem('spring-ai-conversation');
  messages.replaceChildren();
  status.textContent = 'Nouvelle conversation prête.';
  input.focus();
});

loadAgent();