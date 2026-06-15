const connectionStatus = document.getElementById('connectionStatus');
const connectSection = document.getElementById('connectSection');
const checkoutSection = document.getElementById('checkoutSection');
const resultSection = document.getElementById('resultSection');
const resultOutput = document.getElementById('resultOutput');
const transactionList = document.getElementById('transactionList');
const checkoutForm = document.getElementById('checkoutForm');

async function refreshConnectionStatus() {
    const res = await fetch('/oauth/status');
    const data = await res.json();

    if (data.connected) {
        connectionStatus.textContent = `Connected to Clover merchant ${data.merchantId}`;
        connectSection.querySelector('#connectLink').textContent = 'Reconnect to Clover';
        checkoutSection.hidden = false;
    } else {
        connectionStatus.textContent = 'Not connected to Clover yet.';
        checkoutSection.hidden = true;
    }
}

async function refreshTransactions() {
    const res = await fetch('/api/transactions');
    const transactions = await res.json();

    transactionList.innerHTML = '';
    for (const tx of transactions) {
        const li = document.createElement('li');
        const amount = (tx.amount / 100).toFixed(2);
        li.innerHTML = `#${tx.id} - $${amount} "${tx.description}" - ` +
            `<span class="status-${tx.status}">${tx.status}</span>` +
            (tx.paymentId ? ` (payment ${tx.paymentId})` : '');
        transactionList.appendChild(li);
    }
}

checkoutForm.addEventListener('submit', async (event) => {
    event.preventDefault();

    const amountInCents = Math.round(parseFloat(document.getElementById('amount').value) * 100);
    const payload = {
        amount: amountInCents,
        description: document.getElementById('description').value,
        card: {
            number: document.getElementById('cardNumber').value.replace(/\s+/g, ''),
            exp_month: document.getElementById('expMonth').value,
            exp_year: document.getElementById('expYear').value,
            cvv: document.getElementById('cvv').value
        }
    };

    resultSection.hidden = false;
    resultOutput.innerHTML = '';
    resultOutput.textContent = 'Processing...';

    try {
        const res = await fetch('/api/checkout', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });
        const data = await res.json();
        renderResult(res.ok, data);
    } catch (err) {
        renderResult(false, { message: 'Request failed: ' + err.message });
    }

    refreshTransactions();
});

function renderResult(ok, data) {
    resultOutput.innerHTML = '';

    const status = document.createElement('p');
    status.className = `result-status status-${ok ? data.status : 'error'}`;
    status.textContent = data.message || (ok ? 'Done' : 'Something went wrong');
    resultOutput.appendChild(status);

    if (ok) {
        const detail = document.createElement('p');
        detail.className = 'result-detail';
        detail.textContent = `Order ${data.orderId} · Payment ${data.paymentId ?? '-'} · Transaction #${data.transactionId}`;
        resultOutput.appendChild(detail);
    }
}

// Surface the OAuth callback result in the URL (?connected=true/false) if present.
const params = new URLSearchParams(window.location.search);
if (params.has('connected')) {
    connectionStatus.textContent = params.get('connected') === 'true'
        ? `Connected to Clover merchant ${params.get('merchant_id')}`
        : 'Clover authorization failed or was cancelled.';
}

refreshConnectionStatus();
refreshTransactions();
