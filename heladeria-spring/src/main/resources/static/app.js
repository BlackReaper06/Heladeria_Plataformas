const state = {
    employees: [],
    menu: [],
    cart: [],
    saleReady: false,
    busy: false,
    selectedCustomItem: null,
    sundaeOptions: {
        syrup: [],
        whippedCream: [],
        mixeable: [],
        sauceTopping: [],
        placeableTopping: [],
        pourableTopping: []
    },
    tickets: [],
    ticketIndex: 0,
    crudEntity: "stores",
    crudRows: []
};

const $ = (id) => document.getElementById(id);
const money = (value) => `$${Number(value || 0).toFixed(2)}`;
const CRUD_CONFIG = {
    stores: {
        label: "Tiendas",
        endpoint: "/api/crud/stores",
        id: "storeId",
        fields: [
            {name: "storeId", label: "ID tienda", type: "number"},
            {name: "storeName", label: "Nombre"},
            {name: "postalCode", label: "Codigo postal"},
            {name: "city", label: "Ciudad"},
            {name: "address", label: "Direccion"}
        ]
    },
    customers: {
        label: "Clientes",
        endpoint: "/api/crud/customers",
        id: "customerId",
        fields: [
            {name: "customerId", label: "ID cliente", type: "number"},
            {name: "name", label: "Nombre"}
        ]
    },
    employees: {
        label: "Empleados",
        endpoint: "/api/crud/employees",
        id: "employeeId",
        fields: [
            {name: "employeeId", label: "ID empleado", type: "number"},
            {name: "name", label: "Nombre"},
            {name: "jobPosition", label: "Puesto"},
            {name: "storeId", label: "ID tienda", type: "number"}
        ]
    },
    "menu-items": {
        label: "Productos",
        endpoint: "/api/crud/menu-items",
        id: "menuItemId",
        fields: [
            {name: "menuItemId", label: "ID producto", type: "number"},
            {name: "name", label: "Nombre"},
            {name: "price", label: "Precio", type: "number", step: "0.01"},
            {name: "description", label: "Descripcion"}
        ]
    }
};

document.addEventListener("DOMContentLoaded", async () => {
    bindTabs();
    bindActions();
    initCrud();
    const boot = await Promise.allSettled([loadEmployees(), loadMenu(), loadSundaeOptions(), loadTickets()]);
    const failed = boot.find((result) => result.status === "rejected");
    if (failed) {
        showStatus(`No se pudo cargar Oracle: ${failed.reason.message}`, true);
    }
    showLoginScreen();
    renderCart();
});

function bindTabs() {
    document.querySelectorAll(".tab").forEach((button) => {
        button.addEventListener("click", () => {
            document.querySelectorAll(".tab").forEach((tab) => tab.classList.remove("active"));
            document.querySelectorAll(".view").forEach((view) => view.classList.remove("active"));
            button.classList.add("active");
            $(button.dataset.view).classList.add("active");
            if (button.dataset.view === "tickets") {
                loadTickets();
            }
            if (button.dataset.view === "crud") {
                loadCrudRows();
            }
        });
    });
}

function bindActions() {
    $("startSale").addEventListener("click", startSale);
    $("newOrder").addEventListener("click", resetSale);
    $("payCash").addEventListener("click", openCashDialog);
    $("payCard").addEventListener("click", () => submitSale("CARD"));
    $("prevTicket").addEventListener("click", () => moveTicket(-1));
    $("nextTicket").addEventListener("click", () => moveTicket(1));
    $("confirmCustom").addEventListener("click", addCustomFromDialog);
    $("confirmCash").addEventListener("click", () => submitSale("CASH"));
    $("crudEntity").addEventListener("change", changeCrudEntity);
    $("crudRefresh").addEventListener("click", loadCrudRows);
    $("crudCreate").addEventListener("click", () => saveCrud("POST"));
    $("crudUpdate").addEventListener("click", () => saveCrud("PUT"));
    $("crudClear").addEventListener("click", clearCrudForm);
}

function initCrud() {
    $("crudEntity").innerHTML = Object.entries(CRUD_CONFIG).map(([key, config]) =>
        `<option value="${key}">${config.label}</option>`
    ).join("");
    renderCrudForm();
    renderCrudTable();
}

function changeCrudEntity() {
    state.crudEntity = $("crudEntity").value;
    state.crudRows = [];
    clearCrudForm(false);
    renderCrudForm();
    renderCrudTable();
    loadCrudRows();
}

