// ====== CONFIG ======
const TIENDA_WHATSAPP = window.TIENDA_CONFIG?.whatsapp || "573004100837";
const TIENDA_NOMBRE   = window.TIENDA_CONFIG?.nombre   || "DeMusica";
const STORAGE_KEY     = "demusica_carrito_v1";

// Tiempo que un producto puede quedarse en el carrito (lo define el servidor
// en application.properties: tienda.carrito.minutos).
const CARRITO_MINUTOS        = window.TIENDA_CONFIG?.carritoMinutos ?? 30;
const CARRITO_AVISAR_MINUTOS = window.TIENDA_CONFIG?.carritoAvisarMinutos ?? 5;
const CARRITO_MS             = CARRITO_MINUTOS * 60 * 1000;

// Estado de stock que devuelve el servidor, por id de producto
let estadoStock = {};
let temporizadorCuenta = null;
let temporizadorStock  = null;

// ====== STATE ======
function leerCarrito() {
    try {
        const raw = localStorage.getItem(STORAGE_KEY);
        return raw ? JSON.parse(raw) : [];
    } catch (e) {
        return [];
    }
}

function guardarCarrito(items) {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(items));
    actualizarBadge();
}

// ====== TIEMPO EN EL CARRITO ======
// Un producto no queda reservado: sigue a la venta para los demas clientes.
// Por eso solo puede estar un rato en el carrito y despues sale solo.

/** Milisegundos que le quedan a un item antes de salir del carrito. */
function tiempoRestante(item) {
    if (!item.agregadoEn) return CARRITO_MS;      // carritos viejos: se les da el tiempo completo
    return (item.agregadoEn + CARRITO_MS) - Date.now();
}

/** Saca los productos vencidos. Devuelve los nombres de los que saco. */
function purgarVencidos() {
    const items = leerCarrito();
    const vigentes = [];
    const vencidos = [];

    items.forEach(it => {
        if (tiempoRestante(it) > 0) {
            vigentes.push(it);
        } else {
            vencidos.push(it.nombre);
        }
    });

    if (vencidos.length > 0) {
        guardarCarrito(vigentes);
    }
    return vencidos;
}

/** mm:ss a partir de milisegundos. */
function formatoCuenta(ms) {
    if (ms < 0) ms = 0;
    const totalSeg = Math.floor(ms / 1000);
    const min = Math.floor(totalSeg / 60);
    const seg = totalSeg % 60;
    return `${min}:${String(seg).padStart(2, "0")}`;
}

function actualizarBadge() {
    const items = leerCarrito();
    const total = items.reduce((acc, it) => acc + it.cantidad, 0);
    const badge = document.getElementById("cart-badge");
    if (badge) badge.textContent = total;
}

// ====== ACCIONES ======
function agregarAlCarrito(producto) {
    // producto: { id, nombre, precio, imagen, noDisponible }
    if (!producto.id || !producto.precio) {
        console.warn("Producto invalido", producto);
        return;
    }
    // El servidor marca el producto como no vendible (agotado, descontinuado
    // o sin stock) y manda el motivo; no se agrega y se explica por que.
    if (producto.noDisponible) {
        mostrarToast(producto.noDisponible, "danger");
        return;
    }
    const items = leerCarrito();
    const existente = items.find(it => it.id === producto.id);
    if (existente) {
        existente.cantidad += 1;
        existente.agregadoEn = Date.now();   // al volver a tocarlo, se renueva el tiempo
    } else {
        items.push({ ...producto, cantidad: 1, agregadoEn: Date.now() });
    }
    guardarCarrito(items);
    //mostrarToast(`${producto.nombre} agregado al carrito. Queda ${CARRITO_MINUTOS} minutos en el carrito.`);
    verificarStock();
}

function cambiarCantidad(id, delta) {
    const items = leerCarrito();
    const item = items.find(it => it.id === id);
    if (!item) return;
    item.cantidad += delta;
    item.agregadoEn = Date.now();
    if (item.cantidad <= 0) {
        guardarCarrito(items.filter(it => it.id !== id));
    } else {
        guardarCarrito(items);
    }
    renderCarrito();
    verificarStock();
}

function eliminarItem(id) {
    guardarCarrito(leerCarrito().filter(it => it.id !== id));
    renderCarrito();
}

function vaciarCarrito() {
    if (!confirm("¿Vaciar el carrito?")) return;
    guardarCarrito([]);
    renderCarrito();
}

