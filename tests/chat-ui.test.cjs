const {test} = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const vm = require('node:vm');
const path = require('node:path');

function element() {
  return {
    value: '', textContent: '', disabled: false, children: [], listeners: {},
    append(...children) { this.children.push(...children); },
    replaceChildren() { this.children = []; },
    addEventListener(type, handler) { this.listeners[type] = handler; },
    querySelector() { return this.button; },
    focus() {},
  };
}

test('a delayed reply cannot revive a conversation after reset', async () => {
  const nodes = Object.fromEntries(
    ['#messages', '#chat-form', '#message', '#status', '#new-chat', '#skills', '#tools', '#model', '#memory', '#availability']
      .map(selector => [selector, element()])
  );
  nodes['#chat-form'].button = element();
  const storage = new Map();
  let release;
  const fetch = url => url === '/api/agent'
    ? Promise.resolve({ok: true, json: async () => ({skills: [], tools: [], model: 'gemini-2.5-flash', memory: '', modelAvailable: true})})
    : new Promise(resolve => { release = () => resolve({ok: true, json: async () => ({conversationId: 'old', reply: 'stale'})}); });
  const source = fs.readFileSync(path.join(__dirname, '../src/main/resources/static/app.js'), 'utf8');
  vm.runInNewContext(source, {
    document: {querySelector: selector => nodes[selector], createElement: element},
    sessionStorage: {
      getItem: key => storage.get(key) ?? null,
      setItem: (key, value) => storage.set(key, value),
      removeItem: key => storage.delete(key),
    },
    fetch,
  });
  nodes['#message'].value = 'Bonjour';
  const pending = nodes['#chat-form'].listeners.submit({preventDefault() {}});
  assert.equal(nodes['#new-chat'].disabled, true);
  nodes['#new-chat'].listeners.click(); // Simulates a reset delivered despite disabled UI.
  release();
  await pending;
  assert.equal(storage.has('spring-ai-conversation'), false);
  assert.equal(nodes['#messages'].children.length, 0);
  assert.equal(nodes['#status'].textContent, 'Nouvelle conversation prête.');
});