async function loadCrudRows() {
    const config = currentCrudConfig();
    try {
        showCrudStatus(`Consultando ${config.label.toLowerCase()}...`);
        state.crudRows = await api(config.endpoint);
        renderCrudTable();
        showCrudStatus(`Consulta lista: ${state.crudRows.length} registro(s).`);
    } catch (error) {
        state.crudRows = [];
        renderCrudTable();
        showCrudStatus(error.message, true);
    }
}

async function saveCrud(method) {
    const config = currentCrudConfig();
    const payload = readCrudPayload(config);
    const id = payload[config.id];
    if (!id) {
        showCrudStatus("El ID es obligatorio para altas y cambios.", true);
        return;
    }

    const update = method === "PUT";
    try {
        await api(update ? `${config.endpoint}/${id}` : config.endpoint, {
            method,
            headers: {"Content-Type": "application/json"},
            body: JSON.stringify(payload)
        });
        await loadCrudRows();
        showCrudStatus(update ? "Cambio guardado correctamente." : "Alta guardada correctamente.");
        refreshCatalogsAfterCrud();
    } catch (error) {
        showCrudStatus(error.message, true);
    }
}

async function deleteCrud(id) {
    const config = currentCrudConfig();
    if (!confirm(`Eliminar registro ${id} de ${config.label}?`)) {
        return;
    }
    try {
        await api(`${config.endpoint}/${id}`, {method: "DELETE"});
        clearCrudForm(false);
        await loadCrudRows();
        showCrudStatus("Baja realizada correctamente.");
        refreshCatalogsAfterCrud();
    } catch (error) {
        showCrudStatus(error.message, true);
    }
}

function renderCrudForm() {
    const config = currentCrudConfig();
    $("crudForm").innerHTML = config.fields.map((field) => `
        <label for="crud_${field.name}">${field.label}</label>
        <input id="crud_${field.name}" data-crud-field="${field.name}" type="${field.type || "text"}" step="${field.step || "1"}">
    `).join("");
}

function renderCrudTable() {
    const config = currentCrudConfig();
    $("crudHead").innerHTML = `
        <tr>
            ${config.fields.map((field) => `<th>${field.label}</th>`).join("")}
            <th>Acciones</th>
        </tr>
    `;
    $("crudBody").innerHTML = state.crudRows.length ? state.crudRows.map((row) => `
        <tr>
            ${config.fields.map((field) => `<td>${escapeHtml(row[field.name])}</td>`).join("")}
            <td>
                <div class="row-actions">
                    <button class="secondary" data-crud-edit="${row[config.id]}">Editar</button>
                    <button class="danger-button" data-crud-delete="${row[config.id]}">Eliminar</button>
                </div>
            </td>
        </tr>
    `).join("") : `
        <tr>
            <td colspan="${config.fields.length + 1}">Sin registros para mostrar.</td>
        </tr>
    `;

    document.querySelectorAll("[data-crud-edit]").forEach((button) => {
        button.addEventListener("click", () => editCrud(button.dataset.crudEdit));
    });
    document.querySelectorAll("[data-crud-delete]").forEach((button) => {
        button.addEventListener("click", () => deleteCrud(button.dataset.crudDelete));
    });
}

function editCrud(id) {
    const config = currentCrudConfig();
    const row = state.crudRows.find((item) => String(item[config.id]) === String(id));
    if (!row) {
        return;
    }
    config.fields.forEach((field) => {
        $(`crud_${field.name}`).value = row[field.name] ?? "";
    });
    showCrudStatus(`Registro ${id} listo para cambio.`);
}

function clearCrudForm(showMessage = true) {
    document.querySelectorAll("[data-crud-field]").forEach((input) => {
        input.value = "";
    });
    if (showMessage) {
        showCrudStatus("Formulario limpio.");
    }
}

function readCrudPayload(config) {
    const payload = {};
    config.fields.forEach((field) => {
        const input = $(`crud_${field.name}`);
        const value = input.value.trim();
        if (field.type === "number") {
            payload[field.name] = value === "" ? null : Number(value);
        } else {
            payload[field.name] = value === "" ? null : value;
        }
    });
    return payload;
}

function currentCrudConfig() {
    return CRUD_CONFIG[state.crudEntity];
}

function showCrudStatus(message, error = false) {
    $("crudStatus").textContent = message;
    $("crudStatus").classList.toggle("error", error);
}

function refreshCatalogsAfterCrud() {
    if (state.crudEntity === "employees") {
        loadEmployees().catch(() => {});
    }
    if (state.crudEntity === "menu-items") {
        loadMenu().catch(() => {});
    }
}

