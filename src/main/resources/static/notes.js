const form = document.querySelector('#composer');
const title = document.querySelector('#title');
const feedback = document.querySelector('#feedback');
const state = document.querySelector('#state');
const notes = document.querySelector('#notes');
const refresh = document.querySelector('#refresh');
const save = document.querySelector('#save');
let latestRead = 0;

async function loadNotes() {
  const read = ++latestRead;
  refresh.disabled = true;
  state.textContent = '正在读取记录…';
  try {
    const response = await fetch('/api/notes', { cache: 'no-store' });
    if (!response.ok) throw new Error();
    const rows = await response.json();
    if (read !== latestRead) return;
    notes.replaceChildren(...rows.map(row => {
      const item = document.createElement('li');
      const heading = document.createElement('strong');
      heading.textContent = row.title;
      const time = document.createElement('time');
      time.dateTime = row.createTime;
      time.textContent = row.createTime.replace('T', ' ').slice(0, 16);
      item.append(heading, time);
      return item;
    }));
    state.textContent = rows.length ? '' : '还没有记录，输入实验标题即可新增第一条。';
  } catch {
    if (read === latestRead) state.textContent = '读取失败，请点击刷新重试。';
  } finally {
    if (read === latestRead) refresh.disabled = false;
  }
}

title.addEventListener('input', () => title.setCustomValidity(''));
form.addEventListener('submit', async event => {
  event.preventDefault();
  const value = title.value.trim();
  if (!value) {
    title.setCustomValidity('请输入实验标题。');
    title.reportValidity();
    return;
  }
  if (save.disabled) return;
  save.disabled = true;
  title.readOnly = true;
  feedback.textContent = '正在保存…';
  try {
    const response = await fetch('/api/notes', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ title: value })
    });
    if (!response.ok) throw new Error();
    form.reset();
    feedback.textContent = '已新增记录。';
    await loadNotes();
  } catch {
    feedback.textContent = '未能确认保存结果。请先刷新记录，再决定是否重试。';
  } finally {
    title.readOnly = false;
    save.disabled = false;
    title.focus();
  }
});
refresh.addEventListener('click', loadNotes);
loadNotes();
