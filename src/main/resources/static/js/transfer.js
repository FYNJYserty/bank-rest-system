document.addEventListener('DOMContentLoaded', function() {
    loadUserCards();
    
    const form = document.getElementById('transferForm');
    if (form) {
        form.addEventListener('submit', function(e) {
            e.preventDefault();
            performTransfer();
        });
    }
});

function loadUserCards() {
    fetch('/api/cards')
        .then(response => response.json())
        .then(cards => {
            const fromCardSelect = document.getElementById('fromCard');
            const toCardSelect = document.getElementById('toCard');
            
            fromCardSelect.innerHTML = '';
            toCardSelect.innerHTML = '';
            
            cards.forEach(card => {
                const fromOption = document.createElement('option');
                fromOption.value = card.id;
                fromOption.textContent = `${card.cardNumber} (${card.balance.toFixed(2)})`;
                fromCardSelect.appendChild(fromOption);
                
                const toOption = document.createElement('option');
                toOption.value = card.id;
                toOption.textContent = `${card.cardNumber} (${card.balance.toFixed(2)})`;
                toCardSelect.appendChild(toOption);
            });
            
            // Set different cards by default
            if (toCardSelect.children.length > 1) {
                toCardSelect.selectedIndex = 1;
            }
        })
        .catch(error => {
            console.error('Error loading cards:', error);
            showMessage('Error loading cards', 'error');
        });
}

function performTransfer() {
    const fromCardId = document.getElementById('fromCard').value;
    const toCardId = document.getElementById('toCard').value;
    const amount = document.getElementById('amount').value;
    
    // Validate inputs
    if (!fromCardId || !toCardId || !amount) {
        showMessage('Please fill all fields', 'error');
        return;
    }
    
    if (fromCardId === toCardId) {
        showMessage('Source and destination cards must be different', 'error');
        return;
    }
    
    if (parseFloat(amount) <= 0) {
        showMessage('Amount must be positive', 'error');
        return;
    }
    
    const transferData = {
        fromCardId: parseInt(fromCardId),
        toCardId: parseInt(toCardId),
        amount: parseFloat(amount)
    };
    
    fetch('/api/transfer', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify(transferData)
    })
    .then(response => {
        if (!response.ok) {
            return response.text().then(text => {
                throw new Error(text);
            });
        }
        return response.json();
    })
    .then(data => {
        showMessage('Transfer completed successfully!', 'success');
        document.getElementById('transferForm').reset();
        loadUserCards();
    })
    .catch(error => {
        console.error('Error:', error);
        showMessage('Error: ' + error.message, 'error');
    });
}

function showMessage(message, type) {
    const messageDiv = document.getElementById('message');
    messageDiv.textContent = message;
    messageDiv.className = type;
    messageDiv.style.display = 'block';
    
    if (type === 'success') {
        setTimeout(() => {
            messageDiv.style.display = 'none';
        }, 5000);
    }
}