async function loadEmployees() {
    state.employees = await api("/api/employees");
    $("employeeSelect").innerHTML = state.employees.map((emp) =>
        `<option value="${emp.employeeId}">${emp.name} - ${emp.jobPosition || "Empleado"}</option>`
    ).join("");
}

async function loadMenu() {
    state.menu = await api("/api/menu");
    $("menuGrid").innerHTML = state.menu.map((item) => `
        <article class="product">
            <div>
                <strong>${escapeHtml(item.name)}</strong>
                <p>${escapeHtml(item.description || "")}</p>
                <b>${money(item.price)}</b>
            </div>
            <div class="product-actions">
                <button data-add="${item.menuItemId}">Agregar</button>
                <button class="secondary" data-custom="${item.menuItemId}">Personalizar</button>
            </div>
        </article>
    `).join("");

    document.querySelectorAll("[data-add]").forEach((button) => {
        button.addEventListener("click", () => addToCart(Number(button.dataset.add)));
    });
    document.querySelectorAll("[data-custom]").forEach((button) => {
        button.addEventListener("click", () => openCustomDialog(Number(button.dataset.custom)));
    });
}

async function loadSundaeOptions() {
    const sundaes = await api("/api/sundaes");
    state.sundaeOptions = {
        syrup: uniqueValues(sundaes.map((item) => item.syrup)),
        whippedCream: uniqueValues(sundaes.map((item) => item.whippedCream)),
        mixeable: uniqueValues(sundaes.map((item) => item.mixeable)),
        sauceTopping: uniqueValues(sundaes.map((item) => item.sauceTopping)),
        placeableTopping: uniqueValues(sundaes.map((item) => item.placeableTopping)),
        pourableTopping: uniqueValues(sundaes.map((item) => item.pourableTopping))
    };
    renderCustomSelects();
}

function startSale() {
    const employeeId = $("employeeSelect").value;
    const password = $("employeePassword").value.trim();
    const customer = $("customerName").value.trim();
    const status = $("saleStatus");

    if (!employeeId || password !== employeeId) {
        showStatus("Password incorrecto: usa el ID del empleado.", true);
        state.saleReady = false;
        return;
    }
    if (!customer) {
        showStatus("Escribe el nombre del cliente.", true);
        state.saleReady = false;
        return;
    }

    state.saleReady = true;
    showStatus(`Venta lista para ${customer}.`);
    const employee = state.employees.find((item) => String(item.employeeId) === String(employeeId));
    $("activeCashier").textContent = `Cajero: ${employee ? employee.name : employeeId}`;
    $("activeCustomer").textContent = `Cliente: ${customer}`;
    showWorkbenchScreen();
}

function resetSale() {
    state.cart = [];
    state.saleReady = false;
    $("employeePassword").value = "";
    $("customerName").value = "";
    $("generalComments").value = "";
    $("cashReceived").value = "";
    showStatus("Selecciona cajero y cliente.");
    showLoginScreen();
    renderCart();
}

function addToCart(menuItemId, customData = null) {
    if (!state.saleReady) {
        showStatus("Primero inicia la venta.", true);
        return;
    }
    const product = state.menu.find((item) => item.menuItemId === menuItemId);
    const existing = state.cart.find((item) => item.menuItemId === menuItemId && !item.customData && !customData);
    if (existing) {
        existing.quantity += 1;
    } else {
        state.cart.push({
            menuItemId,
            name: product.name,
            price: Number(product.price),
            quantity: 1,
            comments: customData ? formatCustomComments(customData) : "",
            customData
        });
    }
    renderCart();
}

function openCustomDialog(menuItemId) {
    if (!state.saleReady) {
        showStatus("Primero inicia la venta.", true);
        return;
    }
    if (!hasCustomOptions()) {
        showStatus("No se pudieron cargar opciones de personalizacion desde SUNDAE.", true);
        return;
    }
    state.selectedCustomItem = menuItemId;
    renderCustomSelects();
    $("customDialog").showModal();
}

function addCustomFromDialog() {
    if (!state.selectedCustomItem) {
        return;
    }
    addToCart(state.selectedCustomItem, {
        syrup: $("customSyrup").value,
        whippedCream: Number($("customWhipped").value),
        mixeable: $("customMixeable").value,
        sauceTopping: $("customSauce").value,
        placeableTopping: $("customPlaceable").value,
        pourableTopping: $("customPourable").value
    });
    state.selectedCustomItem = null;
}

