/* Fresitas · vistas privadas de inventario: productos, insumos, movimientos y reportes */
(function () {
    'use strict';
    const F = window.F;

    function subnav(activa) {
        const enlaces = [
            ['/inventario/productos', 'Productos'],
            ['/inventario/insumos', 'Insumos'],
            ['/inventario/movimientos', 'Movimientos'],
            ['/inventario/reporte', 'Reporte']
        ];
        return '<nav class="ew-subnav" aria-label="Secciones de inventario">'
            + enlaces.map(([ruta, texto]) => '<a class="ew-subnav-link'
                + (activa === ruta ? ' activo' : '') + '" href="#' + ruta + '">' + texto + '</a>').join('')
            + '</nav>';
    }

    function categoriasDe(items) {
        return Array.from(new Set((items || []).map(i => i.categoria).filter(Boolean))).sort();
    }

    function cabecera(titulo, descripcion, acciones) {
        return '<div class="ew-page-cabecera"><div><h1>' + F.esc(titulo) + '</h1>'
            + '<p class="ew-texto-suave">' + F.esc(descripcion) + '</p></div>'
            + (acciones ? '<div class="ew-acciones">' + acciones + '</div>' : '') + '</div>';
    }

    /* ------------------------------- productos ------------------------------ */

    async function vistaProductos(ctx) {
        const q = ctx.query.q || '';
        const categoria = ctx.query.categoria || '';
        const alerta = ctx.query.alerta === '1';
        const editarId = ctx.query.editar ? Number(ctx.query.editar) : null;

        const [productos, todos] = await Promise.all([
            F.api('/api/inventario/productos' + F.qs({ q, categoria, alerta: alerta ? '1' : '' })),
            F.api('/api/inventario/productos')
        ]);
        const categorias = categoriasDe(todos);
        const editando = editarId ? todos.find(p => Number(p.idProducto) === editarId) : null;
        const mostrarFormulario = ctx.query.nuevo === '1' || !!editando;

        const formulario = mostrarFormulario
            ? '<section class="ew-card" id="panel-producto">'
                + '<div class="ew-card-head"><div><span class="ew-eyebrow">Catálogo interno</span>'
                + '<h2>' + (editando ? 'Editar producto' : 'Nuevo producto') + '</h2></div>'
                + '<a class="ew-btn ew-btn-outline ew-btn-sm" href="#/inventario/productos">Cerrar</a></div>'
                + '<form id="form-producto" class="ew-form" novalidate>'
                + '<input type="hidden" name="idProducto" value="' + (editando ? editando.idProducto : '') + '">'
                + '<div class="ew-grid-2">'
                + '<div class="ew-field"><label for="prod-nombre">Nombre *</label>'
                + '<input id="prod-nombre" name="nombre" type="text" maxlength="120" required value="'
                + F.attr(editando ? editando.nombre : '') + '"></div>'
                + '<div class="ew-field"><label for="prod-categoria">Categoría *</label>'
                + '<input id="prod-categoria" name="categoria" type="text" maxlength="60" required value="'
                + F.attr(editando ? editando.categoria : '') + '"></div>'
                + '<div class="ew-field"><label for="prod-unidad">Unidad de venta *</label>'
                + '<input id="prod-unidad" name="unidad" type="text" maxlength="30" required placeholder="Unidad, caja, docena" value="'
                + F.attr(editando ? editando.unidad : 'Unidad') + '"></div>'
                + '<div class="ew-field"><label for="prod-precio">Precio unitario (COP) *</label>'
                + '<input id="prod-precio" name="precio" type="number" min="0" step="0.01" required value="'
                + F.attr(editando ? editando.precio : '') + '"></div>'
                + '<div class="ew-field"><label for="prod-minimo">Stock mínimo *</label>'
                + '<input id="prod-minimo" name="stockMinimo" type="number" min="0" step="1" required value="'
                + F.attr(editando ? editando.stockMinimo : 5) + '"></div>'
                + '<div class="ew-field"><label for="prod-imagen">URL de imagen (opcional)</label>'
                + '<input id="prod-imagen" name="imagenUrl" type="text" maxlength="255" placeholder="/assets/img/fresas-crema-clasica.png" value="'
                + F.attr(editando ? (editando.imagenUrl || '') : '') + '"></div></div>'
                + '<div class="ew-field ew-field-check"><label for="prod-activo">'
                + '<input id="prod-activo" name="activo" type="checkbox"' + (!editando || editando.activo ? ' checked' : '') + '> Producto activo para venta</label></div>'
                + '<p class="ew-ayuda">El stock actual solo cambia con movimientos de inventario o al aprobar el pago de un pedido.</p>'
                + '<div class="ew-acciones"><button class="ew-btn ew-btn-primary" type="submit">'
                + (editando ? 'Guardar cambios' : 'Crear producto') + '</button>'
                + '<a class="ew-btn ew-btn-outline" href="#/inventario/productos">Cancelar</a></div>'
                + '</form></section>'
            : '';

        const filas = productos.length ? productos.map(p => '<tr>'
            + '<td><div class="ew-producto-celda"><img class="ew-miniatura" src="' + F.attr(F.imagenProducto(p)) + '" alt="">'
            + '<div><strong>' + F.esc(p.nombre) + '</strong><small class="ew-texto-suave">' + F.esc(p.categoria)
            + ' · ' + F.esc(p.unidad) + '</small></div></div></td>'
            + '<td>' + F.esc(p.precioTexto) + '</td>'
            + '<td><strong>' + F.esc(p.stockActual) + '</strong> <small class="ew-texto-suave">/ mín. ' + F.esc(p.stockMinimo) + '</small></td>'
            + '<td>' + (p.stockBajo
                ? F.badge('FALLIDO', 'Stock bajo')
                : F.badge('VALIDADO', 'Disponible')) + '</td>'
            + '<td>' + (p.activo ? F.badge('VALIDADO', 'Activo') : F.badge('CANCELADO', 'Inactivo')) + '</td>'
            + '<td><div class="ew-acciones-tabla">'
            + '<a class="ew-btn ew-btn-outline ew-btn-sm" href="#/inventario/productos?editar=' + p.idProducto + '">Editar</a>'
            + '<form class="js-eliminar-producto" data-id="' + p.idProducto + '" data-nombre="' + F.attr(p.nombre) + '">'
            + '<button class="ew-btn ew-btn-peligro ew-btn-sm" type="submit">Eliminar</button></form>'
            + '</div></td></tr>').join('')
            : '<tr><td colspan="6"><div class="ew-vacio"><p>No hay productos que coincidan con los filtros.</p></div></td></tr>';

        const contenido = subnav('/inventario/productos')
            + cabecera('Inventario de productos', 'Gestiona el catálogo de productos terminados, precios, stock mínimo y disponibilidad.',
                '<a class="ew-btn ew-btn-primary" href="#/inventario/productos?nuevo=1">Nuevo producto</a>')
            + formulario
            + '<section class="ew-card">'
            + '<form id="form-filtro-productos" class="ew-filtros-inline">'
            + '<div class="ew-field-inline"><label for="fp-q">Buscar</label>'
            + '<input id="fp-q" name="q" type="search" maxlength="80" placeholder="Nombre o categoría" value="' + F.attr(q) + '"></div>'
            + '<div class="ew-field-inline"><label for="fp-categoria">Categoría</label>'
            + '<select id="fp-categoria" name="categoria">'
            + F.opciones([''].concat(categorias), categoria, Object.assign({ '': 'Todas las categorías' })) + '</select></div>'
            + '<div class="ew-field-inline"><label for="fp-alerta">Stock</label>'
            + '<select id="fp-alerta" name="alerta">'
            + F.opciones(['', '1'], alerta ? '1' : '', { '': 'Todos', '1': 'Solo stock bajo' }) + '</select></div>'
            + '<button class="ew-btn ew-btn-primary" type="submit">Filtrar</button>'
            + '<a class="ew-btn ew-btn-outline" href="#/inventario/productos">Limpiar</a></form>'
            + '<div class="ew-table-wrap"><table class="ew-table"><thead><tr>'
            + '<th>Producto</th><th>Precio</th><th>Stock</th><th>Alerta</th><th>Estado</th><th>Acciones</th>'
            + '</tr></thead><tbody>' + filas + '</tbody></table></div></section>';

        return {
            titulo: 'Productos', contenido,
            montar: function () {
                F.escuchar('#form-filtro-productos', 'submit', (ev, form) => {
                    const fd = new FormData(form);
                    F.ir('/inventario/productos' + F.qs({
                        q: fd.get('q'), categoria: fd.get('categoria'), alerta: fd.get('alerta')
                    }));
                });
                F.escuchar('#form-producto', 'submit', async (ev, form) => {
                    const fd = new FormData(form);
                    const precioTexto = String(fd.get('precio') || '').trim();
                    const precio = Number(precioTexto.replace(',', '.'));
                    if (!precioTexto || !Number.isFinite(precio) || precio < 0) {
                        throw new Error('El precio debe ser un número mayor o igual a cero.');
                    }
                    const minimoTexto = String(fd.get('stockMinimo') || '').trim();
                    const stockMinimo = minimoTexto === '' ? null : Number(minimoTexto);
                    if (stockMinimo !== null && (!Number.isInteger(stockMinimo) || stockMinimo < 0)) {
                        throw new Error('El stock mínimo debe ser un número entero mayor o igual a cero.');
                    }
                    const payload = {
                        idProducto: fd.get('idProducto') ? Number(fd.get('idProducto')) : null,
                        nombre: String(fd.get('nombre') || '').trim(),
                        categoria: String(fd.get('categoria') || '').trim(),
                        unidad: String(fd.get('unidad') || '').trim(),
                        precio: precio,
                        stockMinimo: stockMinimo,
                        imagenUrl: String(fd.get('imagenUrl') || '').trim() || null,
                        activo: form.querySelector('input[name="activo"]').checked
                    };
                    await F.ejecutar(() => F.api('/api/inventario/productos', 'POST', payload),
                        payload.idProducto ? 'Producto actualizado correctamente.' : 'Producto creado correctamente.',
                        '/inventario/productos');
                });
                F.escuchar('.js-eliminar-producto', 'submit', async (ev, form) => {
                    if (!window.confirm('¿Eliminar el producto "' + form.dataset.nombre + '"?')) return;
                    await F.ejecutar(() => F.api('/api/inventario/productos/' + form.dataset.id, 'DELETE'),
                        'Producto eliminado correctamente.');
                });
            }
        };
    }

    /* -------------------------------- insumos ------------------------------- */

    async function vistaInsumos(ctx) {
        const q = ctx.query.q || '';
        const categoria = ctx.query.categoria || '';
        const alerta = ctx.query.alerta === '1';
        const editarId = ctx.query.editar ? Number(ctx.query.editar) : null;

        const [insumos, todos] = await Promise.all([
            F.api('/api/inventario/insumos' + F.qs({ q, categoria, alerta: alerta ? '1' : '' })),
            F.api('/api/inventario/insumos')
        ]);
        const categorias = categoriasDe(todos);
        const editando = editarId ? todos.find(i => Number(i.idInsumo) === editarId) : null;
        const mostrarFormulario = ctx.query.nuevo === '1' || !!editando;

        const formulario = mostrarFormulario
            ? '<section class="ew-card" id="panel-insumo">'
                + '<div class="ew-card-head"><div><span class="ew-eyebrow">Materias primas</span>'
                + '<h2>' + (editando ? 'Editar insumo' : 'Nuevo insumo') + '</h2></div>'
                + '<a class="ew-btn ew-btn-outline ew-btn-sm" href="#/inventario/insumos">Cerrar</a></div>'
                + '<form id="form-insumo" class="ew-form" novalidate>'
                + '<input type="hidden" name="idInsumo" value="' + (editando ? editando.idInsumo : '') + '">'
                + '<div class="ew-grid-2">'
                + '<div class="ew-field"><label for="ins-nombre">Nombre *</label>'
                + '<input id="ins-nombre" name="nombre" type="text" maxlength="120" required value="'
                + F.attr(editando ? editando.nombre : '') + '"></div>'
                + '<div class="ew-field"><label for="ins-categoria">Categoría *</label>'
                + '<input id="ins-categoria" name="categoria" type="text" maxlength="60" required value="'
                + F.attr(editando ? editando.categoria : '') + '"></div>'
                + '<div class="ew-field"><label for="ins-unidad">Unidad de medida *</label>'
                + '<input id="ins-unidad" name="unidad" type="text" maxlength="30" required placeholder="kg, litro, unidad" value="'
                + F.attr(editando ? editando.unidad : 'Unidad') + '"></div>'
                + '<div class="ew-field"><label for="ins-costo">Costo unitario (COP) *</label>'
                + '<input id="ins-costo" name="costoUnitario" type="number" min="0" step="0.01" required value="'
                + F.attr(editando ? editando.costoUnitario : '') + '"></div>'
                + '<div class="ew-field"><label for="ins-minimo">Stock mínimo *</label>'
                + '<input id="ins-minimo" name="stockMinimo" type="number" min="0" step="1" required value="'
                + F.attr(editando ? editando.stockMinimo : 5) + '"></div></div>'
                + '<div class="ew-field ew-field-check"><label for="ins-activo">'
                + '<input id="ins-activo" name="activo" type="checkbox"' + (!editando || editando.activo ? ' checked' : '') + '> Insumo activo</label></div>'
                + '<p class="ew-ayuda">Producto e insumo son inventarios independientes. El stock actual se modifica con movimientos.</p>'
                + '<div class="ew-acciones"><button class="ew-btn ew-btn-primary" type="submit">'
                + (editando ? 'Guardar cambios' : 'Crear insumo') + '</button>'
                + '<a class="ew-btn ew-btn-outline" href="#/inventario/insumos">Cancelar</a></div>'
                + '</form></section>'
            : '';

        const filas = insumos.length ? insumos.map(i => '<tr>'
            + '<td><strong>' + F.esc(i.nombre) + '</strong><br><small class="ew-texto-suave">' + F.esc(i.categoria) + '</small></td>'
            + '<td>' + F.esc(i.costoUnitarioTexto) + ' <small class="ew-texto-suave">/ ' + F.esc(i.unidad) + '</small></td>'
            + '<td><strong>' + F.esc(i.stockActual) + '</strong> <small class="ew-texto-suave">/ mín. ' + F.esc(i.stockMinimo) + '</small></td>'
            + '<td>' + (i.stockBajo
                ? F.badge('FALLIDO', 'Stock bajo')
                : F.badge('VALIDADO', 'Disponible')) + '</td>'
            + '<td>' + (i.activo ? F.badge('VALIDADO', 'Activo') : F.badge('CANCELADO', 'Inactivo')) + '</td>'
            + '<td><div class="ew-acciones-tabla">'
            + '<a class="ew-btn ew-btn-outline ew-btn-sm" href="#/inventario/insumos?editar=' + i.idInsumo + '">Editar</a>'
            + '<form class="js-eliminar-insumo" data-id="' + i.idInsumo + '" data-nombre="' + F.attr(i.nombre) + '">'
            + '<button class="ew-btn ew-btn-peligro ew-btn-sm" type="submit">Eliminar</button></form>'
            + '</div></td></tr>').join('')
            : '<tr><td colspan="6"><div class="ew-vacio"><p>No hay insumos que coincidan con los filtros.</p></div></td></tr>';

        const contenido = subnav('/inventario/insumos')
            + cabecera('Inventario de insumos', 'Controla materias primas y materiales con stock independiente del catálogo de productos.',
                '<a class="ew-btn ew-btn-primary" href="#/inventario/insumos?nuevo=1">Nuevo insumo</a>')
            + formulario
            + '<section class="ew-card">'
            + '<form id="form-filtro-insumos" class="ew-filtros-inline">'
            + '<div class="ew-field-inline"><label for="fi-q">Buscar</label>'
            + '<input id="fi-q" name="q" type="search" maxlength="80" placeholder="Nombre o categoría" value="' + F.attr(q) + '"></div>'
            + '<div class="ew-field-inline"><label for="fi-categoria">Categoría</label>'
            + '<select id="fi-categoria" name="categoria">'
            + F.opciones([''].concat(categorias), categoria, Object.assign({ '': 'Todas las categorías' })) + '</select></div>'
            + '<div class="ew-field-inline"><label for="fi-alerta">Stock</label>'
            + '<select id="fi-alerta" name="alerta">'
            + F.opciones(['', '1'], alerta ? '1' : '', { '': 'Todos', '1': 'Solo stock bajo' }) + '</select></div>'
            + '<button class="ew-btn ew-btn-primary" type="submit">Filtrar</button>'
            + '<a class="ew-btn ew-btn-outline" href="#/inventario/insumos">Limpiar</a></form>'
            + '<div class="ew-table-wrap"><table class="ew-table"><thead><tr>'
            + '<th>Insumo</th><th>Costo unitario</th><th>Stock</th><th>Alerta</th><th>Estado</th><th>Acciones</th>'
            + '</tr></thead><tbody>' + filas + '</tbody></table></div></section>';

        return {
            titulo: 'Insumos', contenido,
            montar: function () {
                F.escuchar('#form-filtro-insumos', 'submit', (ev, form) => {
                    const fd = new FormData(form);
                    F.ir('/inventario/insumos' + F.qs({
                        q: fd.get('q'), categoria: fd.get('categoria'), alerta: fd.get('alerta')
                    }));
                });
                F.escuchar('#form-insumo', 'submit', async (ev, form) => {
                    const fd = new FormData(form);
                    const costoTexto = String(fd.get('costoUnitario') || '').trim();
                    const costo = Number(costoTexto.replace(',', '.'));
                    if (!costoTexto || !Number.isFinite(costo) || costo < 0) {
                        throw new Error('El costo unitario debe ser un número mayor o igual a cero.');
                    }
                    const minimoTexto = String(fd.get('stockMinimo') || '').trim();
                    const stockMinimo = minimoTexto === '' ? null : Number(minimoTexto);
                    if (stockMinimo !== null && (!Number.isInteger(stockMinimo) || stockMinimo < 0)) {
                        throw new Error('El stock mínimo debe ser un número entero mayor o igual a cero.');
                    }
                    const payload = {
                        idInsumo: fd.get('idInsumo') ? Number(fd.get('idInsumo')) : null,
                        nombre: String(fd.get('nombre') || '').trim(),
                        categoria: String(fd.get('categoria') || '').trim(),
                        unidad: String(fd.get('unidad') || '').trim(),
                        costoUnitario: costo,
                        stockMinimo: stockMinimo,
                        activo: form.querySelector('input[name="activo"]').checked
                    };
                    await F.ejecutar(() => F.api('/api/inventario/insumos', 'POST', payload),
                        payload.idInsumo ? 'Insumo actualizado correctamente.' : 'Insumo creado correctamente.',
                        '/inventario/insumos');
                });
                F.escuchar('.js-eliminar-insumo', 'submit', async (ev, form) => {
                    if (!window.confirm('¿Eliminar el insumo "' + form.dataset.nombre + '"?')) return;
                    await F.ejecutar(() => F.api('/api/inventario/insumos/' + form.dataset.id, 'DELETE'),
                        'Insumo eliminado correctamente.');
                });
            }
        };
    }

    /* ------------------------------ movimientos ----------------------------- */

    async function vistaMovimientos(ctx) {
        const q = ctx.query.q || '';
        const tipo = ctx.query.tipo || '';
        const [movimientos, productos, insumos] = await Promise.all([
            F.api('/api/inventario/movimientos' + F.qs({ q, tipo })),
            F.api('/api/inventario/productos?activos=1'),
            F.api('/api/inventario/insumos?activos=1')
        ]);

        const opcionesItems = '<option value="">Selecciona un producto o insumo</option>'
            + '<optgroup label="Productos">' + productos.map(p =>
                '<option value="P:' + p.idProducto + '">' + F.esc(p.nombre) + ' · stock ' + p.stockActual + '</option>').join('') + '</optgroup>'
            + '<optgroup label="Insumos">' + insumos.map(i =>
                '<option value="I:' + i.idInsumo + '">' + F.esc(i.nombre) + ' · stock ' + i.stockActual + ' ' + F.esc(i.unidad) + '</option>').join('') + '</optgroup>';

        const tipos = ['ENTRADA', 'SALIDA', 'DEVOLUCION'];
        const etiquetasTipos = { '': 'Todos los tipos', ENTRADA: 'Entrada', SALIDA: 'Salida', DEVOLUCION: 'Devolución' };

        const filas = movimientos.length ? movimientos.map(m => '<tr>'
            + '<td class="ew-texto-nowrap">' + F.esc(m.fechaTexto) + '</td>'
            + '<td><strong>' + F.esc(m.descripcionItem) + '</strong></td>'
            + '<td>' + F.badge(m.tipoMovimiento, m.tipoMovimiento) + '</td>'
            + '<td class="ew-numero">' + F.esc(m.cantidad) + '</td>'
            + '<td>' + F.esc(m.nombreUsuario) + '</td>'
            + '<td>' + F.esc(m.nota || '—') + '</td></tr>').join('')
            : '<tr><td colspan="6"><div class="ew-vacio"><p>No hay movimientos registrados con estos filtros.</p></div></td></tr>';

        const contenido = subnav('/inventario/movimientos')
            + cabecera('Movimientos de inventario', 'Registra entradas, salidas y devoluciones. Cada movimiento actualiza el stock en una transacción.')
            + '<div class="ew-dos-columnas">'
            + '<section class="ew-card">'
            + '<form id="form-filtro-movimientos" class="ew-filtros-inline">'
            + '<div class="ew-field-inline"><label for="fm-q">Buscar</label>'
            + '<input id="fm-q" name="q" type="search" maxlength="80" placeholder="Ítem, nota o usuario" value="' + F.attr(q) + '"></div>'
            + '<div class="ew-field-inline"><label for="fm-tipo">Tipo</label>'
            + '<select id="fm-tipo" name="tipo">' + F.opciones([''].concat(tipos), tipo, etiquetasTipos) + '</select></div>'
            + '<button class="ew-btn ew-btn-primary" type="submit">Filtrar</button>'
            + '<a class="ew-btn ew-btn-outline" href="#/inventario/movimientos">Limpiar</a></form>'
            + '<div class="ew-table-wrap"><table class="ew-table"><thead><tr>'
            + '<th>Fecha</th><th>Ítem</th><th>Tipo</th><th class="ew-numero">Cantidad</th><th>Usuario</th><th>Nota</th>'
            + '</tr></thead><tbody>' + filas + '</tbody></table></div></section>'
            + '<aside class="ew-card"><h2>Registrar movimiento</h2>'
            + '<form id="form-movimiento" class="ew-form" novalidate>'
            + '<div class="ew-field"><label for="mov-item">Producto o insumo *</label>'
            + '<select id="mov-item" name="item" required>' + opcionesItems + '</select></div>'
            + '<div class="ew-grid-2">'
            + '<div class="ew-field"><label for="mov-tipo">Tipo *</label>'
            + '<select id="mov-tipo" name="tipoMovimiento" required>'
            + F.opciones(tipos, 'ENTRADA', { ENTRADA: 'Entrada', SALIDA: 'Salida', DEVOLUCION: 'Devolución' }) + '</select></div>'
            + '<div class="ew-field"><label for="mov-cantidad">Cantidad *</label>'
            + '<input id="mov-cantidad" name="cantidad" type="number" min="1" step="1" value="1" required></div></div>'
            + '<div class="ew-field"><label for="mov-nota">Nota (opcional)</label>'
            + '<input id="mov-nota" name="nota" type="text" maxlength="255" placeholder="Motivo o referencia"></div>'
            + '<button class="ew-btn ew-btn-primary ew-btn-bloque" type="submit">Registrar movimiento</button>'
            + '<p class="ew-ayuda">La salida se rechaza si no hay stock suficiente. Las cantidades deben ser enteras.</p>'
            + '</form></aside></div>';

        return {
            titulo: 'Movimientos', contenido,
            montar: function () {
                F.escuchar('#form-filtro-movimientos', 'submit', (ev, form) => {
                    const fd = new FormData(form);
                    F.ir('/inventario/movimientos' + F.qs({ q: fd.get('q'), tipo: fd.get('tipo') }));
                });
                F.escuchar('#form-movimiento', 'submit', async (ev, form) => {
                    const fd = new FormData(form);
                    const item = String(fd.get('item') || '');
                    if (!item) throw new Error('Selecciona un producto o un insumo.');
                    const partes = item.split(':');
                    const cantidad = Number(fd.get('cantidad'));
                    if (!Number.isInteger(cantidad) || cantidad < 1) {
                        throw new Error('La cantidad debe ser un número entero mayor o igual a 1.');
                    }
                    const payload = {
                        idProducto: partes[0] === 'P' ? Number(partes[1]) : null,
                        idInsumo: partes[0] === 'I' ? Number(partes[1]) : null,
                        tipoMovimiento: String(fd.get('tipoMovimiento') || ''),
                        cantidad: cantidad,
                        nota: String(fd.get('nota') || '').trim() || null
                    };
                    await F.ejecutar(() => F.api('/api/inventario/movimientos', 'POST', payload),
                        'Movimiento registrado y stock actualizado.');
                });
            }
        };
    }

    /* -------------------------------- reporte ------------------------------- */

    async function vistaReporte(ctx) {
        const categoria = ctx.query.categoria || '';
        const desde = ctx.query.desde || '';
        const hasta = ctx.query.hasta || '';
        const parametros = F.qs({ categoria, desde, hasta });
        const [reporte, productos, insumos] = await Promise.all([
            F.api('/api/inventario/reporte' + parametros),
            F.api('/api/inventario/productos'),
            F.api('/api/inventario/insumos')
        ]);
        const categorias = Array.from(new Set(
            categoriasDe(productos).concat(categoriasDe(insumos))
        )).sort();

        const filas = (reporte.filas || []).length ? reporte.filas.map(f => '<tr>'
            + '<td>' + F.esc(f.tipo) + '</td>'
            + '<td><strong>' + F.esc(f.nombre) + '</strong></td>'
            + '<td>' + F.esc(f.categoria) + '</td>'
            + '<td>' + F.esc(f.unidad) + '</td>'
            + '<td class="ew-numero">' + F.esc(f.stockActual) + '</td>'
            + '<td class="ew-numero">' + F.esc(f.stockMinimo) + '</td>'
            + '<td class="ew-numero">' + F.esc(f.valorUnitarioTexto) + '</td>'
            + '<td class="ew-numero"><strong>' + F.esc(f.valorTotalTexto) + '</strong></td>'
            + '<td>' + (f.alerta
                ? '<span class="ew-badge ew-badge-peligro">Stock bajo</span>'
                : '<span class="ew-badge ew-badge-ok">Normal</span>') + '</td></tr>').join('')
            : '<tr><td colspan="9"><div class="ew-vacio"><p>No hay datos para los filtros del reporte.</p></div></td></tr>';

        const contenido = subnav('/inventario/reporte')
            + cabecera('Reporte consolidado de inventario', 'Consulta la valorización de productos e insumos por categoría y rango de fechas, con exportación a PDF y XLSX.',
                '<a class="ew-btn ew-btn-primary" href="/api/inventario/reporte/pdf' + F.attr(parametros) + '">Exportar PDF</a>'
                + '<a class="ew-btn ew-btn-outline" href="/api/inventario/reporte/xlsx' + F.attr(parametros) + '">Exportar XLSX</a>')
            + '<section class="ew-card">'
            + '<form id="form-filtro-reporte" class="ew-filtros-inline">'
            + '<div class="ew-field-inline"><label for="rep-categoria">Categoría</label>'
            + '<select id="rep-categoria" name="categoria">'
            + F.opciones([''].concat(categorias), categoria, { '': 'Todas las categorías' }) + '</select></div>'
            + '<div class="ew-field-inline"><label for="rep-desde">Desde</label>'
            + '<input id="rep-desde" name="desde" type="date" value="' + F.attr(desde) + '"></div>'
            + '<div class="ew-field-inline"><label for="rep-hasta">Hasta</label>'
            + '<input id="rep-hasta" name="hasta" type="date" value="' + F.attr(hasta) + '"></div>'
            + '<button class="ew-btn ew-btn-primary" type="submit">Generar reporte</button>'
            + '<a class="ew-btn ew-btn-outline" href="#/inventario/reporte">Limpiar</a></form>'
            + '<p class="ew-ayuda">Generado el ' + F.esc(reporte.fechaGeneracionTexto) + '. Rango: '
            + F.esc(reporte.desdeTexto || 'sin límite inicial') + ' a ' + F.esc(reporte.hastaTexto || 'sin límite final') + '.</p>'
            + '</section>'
            + '<div class="ew-kpi-grid">'
            + '<div class="ew-kpi-card"><span class="ew-kpi-etiqueta">Referencias incluidas</span>'
            + '<span class="ew-kpi-valor">' + F.esc((reporte.filas || []).length) + '</span><small>Productos e insumos activos</small></div>'
            + '<div class="ew-kpi-card"><span class="ew-kpi-etiqueta">Valor total del inventario</span>'
            + '<span class="ew-kpi-valor ew-kpi-texto">' + F.esc(reporte.valorTotalTexto) + '</span><small>Stock actual valorizado</small></div>'
            + '<div class="ew-kpi-card' + (reporte.totalAlertas > 0 ? ' ew-kpi-alerta' : '') + '">'
            + '<span class="ew-kpi-etiqueta">Alertas de stock</span>'
            + '<span class="ew-kpi-valor">' + F.esc(reporte.totalAlertas) + '</span><small>Ítems en o bajo el mínimo</small></div></div>'
            + '<section class="ew-card ew-card-tabla"><div class="ew-table-wrap"><table class="ew-table"><thead><tr>'
            + '<th>Tipo</th><th>Nombre</th><th>Categoría</th><th>Unidad</th><th class="ew-numero">Stock actual</th>'
            + '<th class="ew-numero">Stock mínimo</th><th class="ew-numero">Valor unitario</th><th class="ew-numero">Valor total</th><th>Alerta</th>'
            + '</tr></thead><tbody>' + filas + '</tbody>'
            + '<tfoot><tr><th colspan="7">Valor total consolidado</th><th class="ew-numero">'
            + F.esc(reporte.valorTotalTexto) + '</th><th></th></tr></tfoot></table></div></section>';

        return {
            titulo: 'Reporte de inventario', contenido,
            montar: function () {
                F.escuchar('#form-filtro-reporte', 'submit', (ev, form) => {
                    const fd = new FormData(form);
                    F.ir('/inventario/reporte' + F.qs({
                        categoria: fd.get('categoria'), desde: fd.get('desde'), hasta: fd.get('hasta')
                    }));
                });
            }
        };
    }

    F.registrarPrivada('/inventario/productos', [1, 2], 'inventario', vistaProductos);
    F.registrarPrivada('/inventario/insumos', [1, 2], 'inventario', vistaInsumos);
    F.registrarPrivada('/inventario/movimientos', [1, 2], 'inventario', vistaMovimientos);
    F.registrarPrivada('/inventario/reporte', [1, 2], 'inventario', vistaReporte);
})();
