/* Fresitas · vistas públicas: catálogo, carrito, checkout, confirmación y acceso */
(function () {
    'use strict';
    const F = window.F;

    /* --------------------------------- login -------------------------------- */

    function vistaLogin() {
        const error = F.state.loginError
            ? '<div class="ew-alert ew-alert-error" role="alert">' + F.esc(F.state.loginError) + '</div>'
            : '';
        const contenido = '\n<main class="ew-login-wrap">'
            + '<section class="ew-login-card" aria-label="Inicio de sesión">'
            + '<div class="ew-login-marca">'
            + '<img class="ew-marca-logo-img ew-marca-logo-grande" src="/assets/img/etherware-marca-fresa.svg" alt="">'
            + '<div><h1>Fresitas</h1><p>Portal interno de gestión</p></div></div>'
            + error
            + '<form id="form-login" class="ew-form" novalidate>'
            + '<div class="ew-field"><label for="login-email">Correo electrónico</label>'
            + '<input id="login-email" name="email" type="email" maxlength="120" autocomplete="username" required placeholder="correo@fresitas.local"></div>'
            + '<div class="ew-field"><label for="login-password">Contraseña</label>'
            + '<input id="login-password" name="password" type="password" maxlength="72" autocomplete="current-password" required placeholder="Tu contraseña"></div>'
            + '<button type="submit" class="ew-btn ew-btn-primary ew-btn-bloque">Ingresar</button></form>'
            + '<div class="ew-login-pie"><a href="#/catalogo">← Volver al catálogo público</a>'
            + '<p>Sesión con control de acceso por rol. Máximo 20 minutos de inactividad.</p></div></section></main>';
        return {
            tipo: 'login', titulo: 'Iniciar sesión', contenido,
            montar: function () {
                const form = document.getElementById('form-login');
                if (!form) return;
                form.addEventListener('submit', async ev => {
                    ev.preventDefault();
                    const datos = new FormData(form);
                    const email = String(datos.get('email') || '').trim();
                    const password = String(datos.get('password') || '');
                    if (!email || !password) {
                        F.state.loginError = 'Debes ingresar tu correo y contraseña.';
                        await F.render();
                        return;
                    }
                    try {
                        const sesion = await F.api('/api/auth/login', 'POST', { email, password });
                        F.state.usuario = sesion.usuario;
                        F.state.rutaInicio = sesion.rutaInicio || '/catalogo';
                        F.state.loginError = null;
                        F.flashOk('Bienvenido(a), ' + sesion.usuario.nombre + '.');
                        F.ir(sesion.rutaInicio || '/catalogo');
                    } catch (error) {
                        F.state.loginError = error.message || 'No fue posible iniciar sesión.';
                        await F.render();
                    }
                });
            }
        };
    }

    /* -------------------------------- catálogo ------------------------------ */

    async function vistaCatalogo(ctx) {
        const q = ctx.query.q || '';
        const categoria = ctx.query.categoria || '';
        const datos = await F.api('/api/public/catalogo' + F.qs({ q, categoria }));
        F.state.whatsapp = datos.whatsapp || '';
        const productos = datos.productos || [];
        const etiquetas = { '': 'Todas las categorías' };
        const tarjetas = productos.length ? productos.map(p => {
            const stock = Number(p.stockActual || 0);
            const agotado = stock <= 0;
            const precio = p.precioTexto || F.moneda(p.precio);
            const imagen = F.imagenProducto(p);
            return '<article class="ew-product-card">'
                + '<img class="ew-product-img" src="' + F.attr(imagen) + '" alt="' + F.attr(p.nombre) + '" loading="lazy">'
                + '<div class="ew-product-body">'
                + '<span class="ew-badge">' + F.esc(p.categoria) + '</span>'
                + '<h3>' + F.esc(p.nombre) + '</h3>'
                + '<p class="ew-product-precio">' + F.esc(precio) + ' <small>/ ' + F.esc(p.unidad) + '</small></p>'
                + '<p class="ew-texto-suave">' + (agotado ? 'Sin unidades disponibles' : 'Disponible: ' + stock + ' unidades') + '</p>'
                + (agotado
                    ? '<button type="button" class="ew-btn ew-btn-outline ew-btn-bloque" disabled>Agotado</button>'
                    : '<form class="ew-form-carrito js-agregar-carrito" data-id="' + p.idProducto + '" data-stock="' + stock + '" data-nombre="' + F.attr(p.nombre) + '">'
                        + '<label class="ew-sr-only" for="cant-' + p.idProducto + '">Cantidad</label>'
                        + '<input id="cant-' + p.idProducto + '" name="cantidad" type="number" min="1" max="' + stock + '" step="1" value="1" required>'
                        + '<button type="submit" class="ew-btn ew-btn-primary">Agregar al carrito</button></form>')
                + '</div></article>';
        }).join('') : '<div class="ew-vacio"><p>No encontramos productos con los filtros seleccionados.</p>'
            + '<a class="ew-btn ew-btn-outline" href="#/catalogo">Limpiar filtros</a></div>';

        const contenido = '\n<section class="ew-hero">'
            + '<div class="ew-hero-texto"><span class="ew-hero-etiqueta">Catálogo público · Fresitas</span>'
            + '<h1>Fresas y postres preparados para alegrar tu día</h1>'
            + '<p>Explora el catálogo, arma tu pedido y confírmalo por WhatsApp. La disponibilidad se actualiza con el inventario real del negocio.</p>'
            + '<div class="ew-acciones"><a class="ew-btn ew-btn-primary" href="#/carrito">Ver mi carrito</a>'
            + '<a class="ew-btn ew-btn-outline" href="#/carrito">Continuar pedido</a></div></div>'
            + '<div class="ew-hero-imagen"><img src="/assets/img/combo-familiar-fresas.png" alt="Postres de fresas Fresitas"></div></section>'
            + '<section class="ew-seccion"><div class="ew-seccion-cabecera"><div><h2>Nuestros productos</h2>'
            + '<p class="ew-texto-suave">Filtra por nombre o categoría. Las cantidades son enteras y están sujetas al stock disponible.</p></div>'
            + '<form id="filtro-catalogo" class="ew-filtros-inline">'
            + '<div class="ew-field-inline"><label for="cat-q">Buscar</label><input id="cat-q" name="q" type="search" maxlength="80" placeholder="Nombre del producto" value="' + F.attr(q) + '"></div>'
            + '<div class="ew-field-inline"><label for="cat-categoria">Categoría</label><select id="cat-categoria" name="categoria">'
            + F.opciones([''].concat(datos.categorias || []), categoria, etiquetas) + '</select></div>'
            + '<button class="ew-btn ew-btn-primary" type="submit">Filtrar</button>'
            + '<a class="ew-btn ew-btn-outline" href="#/catalogo">Limpiar</a></form></div>'
            + '<div class="ew-product-grid">' + tarjetas + '</div></section>';

        return {
            titulo: 'Catálogo', contenido,
            montar: function () {
                const filtro = document.getElementById('filtro-catalogo');
                if (filtro) filtro.addEventListener('submit', ev => {
                    ev.preventDefault();
                    const fd = new FormData(filtro);
                    F.ir('/catalogo' + F.qs({ q: fd.get('q'), categoria: fd.get('categoria') }));
                });
                F.escuchar('.js-agregar-carrito', 'submit', async (ev, form) => {
                    const idProducto = Number(form.dataset.id);
                    const stock = Number(form.dataset.stock);
                    const nombre = form.dataset.nombre || 'producto';
                    const cantidad = Number(form.querySelector('input[name="cantidad"]').value);
                    if (!Number.isInteger(cantidad) || cantidad < 1) {
                        throw new Error('La cantidad debe ser un número entero mayor o igual a 1.');
                    }
                    const existente = F.state.carrito.find(i => i.idProducto === idProducto);
                    const total = (existente ? existente.cantidad : 0) + cantidad;
                    if (total > stock) {
                        throw new Error('Solo hay ' + stock + ' unidades disponibles de ' + nombre + '.');
                    }
                    if (existente) existente.cantidad = total;
                    else F.state.carrito.push({ idProducto, cantidad });
                    F.guardarCarrito();
                    F.flashOk('Agregado al carrito: ' + nombre + ' x ' + cantidad + '.');
                    await F.render();
                });
            }
        };
    }

    /* --------------------------------- carrito ------------------------------- */

    async function vistaCarrito() {
        const datos = await F.api('/api/public/catalogo');
        const mapa = new Map((datos.productos || []).map(p => [Number(p.idProducto), p]));
        let ajustado = false;
        const depurado = [];
        F.state.carrito.forEach(item => {
            const producto = mapa.get(Number(item.idProducto));
            if (!producto) { ajustado = true; return; }
            const stock = Number(producto.stockActual || 0);
            if (stock <= 0) { ajustado = true; return; }
            let cantidad = Number(item.cantidad);
            if (cantidad > stock) { cantidad = stock; ajustado = true; }
            depurado.push({ idProducto: Number(item.idProducto), cantidad });
        });
        if (ajustado) {
            F.state.carrito = depurado;
            F.guardarCarrito();
            F.flashInfo('Ajustamos tu carrito según la disponibilidad actual del inventario.');
        }
        if (!depurado.length) {
            return {
                titulo: 'Carrito',
                contenido: '\n<section class="ew-seccion"><div class="ew-page-cabecera"><div><h1>Mi carrito</h1>'
                    + '<p class="ew-texto-suave">Revisa tus productos antes de continuar con el checkout.</p></div></div>'
                    + '<div class="ew-vacio"><p>Tu carrito está vacío.</p>'
                    + '<a class="ew-btn ew-btn-primary" href="#/catalogo">Explorar catálogo</a></div></section>'
            };
        }
        let total = 0;
        let unidades = 0;
        const filas = depurado.map(item => {
            const p = mapa.get(item.idProducto);
            const subtotal = Number(p.precio || 0) * item.cantidad;
            total += subtotal;
            unidades += item.cantidad;
            return '<tr>'
                + '<td><div class="ew-producto-celda"><img class="ew-miniatura" src="' + F.attr(F.imagenProducto(p)) + '" alt="">'
                + '<div><strong>' + F.esc(p.nombre) + '</strong><small class="ew-texto-suave">' + F.esc(p.categoria) + ' · ' + F.esc(p.unidad) + '</small></div></div></td>'
                + '<td>' + F.esc(p.precioTexto || F.moneda(p.precio)) + '</td>'
                + '<td><form class="js-carrito-actualizar" data-id="' + p.idProducto + '"><div class="ew-cantidad-inline">'
                + '<input name="cantidad" type="number" min="1" max="' + p.stockActual + '" step="1" value="' + item.cantidad + '" required aria-label="Cantidad de ' + F.attr(p.nombre) + '">'
                + '<button class="ew-btn ew-btn-outline ew-btn-sm" type="submit">Actualizar</button></div></form></td>'
                + '<td><strong>' + F.moneda(subtotal) + '</strong></td>'
                + '<td><form class="js-carrito-eliminar" data-id="' + p.idProducto + '">'
                + '<button class="ew-btn ew-btn-peligro ew-btn-sm" type="submit">Quitar</button></form></td></tr>';
        }).join('');
        const contenido = '\n<section class="ew-seccion"><div class="ew-page-cabecera"><div><h1>Mi carrito</h1>'
            + '<p class="ew-texto-suave">Puedes ajustar cantidades enteras dentro del stock disponible.</p></div>'
            + '<a class="ew-btn ew-btn-outline" href="#/catalogo">Seguir comprando</a></div>'
            + '<div class="ew-dos-columnas"><div class="ew-table-wrap"><table class="ew-table"><thead><tr>'
            + '<th>Producto</th><th>Precio</th><th>Cantidad</th><th>Subtotal</th><th></th></tr></thead><tbody>' + filas + '</tbody></table></div>'
            + '<aside class="ew-card"><h2>Resumen</h2><dl class="ew-detalle-lista">'
            + '<div><dt>Unidades</dt><dd>' + unidades + '</dd></div>'
            + '<div><dt>Total</dt><dd><strong>' + F.moneda(total) + '</strong></dd></div></dl>'
            + '<p class="ew-ayuda">El pago se valida manualmente por WhatsApp antes de preparar el pedido.</p>'
            + '<a class="ew-btn ew-btn-primary ew-btn-bloque" href="#/checkout">Continuar al checkout</a></aside></div></section>';
        return {
            titulo: 'Carrito', contenido,
            montar: function () {
                F.escuchar('.js-carrito-actualizar', 'submit', async (ev, form) => {
                    const id = Number(form.dataset.id);
                    const cantidad = Number(form.querySelector('input[name="cantidad"]').value);
                    if (!Number.isInteger(cantidad) || cantidad < 1) {
                        throw new Error('La cantidad debe ser un número entero mayor o igual a 1.');
                    }
                    const item = F.state.carrito.find(i => i.idProducto === id);
                    if (item) item.cantidad = cantidad;
                    F.guardarCarrito();
                    F.flashOk('Cantidad actualizada.');
                    await F.render();
                });
                F.escuchar('.js-carrito-eliminar', 'submit', async (ev, form) => {
                    const id = Number(form.dataset.id);
                    F.state.carrito = F.state.carrito.filter(i => i.idProducto !== id);
                    F.guardarCarrito();
                    F.flashOk('Producto retirado del carrito.');
                    await F.render();
                });
            }
        };
    }

    /* -------------------------------- checkout ------------------------------- */

    async function vistaCheckout() {
        const datos = await F.api('/api/public/catalogo');
        const mapa = new Map((datos.productos || []).map(p => [Number(p.idProducto), p]));
        const items = F.state.carrito
            .map(i => ({ producto: mapa.get(Number(i.idProducto)), cantidad: Number(i.cantidad) }))
            .filter(i => i.producto && i.cantidad > 0);
        if (!items.length) {
            return { redirigir: '/carrito', flash: { tipo: 'info', texto: 'Tu carrito está vacío o sus productos ya no están disponibles.' } };
        }
        const total = items.reduce((suma, i) => suma + Number(i.producto.precio || 0) * i.cantidad, 0);
        const filas = items.map(i => '<li><span>' + F.esc(i.producto.nombre) + ' × ' + i.cantidad + '</span><strong>'
            + F.moneda(Number(i.producto.precio || 0) * i.cantidad) + '</strong></li>').join('');
        const metodos = {
            '': 'Selecciona un método', TRANSFERENCIA: 'Transferencia bancaria', NEQUI: 'Nequi',
            EFECTIVO: 'Efectivo', DAVIPLATA: 'Daviplata'
        };
        const contenido = '\n<section class="ew-seccion"><div class="ew-page-cabecera"><div><h1>Finalizar pedido</h1>'
            + '<p class="ew-texto-suave">Completa tus datos. El pedido queda pendiente hasta validar el pago por WhatsApp.</p></div>'
            + '<a class="ew-btn ew-btn-outline" href="#/carrito">Volver al carrito</a></div>'
            + '<div class="ew-dos-columnas"><form id="form-checkout" class="ew-form ew-card">'
            + '<div class="ew-grid-2"><div class="ew-field"><label for="co-nombre">Nombre completo *</label>'
            + '<input id="co-nombre" name="nombre" type="text" maxlength="100" required autocomplete="name"></div>'
            + '<div class="ew-field"><label for="co-telefono">Teléfono / WhatsApp *</label>'
            + '<input id="co-telefono" name="telefono" type="tel" maxlength="20" required autocomplete="tel" placeholder="300 123 4567"></div></div>'
            + '<div class="ew-field"><label for="co-email">Correo electrónico (opcional)</label>'
            + '<input id="co-email" name="email" type="email" maxlength="120" autocomplete="email"></div>'
            + '<div class="ew-field"><label for="co-direccion">Dirección de entrega *</label>'
            + '<textarea id="co-direccion" name="direccion" maxlength="255" required rows="2" placeholder="Calle, número, barrio, referencias"></textarea></div>'
            + '<div class="ew-grid-2"><div class="ew-field"><label for="co-metodo">Método de pago *</label>'
            + '<select id="co-metodo" name="metodoPago" required>' + F.opciones(Object.keys(metodos), '', metodos) + '</select></div>'
            + '<div class="ew-field"><label for="co-referencia">Referencia del comprobante</label>'
            + '<input id="co-referencia" name="referencia" type="text" maxlength="100" placeholder="Opcional"></div></div>'
            + '<div class="ew-field"><label for="co-nota">Nota para la entrega (opcional)</label>'
            + '<textarea id="co-nota" name="nota" maxlength="255" rows="2"></textarea></div>'
            + '<button type="submit" class="ew-btn ew-btn-primary ew-btn-bloque">Registrar pedido</button></form>'
            + '<aside class="ew-card"><h2>Resumen del pedido</h2><ul class="ew-resumen-lista">' + filas + '</ul>'
            + '<dl class="ew-detalle-lista"><div><dt>Total a pagar</dt><dd><strong>' + F.moneda(total) + '</strong></dd></div></dl>'
            + '<p class="ew-ayuda">Al registrar el pedido generaremos un mensaje de WhatsApp con el resumen para enviarlo al negocio.</p></aside></div></section>';
        return {
            titulo: 'Finalizar pedido', contenido,
            montar: function () {
                const form = document.getElementById('form-checkout');
                if (!form) return;
                form.addEventListener('submit', async ev => {
                    ev.preventDefault();
                    const fd = new FormData(form);
                    const payload = {
                        idCliente: null,
                        nuevoNombre: String(fd.get('nombre') || '').trim(),
                        nuevoTelefono: String(fd.get('telefono') || '').trim(),
                        nuevoEmail: String(fd.get('email') || '').trim() || null,
                        direccionEntrega: String(fd.get('direccion') || '').trim(),
                        items: items.map(i => ({ idProducto: Number(i.producto.idProducto), cantidad: i.cantidad })),
                        metodoPago: fd.get('metodoPago'),
                        referencia: String(fd.get('referencia') || '').trim() || null,
                        nota: String(fd.get('nota') || '').trim() || null
                    };
                    if (!payload.nuevoNombre || !payload.nuevoTelefono || !payload.direccionEntrega || !payload.metodoPago) {
                        throw new Error('Completa nombre, teléfono, dirección y método de pago.');
                    }
                    const respuesta = await F.api('/api/public/pedidos', 'POST', payload);
                    F.state.carrito = [];
                    F.guardarCarrito();
                    F.flashOk(respuesta.mensaje || 'Pedido registrado. Pago pendiente de validación manual.');
                    F.ir('/confirmacion/' + respuesta.idPedido);
                });
            }
        };
    }

    /* ------------------------------ confirmación ----------------------------- */

    async function vistaConfirmacion(ctx) {
        const data = await F.api('/api/public/pedidos/' + encodeURIComponent(ctx.params.id));
        const pedido = data.pedido;
        const pago = data.pago;
        const detalles = data.detalles || [];
        const filas = detalles.map(d => '<tr><td>' + F.esc(d.nombreProducto) + '</td><td>' + d.cantidad + '</td>'
            + '<td>' + F.esc(d.precioUnitarioTexto) + '</td><td><strong>' + F.esc(d.subtotalTexto) + '</strong></td></tr>').join('');
        const enlace = pedido.enlaceWhatsapp
            ? '<a class="ew-btn ew-btn-primary" target="_blank" rel="noopener" href="' + F.attr(pedido.enlaceWhatsapp) + '">Enviar pedido por WhatsApp</a>'
            : '';
        const contenido = '\n<section class="ew-seccion ew-confirmacion"><div class="ew-card">'
            + '<span class="ew-badge ew-badge-VALIDADO">Pedido registrado</span>'
            + '<h1>Pedido #' + pedido.idPedido + ' recibido</h1>'
            + '<p class="ew-texto-suave">Guarda este número. El pago está pendiente de validación manual por el negocio.</p>'
            + '<div class="ew-detalle-grid">'
            + '<div><h3>Cliente</h3><p><strong>' + F.esc(pedido.nombreCliente) + '</strong><br>' + F.esc(pedido.telefonoCliente) + '</p></div>'
            + '<div><h3>Entrega</h3><p>' + F.esc(pedido.direccionEntrega || pedido.direccionCliente) + '</p></div>'
            + '<div><h3>Estado</h3><p>' + F.badge(pedido.estadoPago, pedido.estadoPagoTexto) + ' '
            + F.badge(pedido.estadoEntrega, pedido.estadoEntregaTexto) + '</p></div>'
            + '<div><h3>Pago</h3><p>' + F.esc(pago ? pago.metodo : '') + ' · ' + F.esc(pedido.totalTexto) + '<br>'
            + '<small class="ew-texto-suave">' + F.esc(pago && pago.referenciaComprobante ? 'Ref: ' + pago.referenciaComprobante : 'Sin referencia') + '</small></p></div>'
            + '</div>'
            + '<div class="ew-table-wrap"><table class="ew-table"><thead><tr><th>Producto</th><th>Cantidad</th><th>Precio unitario</th><th>Subtotal</th></tr></thead>'
            + '<tbody>' + filas + '</tbody></table></div>'
            + '<div class="ew-confirmacion-acciones">' + enlace
            + '<a class="ew-btn ew-btn-outline" href="#/catalogo">Seguir comprando</a></div>'
            + '<p class="ew-ayuda">Si el botón de WhatsApp no abre tu aplicación, escríbenos al '
            + F.esc(data.telefonoNegocio || '') + ' indicando el pedido #' + pedido.idPedido + '.</p>'
            + '</div></section>';
        return { titulo: 'Pedido #' + pedido.idPedido, contenido };
    }

    F.registrarPublica('/catalogo', 'catalogo', vistaCatalogo);
    F.registrarPublica('/carrito', 'carrito', vistaCarrito);
    F.registrarPublica('/checkout', 'carrito', vistaCheckout);
    F.registrarPublica('/confirmacion/:id', 'catalogo', vistaConfirmacion);
    F.registrarPublica('/login', '', vistaLogin);
})();
