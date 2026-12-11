const API = '/api';

async function request(path, options = {}) {
  const headers = { ...(options.headers || {}) };
  if (options.body !== undefined) headers['Content-Type'] = 'application/json';
  let response;
  try {
    response = await fetch(API + path, { ...options, headers, credentials: 'same-origin' });
  } catch (cause) {
    const error = new Error('Could not connect to the ReadQuest server. Start it with .\\mvnw.cmd spring-boot:run.');
    error.cause = cause;
    throw error;
  }

  let payload = null;
  if (response.status !== 204) {
    const text = await response.text();
    if (text) {
      try { payload = JSON.parse(text); }
      catch { payload = { message: text }; }
    }
  }

  if (!response.ok) {
    const error = new Error(payload?.message || ('Request failed (' + response.status + ').'));
    error.status = response.status;
    error.errors = payload?.errors || [];
    error.fieldErrors = Object.fromEntries(error.errors.map(item => [item.field, item.message]));
    error.linkedBooks = payload?.linkedBooks || [];
    throw error;
  }
  return payload;
}

async function get(path) { return request(path, { method: 'GET' }); }
async function save(path, value, updating) {
  return request(path, { method: updating ? 'PUT' : 'POST', body: JSON.stringify(value) });
}

export async function ensureSeeded() { return getAll(); }
export async function getAll() {
  const [countries, authors, themes, books, readings] = await Promise.all([
    get('/countries'), get('/authors'), get('/themes'), get('/books'), get('/readings')
  ]);
  return { countries, authors, themes, books, readings };
}
export async function getAuthors() { return get('/authors'); }
export async function getBooks() { return get('/books'); }
export async function getReadings() { return get('/readings'); }
export async function getThemes() { return get('/themes'); }
export async function getCountries() { return get('/countries'); }

export async function saveAuthor(author) {
  const updating = Boolean(author.id);
  return save(updating ? ('/authors/' + author.id) : '/authors', author, updating);
}
export async function deleteAuthor(id) {
  return request('/authors/' + id, { method: 'DELETE' });
}
export async function saveBook(book) {
  const updating = Boolean(book.id);
  return save(updating ? ('/books/' + book.id) : '/books', book, updating);
}
export async function deleteBook(id) {
  const result = await request('/books/' + id, { method: 'DELETE' });
  return Number(result?.deletedReadings || 0);
}
export async function saveReading(reading) {
  if (!reading.bookId) throw new Error('Choose a book before saving the reading.');
  const updating = Boolean(reading.id);
  return save(updating ? ('/readings/' + reading.id) : ('/books/' + reading.bookId + '/readings'), reading, updating);
}
export async function deleteReading(id) {
  return request('/readings/' + id, { method: 'DELETE' });
}
export async function createTheme(name) {
  try {
    return await request('/themes', { method: 'POST', body: JSON.stringify({ name }) });
  } catch (error) {
    if (error.status !== 409) throw error;
    const normalized = String(name).trim().toLocaleLowerCase('en-US');
    const existing = (await getThemes()).find(theme => theme.name.trim().toLocaleLowerCase('en-US') === normalized);
    if (existing) return existing;
    throw error;
  }
}
export async function resetData() {
  await request('/reset', { method: 'POST' });
  return getAll();
}