// ====== RENDER MODAL ======
function renderCarrito() {
    const cont = document.getElementById("carrito-items");
    const totalEl = document.getElementById("carrito-total");
    if (!cont || !totalEl) return;   // pagina sin modal: ignoramos

    // Antes de mostrar, se sacan los que ya cumplieron su tiempo
    const vencidos = purgarVencidos();
    if (vencidos.length > 0) {
        mostrarToast("Salieron del carrito por tiempo: " + vencidos.join(", "), "danger");
    }

    const items = leerCarrito();

    if (items.length === 0) {
        cont.innerHTML = `
            <div class="carrito-vacio">
                <i class="bi bi-bag-x" style="font-size: 2.5rem;"></i>
                <p class="mt-2 mb-0">Tu carrito esta vacio</p>
            </div>`;
        totalEl.textContent = "$0";
        const resumen = document.getElementById("carrito-resumen-stock");
        if (resumen) resumen.innerHTML = "";
        const btn = document.getElementById("btn-checkout");
        if (btn) { btn.disabled = false; btn.title = ""; }
        return;
    }

    cont.innerHTML = items.map(it => {
        const est = estadoStock[it.id];
        let aviso = '<span class="citem-estado citem-estado-cargando">Verificando stock...</span>';
        if (est) {
            const clase = !est.disponible ? "citem-estado-no"
                        : (est.mensaje.startsWith("Ultimas") ? "citem-estado-pocas" : "citem-estado-ok");
            const icono = !est.disponible ? "bi-x-circle"
                        : (est.mensaje.startsWith("Ultimas") ? "bi-exclamation-triangle" : "bi-check-circle");
            aviso = `<span class="citem-estado ${clase}"><i class="bi ${icono}"></i> ${est.mensaje}</span>`;
        }
        return `
        <div class="citem" data-item-id="${it.id}">
            <img src="${it.imagen}" alt="" class="citem-img"
                 onerror="this.src='/img/placeholder.svg'">
            <div class="citem-info">
                <div class="citem-name">${it.nombre}</div>
                <div class="citem-price">$${formatoMoneda(it.precio)} c/u</div>
                <div class="citem-avisos">
                    ${aviso}
                </div>
                <div class="citem-controls">
                    <button class="cbtn" onclick="cambiarCantidad(${it.id}, -1)">−</button>
                    <span class="ccount">${it.cantidad}</span>
                    <button class="cbtn" onclick="cambiarCantidad(${it.id}, 1)">+</button>
                    <button class="cbtn-del" onclick="eliminarItem(${it.id})" title="Eliminar">
                        <i class="bi bi-trash"></i>
                    </button>
                </div>
            </div>
            <div class="citem-subtotal">$${formatoMoneda(it.precio * it.cantidad)}</div>
        </div>`;
    }).join("");

    //pintarCuentaRegresiva();

    const total = items.reduce((acc, it) => acc + it.precio * it.cantidad, 0);
    const subtotal = total / 1.19;
    const iva = total - subtotal;

    totalEl.textContent = "$" + formatoMoneda(total);

// Si existe el elemento de desglose, lo llenamos
    const desglose = document.getElementById("carrito-desglose");
    if (desglose) {
        desglose.innerHTML = `
        <div class="dm-desglose-fila">
            <span>Subtotal</span>
            <span>$${formatoMoneda(Math.round(subtotal))}</span>
        </div>
        <div class="dm-desglose-fila">
            <span>IVA 19%</span>
            <span>$${formatoMoneda(Math.round(iva))}</span>
        </div>`;
    }
}

function formatoMoneda(n) {
    return Number(n).toLocaleString("es-CO", { maximumFractionDigits: 0 });
}

// ====== CUENTA REGRESIVA DE CADA PRODUCTO ======
function pintarCuentaRegresiva() {
    const items = leerCarrito();
    let hayVencido = false;

    items.forEach(it => {
        const el = document.querySelector(`[data-cuenta-id="${it.id}"]`);
        if (!el) return;

        const restante = tiempoRestante(it);
        if (restante <= 0) {
            hayVencido = true;
            return;
        }
        const porVencer = restante <= CARRITO_AVISAR_MINUTOS * 60 * 1000;
        el.className = "citem-tiempo" + (porVencer ? " citem-tiempo-urgente" : "");
        el.innerHTML = `<i class="bi bi-clock"></i> Sale del carrito en ${formatoCuenta(restante)}`;
    });

    // Si alguno llego a cero mientras el carrito estaba abierto, se redibuja
    if (hayVencido) {
        renderCarrito();
    }
}

