const form = document.querySelector('#book-form');
const titleInput = document.querySelector('#title');
const authorInput = document.querySelector('#author');
const message = document.querySelector('#form-message');
const shelf = document.querySelector('#bookshelf');
const count = document.querySelector('#book-count');
const refreshButton = document.querySelector('#refresh-button');

async function loadBooks() {
  shelf.innerHTML = '<p class="loading">Loading your bookshelf...</p>';

  try {
    const response = await fetch('/books');
    if (!response.ok) throw new Error('Could not load books.');
    const data = await response.json();

    // US-103: Handle paginated response format
    const books = data.content || [];
    const totalBooks = data.totalElements || books.length;

    count.textContent = totalBooks;
    shelf.innerHTML = books.length ? books.map(renderBook).join('') : '<p class="empty">Your shelf is waiting for its first story.</p>';
  } catch (error) {
    shelf.innerHTML = `<p class="empty error">${error.message}</p>`;
  }
}

function renderBook(book) {
  const statusBadge = book.status ? `<span class="status-badge status-${book.status.toLowerCase()}">${book.status}</span>` : '';
  const categories = book.categories && book.categories.length
    ? `<p class="book-categories">${book.categories.map(c => `<span class="category-tag">${escapeHtml(c)}</span>`).join('')}</p>`
    : '';

  return `
    <article class="book">
      <div class="book-header">
        <h3 class="book-title">${escapeHtml(book.title)}</h3>
        ${statusBadge}
      </div>
      <p class="book-author">by ${escapeHtml(book.author)}</p>
      ${categories}
    </article>`;
}

function escapeHtml(value) {
  return String(value).replace(/[&<>'"]/g, character => ({
    '&': '&amp;', '<': '&lt;', '>': '&gt;', "'": '&#39;', '"': '&quot;'
  }[character]));
}

form.addEventListener('submit', async event => {
  event.preventDefault();
  message.textContent = 'Saving...';

  try {
    const response = await fetch('/books', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ title: titleInput.value.trim(), author: authorInput.value.trim() })
    });
    if (!response.ok) throw new Error('Could not save this book.');
    form.reset();
    message.textContent = 'Book added to your shelf.';
    await loadBooks();
  } catch (error) {
    message.textContent = error.message;
  }
});

refreshButton.addEventListener('click', loadBooks);
loadBooks();