function renderCart() {
    $("cartList").innerHTML = state.cart.length ? state.cart.map((item, index) => `
        <div class="cart-row">
            <span>${item.quantity} x ${escapeHtml(item.name)}<br><small>${money(item.price * item.quantity)}</small></span>
            <button data-minus="${index}">-</button>
            <button data-plus="${index}">+</button>
        </div>
    `).join("") : "Sin productos.";

    document.querySelectorAll("[data-minus]").forEach((button) => {
        button.addEventListener("click", () => changeQuantity(Number(button.dataset.minus), -1));
    });
    document.querySelectorAll("[data-plus]").forEach((button) => {
        button.addEventListener("click", () => changeQuantity(Number(button.dataset.plus), 1));
    });

    const total = state.cart.reduce((sum, item) => sum + item.price * item.quantity, 0);
    $("cartTotal").textContent = money(total);
}

function changeQuantity(index, delta) {
    state.cart[index].quantity += delta;
    if (state.cart[index].quantity <= 0) {
        state.cart.splice(index, 1);
    }
    renderCart();
}

async function submitSale(paymentMethod) {
    if (state.busy) {
        return;
    }
    if (!state.saleReady) {
        showStatus("Primero inicia la venta.", true);
        return;
    }
    if (state.cart.length === 0) {
        showStatus("Agrega productos primero.", true);
        return;
    }
    if (paymentMethod === "CASH") {
        const received = Number($("cashReceived").value);
        const total = state.cart.reduce((sum, item) => sum + item.price * item.quantity, 0);
        if (!received || received < total) {
            showStatus("El efectivo recibido debe ser mayor o igual al total.", true);
            return;
        }
    }

    const payload = {
        employeeId: Number($("employeeSelect").value),
        customerName: $("customerName").value.trim(),
        paymentMethod,
        received: paymentMethod === "CASH" ? Number($("cashReceived").value) : null,
        cardLast4: null,
        comments: $("generalComments").value.trim(),
        items: state.cart.map((item) => ({
            menuItemId: item.menuItemId,
            quantity: item.quantity,
            comments: item.comments,
            customData: item.customData
        }))
    };

    try {
        setBusy(true);
        const ticket = await api("/api/sales", {
            method: "POST",
            headers: {"Content-Type": "application/json"},
            body: JSON.stringify(payload)
        });
        await loadTickets();
        state.ticketIndex = state.tickets.findIndex((item) => item.ticketId === ticket.ticketId);
        showView("tickets");
        renderTicket();
        resetSale();
    } catch (error) {
        showStatus(error.message, true);
    } finally {
        setBusy(false);
    }
}

async function loadTickets() {
    try {
        state.tickets = await api("/api/tickets");
        if (state.ticketIndex >= state.tickets.length) {
            state.ticketIndex = Math.max(state.tickets.length - 1, 0);
        }
        renderTicket();
    } catch (error) {
        state.tickets = [];
        $("ticketPaper").textContent = `No se pudieron cargar tickets.\n${error.message}`;
        $("ticketCounter").textContent = "0 de 0";
        throw error;
    }
}

function renderTicket() {
    if (!state.tickets.length) {
        $("ticketPaper").textContent = "No hay tickets guardados en la base de datos.";
        $("ticketCounter").textContent = "0 de 0";
        return;
    }
    const ticket = state.tickets[state.ticketIndex];
    const lines = [
        "BESITOS DE NUEZ",
        "Heladeria",
        "-".repeat(44),
        `Ticket: ${ticket.ticketId}`,
        `Empleado: ${ticket.empleado}`,
        `Tienda: ${ticket.storeName}`,
        `Cliente: ${ticket.cliente}`,
        `Fecha: ${formatDate(ticket.fecha)}`,
        "-".repeat(44)
    ];

    const comments = new Set();
    ticket.productos.forEach((product) => {
        lines.push(`${product.quantity} x ${short(product.name, 22).padEnd(22)} ${money(product.subtotal)}`);
        splitComments(product.comments).forEach((line) => {
            if (line.toLowerCase().startsWith("comentarios:")) {
                comments.add(line.replace(/^comentarios:/i, "").trim());
            } else if (line.includes(":")) {
                lines.push(`   ${line}`);
            } else {
                comments.add(line);
            }
        });
    });

    if (comments.size) {
        lines.push("-".repeat(44), "Comentarios:");
        comments.forEach((comment) => lines.push(comment));
    }

    lines.push("-".repeat(44));
    lines.push(`Metodo: ${ticket.metodo}`);
    lines.push(`TOTAL: ${money(ticket.total)}`);
    if (ticket.metodo === "Cash") {
        lines.push(`Paid: ${money(ticket.received)}`);
        lines.push(`Change: ${money(ticket.change)}`);
    } else if (ticket.card) {
        lines.push(`Card: **** **** **** ${ticket.card}`);
    }
    lines.push("", "Gracias por su compra :)");

    $("ticketPaper").textContent = lines.join("\n");
    $("ticketCounter").textContent = `${state.ticketIndex + 1} de ${state.tickets.length}`;
}