// ====== AVISO DE STOCK ======
// Le pregunta al servidor si lo que hay en el carrito todavia se puede comprar.
async function verificarStock() {
    const items = leerCarrito();
    const resumen = document.getElementById("carrito-resumen-stock");
    const btn = document.getElementById("btn-checkout");

    if (items.length === 0) {
        estadoStock = {};
        if (resumen) resumen.innerHTML = "";
        if (btn) { btn.disabled = false; btn.title = ""; }
        return true;
    }

    try {
        const resp = await fetch("/api/carrito/estado", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            credentials: "same-origin",
            body: JSON.stringify({
                items: items.map(it => ({ idProducto: it.id, cantidad: it.cantidad }))
            })
        });
        if (!resp.ok) return true;    // si falla la consulta, no bloqueamos al cliente

        const data = await resp.json();

        estadoStock = {};
        (data.items || []).forEach(e => { estadoStock[e.idProducto] = e; });

        // Repintar los avisos de cada producto
        const cont = document.getElementById("carrito-items");
        if (cont && cont.children.length > 0) {
            renderCarrito();
        }

        // Resumen arriba del total y bloqueo del boton de pedir
        const problemas = (data.items || []).filter(e => !e.disponible);
        if (resumen) {
            if (problemas.length === 0) {
                resumen.innerHTML = `
                    <div class="alert alert-success py-2 px-3 mb-2">
                        <i class="bi bi-check-circle"></i> Todos los productos estan disponibles.
                    </div>`;
            } else {
                const lista = problemas
                    .map(e => `<li><strong>${e.nombre}</strong>: ${e.mensaje}</li>`)
                    .join("");
                resumen.innerHTML = `
                    <div class="alert alert-danger py-2 px-3 mb-2">
                        <i class="bi bi-exclamation-triangle"></i>
                        No se puede completar el pedido:
                        <ul class="mb-0 mt-1">${lista}</ul>
                    </div>`;
            }
        }
        if (btn) {
            btn.disabled = problemas.length > 0;
            btn.title = problemas.length > 0
                ? "Ajusta las cantidades o quita los productos sin stock"
                : "";
        }
        return problemas.length === 0;

    } catch (e) {
        console.warn("No se pudo verificar el stock", e);
        return true;
    }
}

// ====== CHECKOUT POR WHATSAPP ======
async function finalizarCompraWhatsApp() {
    const items = leerCarrito();
    if (items.length === 0) {
        mostrarToast("Tu carrito esta vacio", "danger");
        return;
    }

    // Los que ya cumplieron su tiempo no se piden
    const vencidos = purgarVencidos();
    if (vencidos.length > 0) {
        mostrarToast("Salieron del carrito por tiempo: " + vencidos.join(", "), "danger");
        renderCarrito();
        return;
    }

    // Ultima revision de stock antes de crear el pedido
    const hayStock = await verificarStock();
    if (!hayStock) {
        mostrarToast("Revisa los productos marcados en rojo: ya no hay stock suficiente", "danger");
        return;
    }

    const btn = document.getElementById("btn-checkout");
    const original = btn ? btn.innerHTML : "";
    if (btn) {
        btn.disabled = true;
        btn.innerHTML = '<span class="spinner-border spinner-border-sm"></span> Procesando...';
    }

    try {
        const resp = await fetch("/api/checkout", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            credentials: "same-origin",
            body: JSON.stringify({
                items: items.map(it => ({ idProducto: it.id, cantidad: it.cantidad }))
            })
        });

        if (resp.status === 401) {
            mostrarToast("Inicia sesion para hacer un pedido", "danger");
            setTimeout(() => window.location.href = "/login", 1200);
            return;
        }
        if (resp.status === 403) {
            mostrarToast("Solo los clientes pueden hacer pedidos. Crea una cuenta.", "danger");
            setTimeout(() => window.location.href = "/registro", 1500);
            return;
        }

        const data = await resp.json();

        if (!data.ok) {
            mostrarToast(data.mensaje || "No se pudo crear el pedido", "danger");
            return;
        }

        // ----- Pedido creado en BD. Armamos mensaje de WhatsApp -----
        const total = items.reduce((acc, it) => acc + it.precio * it.cantidad, 0);
        const subtotal = total / 1.19;
        const iva = total - subtotal;

        const lineas = items.map(it =>
            `• ${it.nombre}\n   ${it.cantidad} x $${formatoMoneda(it.precio)} = $${formatoMoneda(it.precio * it.cantidad)}`
        ).join("\n");

        const linkFactura = `${window.location.origin}/factura/${data.idPedido}/pdf`;

        const mensaje =
            `¡Hola ${TIENDA_NOMBRE}!\n` +
            `Confirmo mi *Pedido #${data.idPedido}*:\n\n` +
            `${lineas}\n\n` +
            `Subtotal: $${formatoMoneda(Math.round(subtotal))}\n` +
            `IVA 19%: $${formatoMoneda(Math.round(iva))}\n` +
            `*Total a pagar: $${formatoMoneda(total)}*\n\n` +
            `Factura PDF: ${linkFactura}\n\n` +
            `Quedo atento a la confirmacion y forma de pago.`;

        const url = `https://wa.me/${TIENDA_WHATSAPP}?text=${encodeURIComponent(mensaje)}`;
        window.open(url, "_blank");

        // Vaciar carrito SOLO si el pedido se creo en BD
        guardarCarrito([]);

        const modalEl = document.getElementById("modalCarrito");
        if (modalEl && typeof bootstrap !== "undefined") {
            const m = bootstrap.Modal.getInstance(modalEl);
            if (m) m.hide();
        }

        setTimeout(() => {
            window.location.href = "/pedido-enviado?id=" + data.idPedido;
        }, 500);

    } catch (err) {
        console.error(err);
        mostrarToast("Error de conexion. Intenta de nuevo.", "danger");
    } finally {
        if (btn) {
            btn.disabled = false;
            btn.innerHTML = original;
        }
    }
}

