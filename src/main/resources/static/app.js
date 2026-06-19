const api = {
    products: "/api/products",
    customers: "/api/customers",
    orders: "/api/orders",
    pay: "/api/pay"
};

const state = {
    products: [],
    customers: [],
    orders: []
};

const formatCurrency = (value) =>
    new Intl.NumberFormat("en-IN", { style: "currency", currency: "INR" }).format(Number(value));

const escapeHtml = (value) => String(value)
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;")
    .replaceAll("'", "&#039;");

const showToast = (message, isError = false) => {
    const toast = document.getElementById("toast");
    toast.textContent = message;
    toast.className = `toast show${isError ? " error" : ""}`;
    window.setTimeout(() => {
        toast.className = "toast";
    }, 2800);
};

const requestJson = async (url, options = {}) => {
    const response = await fetch(url, {
        headers: { "Content-Type": "application/json" },
        ...options
    });

    if (!response.ok) {
        const error = await response.json().catch(() => ({ message: "Request failed." }));
        throw new Error(error.message || "Request failed.");
    }

    return response.json();
};

const loadData = async () => {
    const [products, customers, orders] = await Promise.all([
        requestJson(api.products),
        requestJson(api.customers),
        requestJson(api.orders)
    ]);

    state.products = products;
    state.customers = customers;
    state.orders = orders;

    renderProducts();
    renderCustomers();
    renderOrders();
};

const renderProducts = () => {
    const productList = document.getElementById("productList");
    const productSelect = document.getElementById("productSelect");

    productList.innerHTML = state.products.map((product) => `
        <article class="product-card">
            <h3>${escapeHtml(product.name)}</h3>
            <p>${escapeHtml(product.description)}</p>
            <span class="price">${formatCurrency(product.price)}</span>
        </article>
    `).join("");

    productSelect.innerHTML = state.products.map((product) => `
        <option value="${product.id}">${escapeHtml(product.name)} - ${formatCurrency(product.price)}</option>
    `).join("");
};

const renderCustomers = () => {
    const customerSelect = document.getElementById("customerSelect");
    const options = state.customers.map((customer) => `
        <option value="${customer.id}">${escapeHtml(customer.fullName)} (${escapeHtml(customer.phone)})</option>
    `).join("");

    customerSelect.innerHTML = `<option value="">Select customer</option>${options}`;
};

const renderOrders = () => {
    const orderList = document.getElementById("orderList");
    document.getElementById("orderCount").textContent = state.orders.length;

    if (state.orders.length === 0) {
        orderList.className = "order-list empty";
        orderList.textContent = "No orders yet.";
        return;
    }

    orderList.className = "order-list";
    orderList.innerHTML = state.orders.map((order) => {
        const itemSummary = order.items
            .map((item) => `${escapeHtml(item.productName)} x ${item.quantity}`)
            .join(", ");

        return `
            <article class="order-card">
                <h3>Order #${order.id}</h3>
                <p>${itemSummary}</p>
                <div class="order-meta">
                    <span>${escapeHtml(order.customer.fullName)}</span>
                    <span>${order.paymentMode.replaceAll("_", " ")}</span>
                    <span class="total">${formatCurrency(order.totalAmount)}</span>
                </div>
            </article>
        `;
    }).join("");
};

document.getElementById("customerForm").addEventListener("submit", async (event) => {
    event.preventDefault();

    const payload = {
        fullName: document.getElementById("fullName").value.trim(),
        email: document.getElementById("email").value.trim(),
        phone: document.getElementById("phone").value.trim(),
        address: document.getElementById("address").value.trim()
    };

    try {
        await requestJson(api.customers, {
            method: "POST",
            body: JSON.stringify(payload)
        });
        event.target.reset();
        showToast("Customer saved.");
        await loadData();
    } catch (error) {
        showToast(error.message, true);
    }
});

document.getElementById("orderForm").addEventListener("submit", async (event) => {
    event.preventDefault();

    const payload = {
        customerId: Number(document.getElementById("customerSelect").value),
        paymentMode: document.getElementById("paymentMode").value,
        items: [
            {
                productId: Number(document.getElementById("productSelect").value),
                quantity: Number(document.getElementById("quantity").value)
            }
        ]
    };

    try {
        const createdOrder = await requestJson(api.orders, {
            method: "POST",
            body: JSON.stringify(payload)
        });

        // If ONLINE payment selected, call payment endpoint with minimal info
        if (payload.paymentMode === 'ONLINE') {
            const paymentInfo = document.getElementById('paymentInfo').value.trim();
            try {
                const payPayload = {
                    orderId: createdOrder.id,
                    paymentMode: payload.paymentMode,
                    amount: createdOrder.totalAmount,
                    paymentInfo
                };
                await requestJson(api.pay, { method: 'POST', body: JSON.stringify(payPayload) });
                showToast('Order placed and payment processed.');
            } catch (payErr) {
                // show payment error but still refresh orders
                showToast(payErr.message || 'Payment failed.', true);
            }
        } else {
            showToast('Order placed.');
        }

        event.target.reset();
        document.getElementById("quantity").value = 1;
        // hide payment details after submit
        document.getElementById('paymentDetails').style.display = 'none';
        await loadData();
    } catch (error) {
        showToast(error.message, true);
    }
});

// Show/hide payment details input when payment mode changes
document.getElementById('paymentMode').addEventListener('change', (e) => {
    const val = e.target.value;
    const details = document.getElementById('paymentDetails');
    if (val === 'ONLINE') {
        details.style.display = '';
    } else {
        details.style.display = 'none';
    }
});

loadData().catch((error) => showToast(error.message, true));