function moveTicket(delta) {
    if (!state.tickets.length) {
        return;
    }
    state.ticketIndex = Math.min(Math.max(state.ticketIndex + delta, 0), state.tickets.length - 1);
    renderTicket();
}

function showView(id) {
    document.querySelectorAll(".tab").forEach((tab) => tab.classList.toggle("active", tab.dataset.view === id));
    document.querySelectorAll(".view").forEach((view) => view.classList.toggle("active", view.id === id));
}

function showLoginScreen() {
    $("saleLogin").classList.remove("hidden");
    $("saleWorkbench").classList.add("hidden");
}

function showWorkbenchScreen() {
    $("saleLogin").classList.add("hidden");
    $("saleWorkbench").classList.remove("hidden");
}

function openCashDialog() {
    if (!state.saleReady) {
        showStatus("Primero inicia la venta.", true);
        return;
    }
    if (!state.cart.length) {
        showStatus("Agrega productos primero.", true);
        return;
    }
    $("cashReceived").value = "";
    $("cashDialog").showModal();
}

function setBusy(value) {
    state.busy = value;
    ["payCash", "payCard", "confirmCash"].forEach((id) => {
        const element = $(id);
        if (element) {
            element.disabled = value;
        }
    });
}

async function api(url, options = {}) {
    const controller = new AbortController();
    const timeout = setTimeout(() => controller.abort(), 10000);
    let response;
    try {
        response = await fetch(url, {...options, signal: controller.signal});
    } catch (error) {
        if (error.name === "AbortError") {
            throw new Error("Tiempo de espera agotado al consultar la base de datos.");
        }
        throw error;
    } finally {
        clearTimeout(timeout);
    }
    if (!response.ok) {
        let message = `Error HTTP ${response.status}`;
        try {
            const payload = await response.json();
            message = payload.message || message;
        } catch (_) {
            message = await response.text();
        }
        throw new Error(message);
    }
    if (response.status === 204) {
        return null;
    }
    const text = await response.text();
    return text ? JSON.parse(text) : null;
}

function showStatus(message, error = false) {
    $("saleStatus").textContent = message;
    $("saleStatus").classList.toggle("error", error);
    if ($("workStatus")) {
        $("workStatus").textContent = message;
        $("workStatus").classList.toggle("error", error);
    }
}

function renderCustomSelects() {
    fillSelect("customSyrup", state.sundaeOptions.syrup);
    fillSelect("customWhipped", state.sundaeOptions.whippedCream, (value) => Number(value) === 1 ? "Si" : "No");
    fillSelect("customMixeable", state.sundaeOptions.mixeable);
    fillSelect("customSauce", state.sundaeOptions.sauceTopping);
    fillSelect("customPlaceable", state.sundaeOptions.placeableTopping);
    fillSelect("customPourable", state.sundaeOptions.pourableTopping);
}

function fillSelect(id, values, labelFactory = (value) => value) {
    const select = $(id);
    select.innerHTML = values.map((value) =>
        `<option value="${escapeHtml(value)}">${escapeHtml(labelFactory(value))}</option>`
    ).join("");
    select.disabled = values.length === 0;
}

function hasCustomOptions() {
    return Object.values(state.sundaeOptions).every((values) => values.length > 0);
}

function uniqueValues(values) {
    return [...new Set(values
        .filter((value) => value !== null && value !== undefined && String(value).trim() !== "")
        .map((value) => String(value).trim()))];
}

function formatCustomComments(data) {
    return [
        `Syrup: ${data.syrup}`,
        `WhippedCream: ${data.whippedCream ? "Si" : "No"}`,
        `Mixeable: ${data.mixeable}`,
        `SauceTopping: ${data.sauceTopping}`,
        `PlaceableTopping: ${data.placeableTopping}`,
        `PourableTopping: ${data.pourableTopping}`
    ].join("\n");
}

function splitComments(value) {
    return String(value || "")
        .split(/\r?\n/)
        .map((line) => line.trim())
        .filter(Boolean);
}

function short(value, length) {
    const text = String(value || "");
    return text.length > length ? text.slice(0, length) : text;
}

function formatDate(value) {
    if (!value) {
        return "";
    }
    return value.replace("T", " ").slice(0, 16);
}

function escapeHtml(value) {
    return String(value || "")
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&#039;");
}