// ====== TOAST ======
function mostrarToast(texto, tipo = "success") {
    const cont = document.getElementById("toast-container") || document.body;
    const t = document.createElement("div");
    t.className = "tst";
    const icon = tipo === "danger" ? "bi-exclamation-circle" : "bi-check-circle";
    t.innerHTML = `<i class="bi ${icon}"></i> ${texto}`;
    cont.appendChild(t);
    setTimeout(() => t.remove(), 2800);
}

// ====== INIT ======
document.addEventListener("DOMContentLoaded", () => {
    actualizarBadge();

    // ----- Modal del carrito (si existe en la pagina) -----
    // Al cargar cualquier pagina, se sacan los productos vencidos
    const vencidosInicio = purgarVencidos();
    if (vencidosInicio.length > 0) {
        mostrarToast("Salieron del carrito por tiempo: " + vencidosInicio.join(", "), "danger");
    }

    const modal = document.getElementById("modalCarrito");
    if (modal) {
        modal.addEventListener("show.bs.modal", () => {
            renderCarrito();
            verificarStock();
            // y nueva consulta de stock cada 30 segundos.
            clearInterval(temporizadorStock);
            temporizadorStock  = setInterval(verificarStock, 30000);
        });
        modal.addEventListener("hidden.bs.modal", () => {

            clearInterval(temporizadorStock);
        });
    }

    const btnVaciar = document.getElementById("btn-vaciar");
    if (btnVaciar) btnVaciar.addEventListener("click", vaciarCarrito);

    const btnCheckout = document.getElementById("btn-checkout");
    if (btnCheckout) btnCheckout.addEventListener("click", finalizarCompraWhatsApp);

    // ----- FIX BUG 1: botones [data-anadir-id] del catalogo grid -----
    // Usamos delegacion en body para que funcione aunque el grid se
    // renderice dinamicamente. Lee nombre/precio/imagen del .dm-card.
    document.body.addEventListener("click", (ev) => {
        const btn = ev.target.closest("[data-anadir-id]");
        if (!btn) return;
        ev.preventDefault();
        ev.stopPropagation();

        const id = Number(btn.dataset.anadirId);
        if (!id) return;

        const card = btn.closest(".dm-card");
        if (!card) {
            console.warn("Boton data-anadir-id sin .dm-card padre");
            return;
        }

        const nombre = card.querySelector(".dm-card-title")?.textContent.trim() || "Producto";
        const precioTxt = card.querySelector(".dm-card-price")?.textContent || "0";
        const precio = Number(precioTxt.replace(/[^\d]/g, ""));
        const imagen = card.querySelector("img")?.src || "/img/placeholder.svg";

        if (!precio) {
            console.warn("No se pudo leer el precio del card", { id, precioTxt });
            return;
        }

        agregarAlCarrito({ id, nombre, precio, imagen,
                           noDisponible: btn.dataset.noDisponible });
    });
});