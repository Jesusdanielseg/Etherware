/* Fresitas · vistas privadas de pedidos, rutas y entregas del repartidor */
(function () {
    'use strict';
    const F = window.F;

    function cabecera(titulo, descripcion, acciones) {
        return '<div class="ew-page-cabecera"><div><h1>' + F.esc(titulo) + '</h1>'
            + '<p class="ew-texto-suave">' + F.esc(descripcion) + '</p></div>'
            + (acciones ? '<div class="ew-acciones">' + acciones + '</div>' : '') + '</div>';
    }

    const ETIQUETAS_PAGO = {
        '': 'Todos los pagos', PENDIENTE: 'Pendiente', VALIDADO: 'Validado', RECHAZADO: 'Rechazado'
    };
    const ETIQUETAS_ENTREGA = {
        '': 'Todas las entregas', PENDIENTE: 'Pendiente', EN_PREPARACION: 'En preparación',
        ASIGNADA: 'Asignada', EN_CAMINO: 'En camino', ENTREGADO: 'Entregado',
        FALLIDO: 'Fallido', REPROGRAMADO: 'Reprogramado', CANCELADO: 'Cancelado'
    };

    /* ------------------------------- pedidos -------------------------------- */

    async function vistaPedidos(ctx) {
        const estadoPago = ctx.query.estadoPago || '';
        const estadoEntrega = ctx.query.estadoEntrega || '';
        const q = ctx.query.q || '';
        const pedidos = await F.api('/api/pedidos' + F.qs({ estadoPago, estadoEntrega, q }));

        const filas = pedidos.length ? pedidos.map(p => '<tr>'
            + '<td><strong>#' + F.esc(p.idPedido) + '</strong><br><small class="ew-texto-suave">' + F.esc(p.fechaCreacionTexto) + '</small></td>'
            + '<td><strong>' + F.esc(p.nombreCliente || 'Cliente') + '</strong><br><small class="ew-texto-suave">' + F.esc(p.telefonoCliente || '') + '</small></td>'
            + '<td>' + F.esc(p.direccionEntrega || p.direccionCliente || '') + '</td>'
            + '<td><strong>' + F.esc(p.totalTexto) + '</strong></td>'
            + '<td>' + F.badge(p.estadoPago, p.estadoPagoTexto) + '</td>'
            + '<td>' + F.badge(p.estadoEntrega, p.estadoEntregaTexto) + '</td>'
            + '<td><div class="ew-acciones-tabla">'
            + '<a class="ew-btn ew-btn-primary ew-btn-sm" href="#/pedidos/' + p.idPedido + '">Gestionar</a>'
            + (p.enlaceWhatsapp ? '<a class="ew-btn ew-btn-outline ew-btn-sm" target="_blank" rel="noopener" href="' + F.attr(p.enlaceWhatsapp) + '">WhatsApp</a>' : '')
            + '</div></td></tr>').join('')
            : '<tr><td colspan="7"><div class="ew-vacio"><p>No hay pedidos que coincidan con los filtros.</p></div></td></tr>';

        const contenido = cabecera('Pedidos', 'Consulta pedidos, valida pagos manualmente y gestiona la preparación y asignación de entregas.',
            '<a class="ew-btn ew-btn-primary" href="#/pedidos/nuevo">Nuevo pedido</a>')
            + '<section class="ew-card">'
            + '<form id="form-filtro-pedidos" class="ew-filtros-inline">'
            + '<div class="ew-field-inline"><label for="fpe-q">Buscar</label>'
            + '<input id="fpe-q" name="q" type="search" maxlength="80" placeholder="Número, cliente, teléfono o dirección" value="' + F.attr(q) + '"></div>'
            + '<div class="ew-field-inline"><label for="fpe-pago">Estado de pago</label>'
            + '<select id="fpe-pago" name="estadoPago">' + F.opciones(['', 'PENDIENTE', 'VALIDADO', 'RECHAZADO'], estadoPago, ETIQUETAS_PAGO) + '</select></div>'
            + '<div class="ew-field-inline"><label for="fpe-entrega">Estado de entrega</label>'
            + '<select id="fpe-entrega" name="estadoEntrega">' + F.opciones(['', 'PENDIENTE', 'EN_PREPARACION', 'ASIGNADA', 'EN_CAMINO', 'ENTREGADO', 'FALLIDO', 'REPROGRAMADO', 'CANCELADO'], estadoEntrega, ETIQUETAS_ENTREGA) + '</select></div>'
            + '<button class="ew-btn ew-btn-primary" type="submit">Filtrar</button>'
            + '<a class="ew-btn ew-btn-outline" href="#/pedidos">Limpiar</a></form>'
            + '<div class="ew-table-wrap"><table class="ew-table"><thead><tr>'
            + '<th>Pedido</th><th>Cliente</th><th>Entrega</th><th>Total</th><th>Pago</th><th>Entrega</th><th>Acciones</th>'
            + '</tr></thead><tbody>' + filas + '</tbody></table></div></section>';

        return {
            titulo: 'Pedidos', contenido,
            montar: function () {
                F.escuchar('#form-filtro-pedidos', 'submit', (ev, form) => {
                    const fd = new FormData(form);
                    F.ir('/pedidos' + F.qs({
                        q: fd.get('q'), estadoPago: fd.get('estadoPago'), estadoEntrega: fd.get('estadoEntrega')
                    }));
                });
            }
        };
    }

    /* --------------------------- detalle de pedido -------------------------- */

    async function vistaDetallePedido(ctx) {
        const id = Number(ctx.params.id);
        const data = await F.api('/api/pedidos/' + encodeURIComponent(id));
        const pedido = data.pedido;
        const pago = data.pago;
        const entrega = data.entrega;
        const detalles = data.detalles || [];

        let pagoAcciones = '';
        if (pedido.estadoPago === 'PENDIENTE' && data.puedeValidarPago) {
            pagoAcciones = '<div class="ew-validacion-grid">'
                + '<form id="form-aprobar-pago" class="ew-panel-inline ew-form">'
                + '<h3>Aprobar pago</h3>'
                + '<p class="ew-ayuda">Al aprobar se descuenta el stock de los productos y el pedido pasa a preparación.</p>'
                + '<div class="ew-field"><label for="aprobar-referencia">Referencia confirmada (opcional)</label>'
                + '<input id="aprobar-referencia" name="referencia" type="text" maxlength="100" value="'
                + F.attr(pago && pago.referenciaComprobante ? pago.referenciaComprobante : '') + '"></div>'
                + '<button class="ew-btn ew-btn-primary" type="submit">Aprobar pago</button></form>'
                + '<form id="form-rechazar-pago" class="ew-panel-inline ew-form">'
                + '<h3>Rechazar pago</h3>'
                + '<div class="ew-field"><label for="rechazar-observacion">Observación del rechazo *</label>'
                + '<textarea id="rechazar-observacion" name="observacion" maxlength="255" required placeholder="Motivo por el cual no se valida el pago"></textarea></div>'
                + '<button class="ew-btn ew-btn-peligro" type="submit">Rechazar pago</button></form></div>';
        } else if (pedido.estadoPago === 'PENDIENTE') {
            pagoAcciones = '<p class="ew-ayuda">El pago está pendiente de validación manual por Administrador o Vendedor.</p>';
        }

        let entregaContenido = '';
        if (entrega) {
            entregaContenido = '<dl class="ew-datos">'
                + '<div><dt>Estado</dt><dd>' + F.badge(entrega.estado, entrega.estadoTexto) + '</dd></div>'
                + '<div><dt>Repartidor</dt><dd>' + F.esc(entrega.nombreRepartidor || 'Sin asignar') + '</dd></div>'
                + '<div><dt>Ruta</dt><dd>' + F.esc(entrega.nombreRuta || 'Sin ruta asignada')
                + (entrega.ordenVisita ? ' · visita #' + F.esc(entrega.ordenVisita) : '') + '</dd></div>'
                + '<div><dt>Asignada</dt><dd>' + F.esc(F.fechaHora(entrega.fechaAsignacion)) + '</dd></div>'
                + (entrega.fechaSalida ? '<div><dt>Salida</dt><dd>' + F.esc(F.fechaHora(entrega.fechaSalida)) + '</dd></div>' : '')
                + (entrega.fechaConfirmacion ? '<div><dt>Confirmada</dt><dd>' + F.esc(F.fechaHora(entrega.fechaConfirmacion)) + '</dd></div>' : '')
                + (entrega.nombreRecibe ? '<div><dt>Recibió</dt><dd>' + F.esc(entrega.nombreRecibe) + '</dd></div>' : '')
                + (entrega.notaConfirmacion ? '<div><dt>Nota de entrega</dt><dd>' + F.esc(entrega.notaConfirmacion) + '</dd></div>' : '')
                + (entrega.novedad ? '<div><dt>Novedad</dt><dd>' + F.esc(entrega.novedad) + '</dd></div>' : '')
                + '</dl>';
        } else if (pedido.estadoPago === 'VALIDADO' && pedido.estadoEntrega === 'EN_PREPARACION') {
            if (data.puedeAsignar) {
                const repartidores = data.repartidores || [];
                const opcionesRepartidor = repartidores.length
                    ? '<option value="">Selecciona un repartidor</option>' + repartidores.map(r =>
                        '<option value="' + r.idUsuario + '">' + F.esc(r.nombre) + '</option>').join('')
                    : '<option value="">No hay repartidores activos</option>';
                entregaContenido = '<form id="form-asignar-repartidor" class="ew-form">'
                    + '<div class="ew-field"><label for="asignar-repartidor">Repartidor activo *</label>'
                    + '<select id="asignar-repartidor" name="idRepartidor" required' + (repartidores.length ? '' : ' disabled') + '>'
                    + opcionesRepartidor + '</select></div>'
                    + '<button class="ew-btn ew-btn-primary" type="submit"' + (repartidores.length ? '' : ' disabled') + '>Asignar repartidor</button>'
                    + '<p class="ew-ayuda">La asignación crea la entrega en estado ASIGNADA para el repartidor seleccionado.</p></form>';
            } else {
                entregaContenido = '<p class="ew-ayuda">El pedido está en preparación y pendiente de asignación por Administrador o Coordinador Logístico.</p>';
            }
        } else {
            entregaContenido = '<p class="ew-ayuda">Aún no hay una entrega creada para este pedido.</p>';
        }

        const filasDetalle = detalles.map(d => '<tr>'
            + '<td><strong>' + F.esc(d.nombreProducto) + '</strong></td>'
            + '<td class="ew-numero">' + F.esc(d.cantidad) + '</td>'
            + '<td class="ew-numero">' + F.esc(d.precioUnitarioTexto) + '</td>'
            + '<td class="ew-numero"><strong>' + F.esc(d.subtotalTexto) + '</strong></td></tr>').join('');

        const contenido = cabecera('Pedido #' + pedido.idPedido, 'Creado el ' + pedido.fechaCreacionTexto + ' por ' + (pedido.nombreUsuario || 'el sistema') + '.',
            '<a class="ew-btn ew-btn-outline" href="#/pedidos">Volver a pedidos</a>'
            + (pedido.enlaceWhatsapp ? '<a class="ew-btn ew-btn-primary" target="_blank" rel="noopener" href="' + F.attr(pedido.enlaceWhatsapp) + '">Abrir WhatsApp</a>' : ''))
            + '<div class="ew-detalle-grid">'
            + '<section class="ew-card"><h2>Cliente y entrega</h2><dl class="ew-datos">'
            + '<div><dt>Cliente</dt><dd>' + F.esc(pedido.nombreCliente || '') + '</dd></div>'
            + '<div><dt>Teléfono</dt><dd>' + F.esc(pedido.telefonoCliente || '—') + '</dd></div>'
            + '<div><dt>Dirección de entrega</dt><dd>' + F.esc(pedido.direccionEntrega || pedido.direccionCliente || '—') + '</dd></div>'
            + '<div><dt>Estado del pago</dt><dd>' + F.badge(pedido.estadoPago, pedido.estadoPagoTexto) + '</dd></div>'
            + '<div><dt>Estado de la entrega</dt><dd>' + F.badge(pedido.estadoEntrega, pedido.estadoEntregaTexto) + '</dd></div>'
            + '<div><dt>Total del pedido</dt><dd><strong>' + F.esc(pedido.totalTexto) + '</strong></dd></div>'
            + '</dl></section>'
            + '<section class="ew-card"><h2>Pago</h2>'
            + (pago
                ? '<dl class="ew-datos">'
                    + '<div><dt>Monto</dt><dd>' + F.esc(pago.montoTexto) + '</dd></div>'
                    + '<div><dt>Método</dt><dd>' + F.esc(pago.metodo || '—') + '</dd></div>'
                    + '<div><dt>Referencia</dt><dd>' + F.esc(pago.referenciaComprobante || 'Sin referencia') + '</dd></div>'
                    + '<div><dt>Estado</dt><dd>' + F.badge(pago.estado, pago.estadoTexto) + '</dd></div>'
                    + '<div><dt>Validado por</dt><dd>' + F.esc(pago.nombreUsuarioValida || 'Pendiente') + '</dd></div>'
                    + '<div><dt>Fecha de validación</dt><dd>' + F.esc(pago.fechaValidacionTexto) + '</dd></div>'
                    + (pago.observacion ? '<div><dt>Observación</dt><dd>' + F.esc(pago.observacion) + '</dd></div>' : '')
                    + '</dl>'
                : '<p class="ew-ayuda">El pedido no tiene un pago asociado.</p>')
            + pagoAcciones
            + '</section></div>'
            + '<section class="ew-card"><h2>Entrega</h2>' + entregaContenido + '</section>'
            + '<section class="ew-card"><div class="ew-card-head"><h2>Productos del pedido</h2>'
            + F.badge(pedido.estadoPago, pedido.estadoPagoTexto) + '</div>'
            + '<div class="ew-table-wrap"><table class="ew-table"><thead><tr>'
            + '<th>Producto</th><th class="ew-numero">Cantidad</th><th class="ew-numero">Precio unitario</th><th class="ew-numero">Subtotal</th>'
            + '</tr></thead><tbody>' + filasDetalle + '</tbody>'
            + '<tfoot><tr><th colspan="3">Total</th><th class="ew-numero">' + F.esc(pedido.totalTexto) + '</th></tr></tfoot>'
            + '</table></div></section>';

        return {
            titulo: 'Pedido #' + pedido.idPedido, contenido,
            montar: function () {
                F.escuchar('#form-aprobar-pago', 'submit', async (ev, form) => {
                    const fd = new FormData(form);
                    await F.ejecutar(async () => {
                        const res = await F.api('/api/pedidos/validar-pago', 'POST', {
                            idPedido: id, decision: 'aprobar',
                            referencia: String(fd.get('referencia') || '').trim() || null
                        });
                        F.flashOk(res.mensaje || 'Pago aprobado correctamente.');
                    });
                });
                F.escuchar('#form-rechazar-pago', 'submit', async (ev, form) => {
                    const fd = new FormData(form);
                    const observacion = String(fd.get('observacion') || '').trim();
                    if (!observacion) throw new Error('Describe el motivo del rechazo del pago.');
                    await F.ejecutar(async () => {
                        const res = await F.api('/api/pedidos/validar-pago', 'POST', {
                            idPedido: id, decision: 'rechazar', observacion: observacion
                        });
                        F.flashOk(res.mensaje || 'Pago rechazado correctamente.');
                    });
                });
                F.escuchar('#form-asignar-repartidor', 'submit', async (ev, form) => {
                    const fd = new FormData(form);
                    const idRepartidor = Number(fd.get('idRepartidor'));
                    if (!idRepartidor) throw new Error('Selecciona un repartidor activo.');
                    await F.ejecutar(async () => {
                        const res = await F.api('/api/pedidos/asignar', 'POST', {
                            idPedido: id, idRepartidor: idRepartidor
                        });
                        F.flashOk(res.mensaje || 'Repartidor asignado correctamente.');
                    });
                });
            }
        };
    }

    /* ------------------------------ nuevo pedido ---------------------------- */

    async function vistaNuevoPedido() {
        const [clientes, productos] = await Promise.all([
            F.api('/api/pedidos/clientes'),
            F.api('/api/pedidos/productos')
        ]);

        function opcionesProducto() {
            return '<option value="">Selecciona un producto</option>' + productos.map(p =>
                '<option value="' + p.idProducto + '" data-stock="' + p.stockActual + '">'
                + F.esc(p.nombre) + ' · ' + F.esc(p.precioTexto) + ' · stock ' + F.esc(p.stockActual)
                + '</option>').join('');
        }

        function filaItem() {
            return '<div class="ew-fila-item js-item-pedido">'
                + '<div class="ew-field"><label>Producto *</label>'
                + '<select class="js-item-producto" required>' + opcionesProducto() + '</select></div>'
                + '<div class="ew-field"><label>Cantidad *</label>'
                + '<input class="js-item-cantidad" type="number" min="1" step="1" value="1" required></div>'
                + '<div class="ew-field"><label>Disponible</label>'
                + '<input class="js-item-disponible" type="text" readonly value="—"></div>'
                + '<button type="button" class="ew-btn ew-btn-peligro ew-btn-sm ew-item-quitar js-quitar-item">Quitar</button>'
                + '</div>';
        }

        const opcionesCliente = '<option value="">Cliente nuevo</option>' + clientes.map(c =>
            '<option value="' + c.idCliente + '" data-direccion="' + F.attr(c.direccion || '') + '">'
            + F.esc(c.nombre) + ' · ' + F.esc(c.telefono) + '</option>').join('');
        const metodos = {
            '': 'Selecciona un método', TRANSFERENCIA: 'Transferencia bancaria', NEQUI: 'Nequi',
            EFECTIVO: 'Efectivo', DAVIPLATA: 'Daviplata'
        };

        const contenido = cabecera('Nuevo pedido', 'Registra un pedido interno o de mostrador. El stock solo se descuenta cuando el pago sea aprobado.',
            '<a class="ew-btn ew-btn-outline" href="#/pedidos">Volver a pedidos</a>')
            + '<form id="form-nuevo-pedido" class="ew-form" novalidate>'
            + '<div class="ew-pedido-form-grid">'
            + '<section class="ew-card"><h2>Cliente y entrega</h2>'
            + '<div class="ew-field"><label for="ped-cliente">Cliente registrado</label>'
            + '<select id="ped-cliente" name="idCliente">' + opcionesCliente + '</select></div>'
            + '<div id="campos-cliente-nuevo" class="ew-grid-2">'
            + '<div class="ew-field"><label for="ped-nombre">Nombre completo *</label>'
            + '<input id="ped-nombre" name="nuevoNombre" type="text" maxlength="100" required></div>'
            + '<div class="ew-field"><label for="ped-telefono">Teléfono / WhatsApp *</label>'
            + '<input id="ped-telefono" name="nuevoTelefono" type="tel" maxlength="20" required></div>'
            + '<div class="ew-field"><label for="ped-email">Correo electrónico (opcional)</label>'
            + '<input id="ped-email" name="nuevoEmail" type="email" maxlength="120"></div>'
            + '<div class="ew-field"><label for="ped-direccion">Dirección de entrega *</label>'
            + '<input id="ped-direccion" name="direccionEntrega" type="text" maxlength="255" required></div></div>'
            + '</section>'
            + '<section class="ew-card"><h2>Pago</h2>'
            + '<div class="ew-field"><label for="ped-metodo">Método de pago *</label>'
            + '<select id="ped-metodo" name="metodoPago" required>' + F.opciones(Object.keys(metodos), '', metodos) + '</select></div>'
            + '<div class="ew-field"><label for="ped-referencia">Referencia del comprobante (opcional)</label>'
            + '<input id="ped-referencia" name="referencia" type="text" maxlength="100"></div>'
            + '<div class="ew-field"><label for="ped-nota">Nota (opcional)</label>'
            + '<textarea id="ped-nota" name="nota" maxlength="255" rows="2"></textarea></div>'
            + '<div class="ew-aviso-caja">El pedido queda con pago PENDIENTE. Un Administrador o Vendedor debe aprobar el pago antes de preparar y asignar la entrega.</div>'
            + '</section></div>'
            + '<section class="ew-card"><div class="ew-card-head"><div><h2>Productos</h2>'
            + '<p class="ew-ayuda">Las cantidades deben ser enteras y no superar el stock disponible.</p></div>'
            + '<button id="btn-agregar-item" type="button" class="ew-btn ew-btn-outline">Agregar producto</button></div>'
            + '<div id="items-pedido" class="ew-filas-productos">' + filaItem() + '</div></section>'
            + '<div class="ew-acciones"><button class="ew-btn ew-btn-primary" type="submit">Registrar pedido</button>'
            + '<a class="ew-btn ew-btn-outline" href="#/pedidos">Cancelar</a></div>'
            + '</form>';

        return {
            titulo: 'Nuevo pedido', contenido,
            montar: function () {
                const form = document.getElementById('form-nuevo-pedido');
                if (!form) return;
                const contenedorItems = document.getElementById('items-pedido');
                const selectCliente = document.getElementById('ped-cliente');
                const cajaNuevo = document.getElementById('campos-cliente-nuevo');
                const direccion = document.getElementById('ped-direccion');

                function actualizarCliente() {
                    const existente = selectCliente.value !== '';
                    cajaNuevo.hidden = existente;
                    cajaNuevo.querySelectorAll('input').forEach(input => { input.disabled = existente; });
                    if (existente) {
                        const opcion = selectCliente.options[selectCliente.selectedIndex];
                        if (opcion && !direccion.value.trim()) {
                            direccion.value = opcion.dataset.direccion || '';
                        }
                    }
                }

                function actualizarDisponible(fila) {
                    const select = fila.querySelector('.js-item-producto');
                    const disponible = fila.querySelector('.js-item-disponible');
                    const cantidad = fila.querySelector('.js-item-cantidad');
                    const opcion = select.options[select.selectedIndex];
                    if (!select.value || !opcion) {
                        disponible.value = '—';
                        cantidad.removeAttribute('max');
                        return;
                    }
                    const stock = Number(opcion.dataset.stock || 0);
                    disponible.value = stock + ' unidades';
                    if (stock > 0) cantidad.max = String(stock);
                    else cantidad.removeAttribute('max');
                }

                selectCliente.addEventListener('change', actualizarCliente);
                actualizarCliente();

                contenedorItems.addEventListener('change', ev => {
                    if (ev.target.classList.contains('js-item-producto')) {
                        actualizarDisponible(ev.target.closest('.js-item-pedido'));
                    }
                });
                contenedorItems.addEventListener('click', ev => {
                    const boton = ev.target.closest('.js-quitar-item');
                    if (!boton) return;
                    const fila = boton.closest('.js-item-pedido');
                    const filas = contenedorItems.querySelectorAll('.js-item-pedido');
                    if (filas.length > 1) {
                        fila.remove();
                    } else {
                        fila.querySelector('.js-item-producto').value = '';
                        fila.querySelector('.js-item-cantidad').value = '1';
                        actualizarDisponible(fila);
                    }
                });
                document.getElementById('btn-agregar-item').addEventListener('click', () => {
                    contenedorItems.insertAdjacentHTML('beforeend', filaItem());
                    actualizarDisponible(contenedorItems.lastElementChild);
                });
                contenedorItems.querySelectorAll('.js-item-pedido').forEach(actualizarDisponible);

                form.addEventListener('submit', async ev => {
                    ev.preventDefault();
                    try {
                        const fd = new FormData(form);
                        const idCliente = fd.get('idCliente') ? Number(fd.get('idCliente')) : null;
                        const items = [];
                        for (const fila of contenedorItems.querySelectorAll('.js-item-pedido')) {
                            const select = fila.querySelector('.js-item-producto');
                            if (!select.value) continue;
                            const idProducto = Number(select.value);
                            const cantidad = Number(fila.querySelector('.js-item-cantidad').value);
                            if (!Number.isInteger(cantidad) || cantidad < 1) {
                                throw new Error('Cada cantidad debe ser un número entero mayor o igual a 1.');
                            }
                            if (items.some(i => i.idProducto === idProducto)) {
                                throw new Error('No repitas el mismo producto en el pedido.');
                            }
                            items.push({ idProducto: idProducto, cantidad: cantidad });
                        }
                        if (!items.length) throw new Error('Agrega al menos un producto al pedido.');
                        const direccionEntrega = String(fd.get('direccionEntrega') || '').trim();
                        if (!direccionEntrega) throw new Error('La dirección de entrega es obligatoria.');
                        const payload = {
                            idCliente: idCliente,
                            nuevoNombre: String(fd.get('nuevoNombre') || '').trim() || null,
                            nuevoTelefono: String(fd.get('nuevoTelefono') || '').trim() || null,
                            nuevoEmail: String(fd.get('nuevoEmail') || '').trim() || null,
                            direccionEntrega: direccionEntrega,
                            items: items,
                            metodoPago: String(fd.get('metodoPago') || ''),
                            referencia: String(fd.get('referencia') || '').trim() || null,
                            nota: String(fd.get('nota') || '').trim() || null
                        };
                        const pedido = await F.api('/api/pedidos', 'POST', payload);
                        F.flashOk('Pedido #' + pedido.idPedido + ' registrado. El pago queda pendiente de validación manual.');
                        F.ir('/pedidos/' + pedido.idPedido);
                    } catch (error) {
                        F.manejarError(error);
                    }
                });
            }
        };
    }

    /* --------------------------------- rutas -------------------------------- */

    async function vistaRutas() {
        const [rutas, repartidores] = await Promise.all([
            F.api('/api/pedidos/rutas'),
            F.api('/api/pedidos/repartidores')
        ]);
        const opcionesRepartidor = repartidores.length
            ? '<option value="">Selecciona un repartidor</option>' + repartidores.map(r =>
                '<option value="' + r.idUsuario + '">' + F.esc(r.nombre) + '</option>').join('')
            : '<option value="">No hay repartidores activos</option>';

        const filas = rutas.length ? rutas.map(r => '<tr>'
            + '<td><strong>#' + F.esc(r.idRuta) + '</strong></td>'
            + '<td><strong>' + F.esc(r.nombre) + '</strong></td>'
            + '<td>' + F.esc(r.fechaTexto) + '</td>'
            + '<td>' + F.esc(r.nombreRepartidor || '—') + '</td>'
            + '<td class="ew-numero">' + F.esc(r.totalEntregas || 0) + '</td>'
            + '<td><a class="ew-btn ew-btn-primary ew-btn-sm" href="#/rutas/' + r.idRuta + '">Gestionar ruta</a></td></tr>').join('')
            : '<tr><td colspan="6"><div class="ew-vacio"><p>Aún no hay rutas creadas.</p></div></td></tr>';

        const contenido = cabecera('Rutas de entrega', 'Organiza las visitas por repartidor, asigna entregas y define el orden de recorrido.')
            + '<div class="ew-dos-columnas">'
            + '<section class="ew-card"><h2>Rutas registradas</h2>'
            + '<div class="ew-table-wrap"><table class="ew-table"><thead><tr>'
            + '<th>#</th><th>Ruta</th><th>Fecha</th><th>Repartidor</th><th class="ew-numero">Entregas</th><th></th>'
            + '</tr></thead><tbody>' + filas + '</tbody></table></div></section>'
            + '<aside class="ew-card"><h2>Nueva ruta</h2>'
            + '<form id="form-nueva-ruta" class="ew-form" novalidate>'
            + '<div class="ew-field"><label for="ruta-repartidor">Repartidor *</label>'
            + '<select id="ruta-repartidor" name="idRepartidor" required' + (repartidores.length ? '' : ' disabled') + '>'
            + opcionesRepartidor + '</select></div>'
            + '<div class="ew-field"><label for="ruta-nombre">Nombre de la ruta *</label>'
            + '<input id="ruta-nombre" name="nombre" type="text" maxlength="100" required placeholder="Ej. Ruta Sabana Centro"></div>'
            + '<div class="ew-field"><label for="ruta-fecha">Fecha *</label>'
            + '<input id="ruta-fecha" name="fecha" type="date" required value="' + F.attr(F.hoy()) + '"></div>'
            + '<button class="ew-btn ew-btn-primary ew-btn-bloque" type="submit"' + (repartidores.length ? '' : ' disabled') + '>Crear ruta</button>'
            + '<p class="ew-ayuda">Después de crearla podrás agregar entregas asignadas al mismo repartidor y ordenar las visitas.</p>'
            + '</form></aside></div>';

        return {
            titulo: 'Rutas', contenido,
            montar: function () {
                F.escuchar('#form-nueva-ruta', 'submit', async (ev, form) => {
                    const fd = new FormData(form);
                    const idRepartidor = Number(fd.get('idRepartidor'));
                    if (!idRepartidor) throw new Error('Selecciona un repartidor activo.');
                    const payload = {
                        idRepartidor: idRepartidor,
                        nombre: String(fd.get('nombre') || '').trim(),
                        fecha: String(fd.get('fecha') || '')
                    };
                    try {
                        const ruta = await F.api('/api/pedidos/rutas', 'POST', payload);
                        F.flashOk('Ruta "' + ruta.nombre + '" creada correctamente.');
                        F.ir('/rutas/' + ruta.idRuta);
                    } catch (error) {
                        F.manejarError(error);
                    }
                });
            }
        };
    }

    async function vistaDetalleRuta(ctx) {
        const id = Number(ctx.params.id);
        const data = await F.api('/api/pedidos/rutas/' + encodeURIComponent(id));
        const ruta = data.ruta;
        const entregasRuta = data.entregasRuta || [];
        const disponibles = data.entregasDisponibles || [];

        const filas = entregasRuta.length ? entregasRuta.map((e, indice) => '<tr>'
            + '<td><input class="ew-input-orden js-orden-entrega" type="number" min="1" step="1" required data-id="'
            + e.idEntrega + '" value="' + (e.ordenVisita || indice + 1) + '" aria-label="Orden de la entrega del pedido '
            + e.idPedido + '"></td>'
            + '<td><strong>#' + F.esc(e.idPedido) + '</strong></td>'
            + '<td><strong>' + F.esc(e.nombreCliente || 'Cliente') + '</strong><br><small class="ew-texto-suave">'
            + F.esc(e.telefonoCliente || '') + '</small></td>'
            + '<td>' + F.esc(e.direccionEntrega || '—') + '</td>'
            + '<td>' + F.badge(e.estado, e.estadoTexto) + '</td>'
            + '<td><a class="ew-btn ew-btn-outline ew-btn-sm" href="#/pedidos/' + e.idPedido + '">Ver pedido</a></td></tr>').join('')
            : '<tr><td colspan="6"><div class="ew-vacio"><p>Esta ruta todavía no tiene entregas asignadas.</p></div></td></tr>';

        const contenido = cabecera('Ruta: ' + ruta.nombre, 'Repartidor: ' + (ruta.nombreRepartidor || '—') + ' · Fecha: ' + ruta.fechaTexto,
            '<a class="ew-btn ew-btn-outline" href="#/rutas">Volver a rutas</a>')
            + '<section class="ew-card"><div class="ew-card-head"><div><h2>Visitas de la ruta</h2>'
            + '<p class="ew-ayuda">Ajusta el número de orden de cada entrega y guarda el recorrido.</p></div>'
            + (entregasRuta.length ? '<button class="ew-btn ew-btn-primary" type="submit" form="form-ordenar-ruta">Guardar orden</button>' : '')
            + '</div>'
            + '<form id="form-ordenar-ruta">'
            + '<div class="ew-table-wrap"><table class="ew-table"><thead><tr>'
            + '<th>Orden</th><th>Pedido</th><th>Cliente</th><th>Dirección</th><th>Estado</th><th></th>'
            + '</tr></thead><tbody>' + filas + '</tbody></table></div></form></section>'
            + '<section class="ew-card"><h2>Agregar entregas a la ruta</h2>'
            + (disponibles.length
                ? '<form id="form-agregar-entregas" class="ew-form">'
                    + '<p class="ew-ayuda">Solo se muestran entregas en estado ASIGNADA del repartidor ' + F.esc(ruta.nombreRepartidor || '') + ' que aún no pertenecen a una ruta.</p>'
                    + disponibles.map(e => '<div class="ew-panel-inline"><div class="ew-field ew-field-check">'
                        + '<label><input type="checkbox" name="entrega" value="' + e.idEntrega + '"> '
                        + '<strong>Pedido #' + F.esc(e.idPedido) + '</strong> · ' + F.esc(e.nombreCliente || 'Cliente')
                        + ' · ' + F.esc(e.direccionEntrega || '') + ' · ' + F.esc(e.totalPedidoTexto || '') + '</label></div></div>').join('')
                    + '<div class="ew-acciones"><button class="ew-btn ew-btn-primary" type="submit">Agregar seleccionadas</button></div></form>'
                : '<p class="ew-ayuda">No hay entregas ASIGNADAS sin ruta para este repartidor.</p>')
            + '</section>';

        return {
            titulo: 'Ruta ' + ruta.nombre, contenido,
            montar: function () {
                F.escuchar('#form-ordenar-ruta', 'submit', async ev => {
                    const orden = Array.from(document.querySelectorAll('.js-orden-entrega')).map(input => ({
                        idEntrega: Number(input.dataset.id),
                        orden: Number(input.value)
                    }));
                    if (!orden.length) throw new Error('La ruta no tiene entregas para ordenar.');
                    for (const item of orden) {
                        if (!Number.isInteger(item.orden) || item.orden < 1) {
                            throw new Error('Cada entrega debe tener un número de orden entero mayor o igual a 1.');
                        }
                    }
                    await F.ejecutar(async () => {
                        const res = await F.api('/api/pedidos/rutas/ordenar', 'POST', { idRuta: id, orden: orden });
                        F.flashOk(res.mensaje || 'Orden de visitas actualizado correctamente.');
                    });
                });
                F.escuchar('#form-agregar-entregas', 'submit', async ev => {
                    const seleccionadas = Array.from(document.querySelectorAll('input[name="entrega"]:checked'))
                        .map(input => Number(input.value));
                    if (!seleccionadas.length) throw new Error('Selecciona al menos una entrega para agregar.');
                    await F.ejecutar(async () => {
                        const res = await F.api('/api/pedidos/rutas/agregar', 'POST', {
                            idRuta: id, idEntregas: seleccionadas
                        });
                        F.flashOk(res.mensaje || 'Entregas agregadas a la ruta correctamente.');
                    });
                });
            }
        };
    }

    /* ------------------------------- repartidor ----------------------------- */

    async function vistaRepartidor() {
        const entregas = await F.api('/api/repartidor/entregas');
        const pendientes = entregas.filter(e => e.estado === 'ASIGNADA' || e.estado === 'EN_CAMINO').length;

        const tarjetas = entregas.length ? entregas.map(e => {
            const telefono = String(e.telefonoCliente || '').replace(/[^0-9+]/g, '');
            let acciones = '';
            if (e.estado === 'ASIGNADA') {
                acciones = '<form class="js-iniciar-entrega" data-id="' + e.idEntrega + '">'
                    + '<button class="ew-btn ew-btn-primary ew-btn-bloque" type="submit">Iniciar entrega</button></form>';
            } else if (e.estado === 'EN_CAMINO') {
                acciones = '<div class="ew-entrega-acciones">'
                    + '<form class="ew-panel-inline ew-form js-confirmar-entrega" data-id="' + e.idEntrega + '" novalidate>'
                    + '<h3>Confirmar entrega</h3>'
                    + '<div class="ew-field"><label for="recibe-' + e.idEntrega + '">Nombre de quien recibe *</label>'
                    + '<input id="recibe-' + e.idEntrega + '" name="nombreRecibe" type="text" maxlength="100" required></div>'
                    + '<div class="ew-field"><label for="nota-' + e.idEntrega + '">Nota (opcional)</label>'
                    + '<input id="nota-' + e.idEntrega + '" name="nota" type="text" maxlength="255"></div>'
                    + '<button class="ew-btn ew-btn-primary" type="submit">Confirmar entrega</button></form>'
                    + '<form class="ew-panel-inline ew-form js-novedad-entrega" data-id="' + e.idEntrega + '" novalidate>'
                    + '<h3>Reportar novedad</h3>'
                    + '<div class="ew-field"><label for="tipo-novedad-' + e.idEntrega + '">Tipo de novedad *</label>'
                    + '<select id="tipo-novedad-' + e.idEntrega + '" name="tipoNovedad" required>'
                    + F.opciones(['REPROGRAMADO', 'FALLIDO'], 'REPROGRAMADO', { REPROGRAMADO: 'Reprogramado', FALLIDO: 'Fallido' })
                    + '</select></div>'
                    + '<div class="ew-field"><label for="novedad-' + e.idEntrega + '">Descripción *</label>'
                    + '<textarea id="novedad-' + e.idEntrega + '" name="novedad" maxlength="255" required></textarea></div>'
                    + '<button class="ew-btn ew-btn-outline" type="submit">Registrar novedad</button></form></div>';
            } else if (e.estado === 'ENTREGADO') {
                acciones = '<div class="ew-panel-inline"><strong>Entregado a:</strong> ' + F.esc(e.nombreRecibe || '—')
                    + '<br><small class="ew-texto-suave">' + F.esc(F.fechaHora(e.fechaConfirmacion))
                    + (e.notaConfirmacion ? ' · ' + F.esc(e.notaConfirmacion) : '') + '</small></div>';
            } else {
                acciones = '<div class="ew-panel-inline"><strong>Novedad:</strong> ' + F.esc(e.novedad || 'Sin descripción')
                    + '<br><small class="ew-texto-suave">' + F.esc(F.fechaHora(e.fechaActualizacion)) + '</small></div>';
            }
            return '<article class="ew-card ew-entrega-card">'
                + '<div class="ew-entrega-head"><div><h2>Pedido #' + F.esc(e.idPedido) + '</h2>'
                + '<p class="ew-texto-suave">' + F.esc(e.nombreCliente || 'Cliente') + '</p></div>'
                + F.badge(e.estado, e.estadoTexto) + '</div>'
                + '<dl class="ew-datos ew-datos-compactos">'
                + '<div><dt>Dirección</dt><dd>' + F.esc(e.direccionEntrega || '—') + '</dd></div>'
                + '<div><dt>Teléfono</dt><dd>' + (telefono
                    ? '<a href="tel:' + F.attr(telefono) + '">' + F.esc(e.telefonoCliente) + '</a>'
                    : F.esc(e.telefonoCliente || '—')) + '</dd></div>'
                + '<div><dt>Total del pedido</dt><dd>' + F.esc(e.totalPedidoTexto || '—') + '</dd></div>'
                + '<div><dt>Ruta</dt><dd>' + F.esc(e.nombreRuta || 'Sin ruta asignada')
                + (e.ordenVisita ? ' · visita #' + F.esc(e.ordenVisita) : '') + '</dd></div>'
                + '<div><dt>Asignada</dt><dd>' + F.esc(e.fechaAsignacionTexto || F.fechaHora(e.fechaAsignacion)) + '</dd></div>'
                + (e.fechaSalida ? '<div><dt>Salida</dt><dd>' + F.esc(F.fechaHora(e.fechaSalida)) + '</dd></div>' : '')
                + '</dl>' + acciones + '</article>';
        }).join('') : '<div class="ew-vacio"><p>No tienes entregas asignadas por el momento.</p></div>';

        const contenido = cabecera('Mis entregas', 'Consulta tus entregas asignadas, inicia el recorrido, confirma la entrega o reporta una novedad.',
            '<span class="ew-badge ew-badge-suave">' + pendientes + ' pendientes</span>')
            + '<div class="ew-entregas-grid">' + tarjetas + '</div>';

        return {
            titulo: 'Mis entregas', contenido,
            montar: function () {
                F.escuchar('.js-iniciar-entrega', 'submit', async (ev, form) => {
                    await F.ejecutar(async () => {
                        const res = await F.api('/api/repartidor/entregas/iniciar', 'POST', {
                            idEntrega: Number(form.dataset.id)
                        });
                        F.flashOk(res.mensaje || 'Entrega marcada como en camino.');
                    });
                });
                F.escuchar('.js-confirmar-entrega', 'submit', async (ev, form) => {
                    const fd = new FormData(form);
                    const nombreRecibe = String(fd.get('nombreRecibe') || '').trim();
                    if (!nombreRecibe) throw new Error('Ingresa el nombre de quien recibe la entrega.');
                    await F.ejecutar(async () => {
                        const res = await F.api('/api/repartidor/entregas/confirmar', 'POST', {
                            idEntrega: Number(form.dataset.id),
                            nombreRecibe: nombreRecibe,
                            nota: String(fd.get('nota') || '').trim() || null
                        });
                        F.flashOk(res.mensaje || 'Entrega confirmada correctamente.');
                    });
                });
                F.escuchar('.js-novedad-entrega', 'submit', async (ev, form) => {
                    const fd = new FormData(form);
                    const novedad = String(fd.get('novedad') || '').trim();
                    if (!novedad) throw new Error('Describe la novedad presentada en la entrega.');
                    await F.ejecutar(async () => {
                        const res = await F.api('/api/repartidor/entregas/novedad', 'POST', {
                            idEntrega: Number(form.dataset.id),
                            tipoNovedad: String(fd.get('tipoNovedad') || ''),
                            novedad: novedad
                        });
                        F.flashOk(res.mensaje || 'Novedad registrada correctamente.');
                    });
                });
            }
        };
    }

    F.registrarPrivada('/pedidos', [1, 3, 4], 'pedidos', vistaPedidos);
    F.registrarPrivada('/pedidos/nuevo', [1, 3, 4], 'pedidos', vistaNuevoPedido);
    F.registrarPrivada('/pedidos/:id', [1, 3, 4], 'pedidos', vistaDetallePedido);
    F.registrarPrivada('/rutas', [1, 3], 'rutas', vistaRutas);
    F.registrarPrivada('/rutas/:id', [1, 3], 'rutas', vistaDetalleRuta);
    F.registrarPrivada('/repartidor', [5], 'repartidor', vistaRepartidor);
})();
