document.addEventListener('DOMContentLoaded', function() {
    loadCards();
    setupPagination();
    setupFiltering();
});

function loadCards() {
    fetch('/api/cards')
        .then(response => response.json())
        .then(cards => {
            displayCards(cards);
        })
        .catch(error => {
            console.error('Error loading cards:', error);
            showMessage('Error loading cards', 'error');
        });
}

function displayCards(cards) {
    const tbody = document.querySelector('#cardsTable tbody');
    if (!tbody) return;
    
    tbody.innerHTML = '';
    
    if (cards.length === 0) {
        tbody.innerHTML = '<tr><td colspan="5">No cards found</td></tr>';
        return;
    }
    
    const pageSize = parseInt(document.getElementById('pageSize')?.value || 10);
    const filteredCards = filterCards(cards);
    const paginatedCards = paginateCards(filteredCards, pageSize);
    
    paginatedCards.forEach(card => {
        const row = document.createElement('tr');
        row.innerHTML = `
            <td>${card.id}</td>
            <td>${card.cardNumber}</td>
            <td>${card.balance.toFixed(2)}</td>
            <td>${card.status}</td>
            <td>
                <a href="/cards/edit/${card.id}" class="btn-secondary">Редактировать</a>
                <a href="/cards/block/${card.id}" class="btn-danger">Заблокировать</a>
            </td>
        `;
        tbody.appendChild(row);
    });
    
    updatePagination(filteredCards, pageSize);
}

function filterCards(cards) {
    const filterInput = document.getElementById('filterInput');
    if (!filterInput) return cards;
    
    const filterValue = filterInput.value.toLowerCase();
    return cards.filter(card => 
        card.cardNumber.toLowerCase().includes(filterValue) ||
        card.status.toLowerCase().includes(filterValue)
    );
}

function paginateCards(cards, pageSize) {
    const currentPage = parseInt(document.querySelector('[data-current-page]')?.dataset.currentPage || 1);
    const startIndex = (currentPage - 1) * pageSize;
    return cards.slice(startIndex, startIndex + pageSize);
}

function updatePagination(cards, pageSize) {
    const pagination = document.getElementById('pagination');
    if (!pagination) return;
    
    const pageCount = Math.ceil(cards.length / pageSize);
    pagination.innerHTML = '';
    
    for (let i = 1; i <= pageCount; i++) {
        const button = document.createElement('button');
        button.textContent = i;
        button.className = 'page-btn';
        button.onclick = () => goToPage(i);
        pagination.appendChild(button);
    }
}

function goToPage(pageNum) {
    const container = document.querySelector('[data-current-page]') || document.body;
    container.dataset.currentPage = pageNum;
    loadCards();
}

function setupPagination() {
    const pageSize = document.getElementById('pageSize');
    if (pageSize) {
        pageSize.addEventListener('change', function() {
            document.body.dataset.currentPage = 1;
            loadCards();
        });
    }
}

function setupFiltering() {
    const filterInput = document.getElementById('filterInput');
    if (filterInput) {
        filterInput.addEventListener('input', function() {
            document.body.dataset.currentPage = 1;
            loadCards();
        });
    }
}

function showMessage(message, type) {
    const messageDiv = document.getElementById('message');
    if (messageDiv) {
        messageDiv.textContent = message;
        messageDiv.className = type;
        messageDiv.style.display = 'block';
        
        if (type === 'success') {
            setTimeout(() => {
                messageDiv.style.display = 'none';
            }, 5000);
        }
    }
}
