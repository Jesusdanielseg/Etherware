/* Fresitas · vistas administrativas: dashboard, CRM de leads y usuarios */
(function () {
    'use strict';
    const F = window.F;

    function cabecera(titulo, descripcion, acciones) {
        return '<div class="ew-page-cabecera"><div><h1>' + F.esc(titulo) + '</h1>'
            + '<p class="ew-texto-suave">' + F.esc(descripcion) + '</p></div>'
            + (acciones ? '<div class="ew-acciones">' + acciones + '</div>' : '') + '</div>';
    }

    function barras(mapa) {
        const entradas = Object.entries(mapa || {});
        if (!entradas.length) return '<p class="ew-ayuda">Sin datos disponibles.</p>';
        return '<ul class="ew-barras">' + entradas.map(([clave, valor]) =>
            '<li><span>' + F.esc(String(clave).replace(/_/g, ' ')) + '</span><strong>' + F.esc(valor) + '</strong></li>').join('') + '</ul>';
    }

    /* ------------------------------- dashboard ------------------------------ */

    async function vistaDashboard(ctx) {
        const desde = ctx.query.desde || '';
        const hasta = ctx.query.hasta || '';
        const data = await F.api('/api/dashboard' + F.qs({ desde, hasta }));

        const topProductos = (data.topProductos || []).length
            ? '<div class="ew-table-wrap"><table class="ew-table"><thead><tr>'
                + '<th>Producto</th><th class="ew-numero">Unidades</th><th class="ew-numero">Ventas</th>'
                + '</tr></thead><tbody>'
                + data.topProductos.map(p => '<tr><td><strong>' + F.esc(p.nombre) + '</strong></td>'
                    + '<td class="ew-numero">' + F.esc(p.cantidad) + '</td>'
                    + '<td class="ew-numero">' + F.esc(p.valorTexto) + '</td></tr>').join('')
                + '</tbody></table></div>'
            : '<p class="ew-ayuda">No hay ventas validadas en el rango seleccionado.</p>';

        const alertas = (data.alertasInventario || []).length
            ? '<ul class="ew-barras">' + data.alertasInventario.map(a =>
                '<li><span><strong>' + F.esc(a.nombre) + '</strong> <small>(' + F.esc(a.tipo) + ')</small></span>'
                + '<span class="ew-badge ew-badge-peligro">' + F.esc(a.stockActual) + ' / mín. ' + F.esc(a.stockMinimo) + '</span></li>').join('') + '</ul>'
            : '<p class="ew-ayuda">No hay productos ni insumos en nivel de alerta.</p>';

        const contenido = cabecera('Dashboard', 'Indicadores consolidados de ventas, pedidos, entregas, leads y alertas de inventario.',
            '<a class="ew-btn ew-btn-outline" href="#/pedidos">Ver pedidos</a>'
            + '<a class="ew-btn ew-btn-primary" href="#/inventario/reporte">Reporte de inventario</a>')
            + '<section class="ew-card"><form id="form-filtro-dashboard" class="ew-filtros-inline">'
            + '<div class="ew-field-inline"><label for="dash-desde">Desde</label>'
            + '<input id="dash-desde" name="desde" type="date" value="' + F.attr(desde) + '"></div>'
            + '<div class="ew-field-inline"><label for="dash-hasta">Hasta</label>'
            + '<input id="dash-hasta" name="hasta" type="date" value="' + F.attr(hasta) + '"></div>'
            + '<button class="ew-btn ew-btn-primary" type="submit">Aplicar rango</button>'
            + '<a class="ew-btn ew-btn-outline" href="#/dashboard">Limpiar</a>'
            + '<p class="ew-ayuda ew-mb-0">Periodo: ' + F.esc(data.desdeTexto) + ' a ' + F.esc(data.hastaTexto) + '.</p>'
            + '</form></section>'
            + '<div class="ew-kpi-grid">'
            + '<div class="ew-kpi-card"><span class="ew-kpi-etiqueta">Ventas validadas</span>'
            + '<span class="ew-kpi-valor ew-kpi-texto">' + F.esc(data.totalVentasTexto) + '</span><small>Pagos aprobados en el periodo</small></div>'
            + '<div class="ew-kpi-card"><span class="ew-kpi-etiqueta">Pedidos registrados</span>'
            + '<span class="ew-kpi-valor">' + F.esc(data.totalPedidos) + '</span><small>' + F.esc(data.desdeTexto) + ' – ' + F.esc(data.hastaTexto) + '</small></div>'
            + '<div class="ew-kpi-card' + (data.pedidosPendientesPago > 0 ? ' ew-kpi-alerta' : '') + '">'
            + '<span class="ew-kpi-etiqueta">Pendientes de pago</span>'
            + '<span class="ew-kpi-valor">' + F.esc(data.pedidosPendientesPago) + '</span><small>Requieren validación manual</small></div>'
            + '<div class="ew-kpi-card"><span class="ew-kpi-etiqueta">Pedidos entregados</span>'
            + '<span class="ew-kpi-valor">' + F.esc(data.pedidosEntregados) + '</span><small>Con entrega confirmada</small></div>'
            + '<div class="ew-kpi-card"><span class="ew-kpi-etiqueta">Leads en CRM</span>'
            + '<span class="ew-kpi-valor">' + F.esc(data.totalLeads) + '</span><small>Contactos comerciales registrados</small></div>'
            + '<div class="ew-kpi-card' + (data.totalAlertasInventario > 0 ? ' ew-kpi-alerta' : '') + '">'
            + '<span class="ew-kpi-etiqueta">Alertas de inventario</span>'
            + '<span class="ew-kpi-valor">' + F.esc(data.totalAlertasInventario) + '</span><small>Productos e insumos bajo mínimo</small></div>'
            + '</div>'
            + '<div class="ew-dos-columnas">'
            + '<div>'
            + '<section class="ew-card"><h2>Productos más vendidos</h2>' + topProductos + '</section>'
            + '<section class="ew-card"><h2>Alertas de inventario</h2>' + alertas
            + '<div class="ew-acciones"><a class="ew-btn ew-btn-outline ew-btn-sm" href="#/inventario/productos?alerta=1">Ver productos en alerta</a>'
            + '<a class="ew-btn ew-btn-outline ew-btn-sm" href="#/inventario/movimientos">Registrar movimiento</a></div></section>'
            + '</div>'
            + '<div>'
            + '<section class="ew-card"><h2>Leads por estado</h2>' + barras(data.leadsPorEstado)
            + '<a class="ew-btn ew-btn-outline ew-btn-sm" href="#/crm">Abrir CRM</a></section>'
            + '<section class="ew-card"><h2>Entregas por estado</h2>' + barras(data.entregasPorEstado)
            + '<a class="ew-btn ew-btn-outline ew-btn-sm" href="#/rutas">Ver rutas</a></section>'
            + '</div></div>';

        return {
            titulo: 'Dashboard', contenido,
            montar: function () {
                F.escuchar('#form-filtro-dashboard', 'submit', (ev, form) => {
                    const fd = new FormData(form);
                    F.ir('/dashboard' + F.qs({ desde: fd.get('desde'), hasta: fd.get('hasta') }));
                });
            }
        };
    }

    /* ---------------------------------- CRM --------------------------------- */

    async function vistaCrm(ctx) {
        const q = ctx.query.q || '';
        const zona = ctx.query.zona || '';
        const temperatura = ctx.query.temperatura || '';
        const estado = ctx.query.estado || '';
        const editarId = ctx.query.editar ? Number(ctx.query.editar) : null;

        const [leads, todos] = await Promise.all([
            F.api('/api/crm/leads' + F.qs({ q, zona, temperatura, estado })),
            F.api('/api/crm/leads')
        ]);
        const editando = editarId ? todos.find(l => Number(l.idLead) === editarId) : null;
        const mostrarFormulario = ctx.query.nuevo === '1' || !!editando;

        const zonas = { '': 'Sin zona', NORTE: 'Norte', CENTRO: 'Centro', SUR: 'Sur' };
        const temperaturas = { '': 'Sin temperatura', FRIO: 'Frío', TIBIO: 'Tibio', CALIENTE: 'Caliente' };
        const estados = { NUEVO: 'Nuevo', CONTACTADO: 'Contactado', CONVERTIDO: 'Convertido', DESCARTADO: 'Descartado' };
        const filtrosZona = Object.assign({ '': 'Todas las zonas' }, zonas);
        const filtrosTemperatura = Object.assign({ '': 'Todas las temperaturas' }, temperaturas);
        const filtrosEstado = Object.assign({ '': 'Todos los estados' }, estados);

        const formulario = mostrarFormulario
            ? '<section class="ew-card" id="panel-lead">'
                + '<div class="ew-card-head"><div><span class="ew-eyebrow">CRM</span>'
                + '<h2>' + (editando ? 'Editar lead' : 'Nuevo lead') + '</h2></div>'
                + '<a class="ew-btn ew-btn-outline ew-btn-sm" href="#/crm">Cerrar</a></div>'
                + '<form id="form-lead" class="ew-form" novalidate>'
                + '<input type="hidden" name="idLead" value="' + (editando ? editando.idLead : '') + '">'
                + '<div class="ew-grid-2">'
                + '<div class="ew-field"><label for="lead-nombre">Nombre completo *</label>'
                + '<input id="lead-nombre" name="nombre" type="text" maxlength="100" required value="'
                + F.attr(editando ? editando.nombre : '') + '"></div>'
                + '<div class="ew-field"><label for="lead-telefono">Teléfono / WhatsApp *</label>'
                + '<input id="lead-telefono" name="telefono" type="tel" maxlength="20" required placeholder="300 123 4567" value="'
                + F.attr(editando ? editando.telefono : '') + '"></div>'
                + '<div class="ew-field"><label for="lead-origen">Origen *</label>'
                + '<input id="lead-origen" name="origen" type="text" maxlength="30" required placeholder="Instagram, referido, feria" value="'
                + F.attr(editando ? editando.origen : '') + '"></div>'
                + '<div class="ew-field"><label for="lead-zona">Zona</label>'
                + '<select id="lead-zona" name="zona">' + F.opciones(['', 'NORTE', 'CENTRO', 'SUR'], editando ? editando.zona : '', zonas) + '</select></div>'
                + '<div class="ew-field"><label for="lead-temperatura">Temperatura</label>'
                + '<select id="lead-temperatura" name="temperatura">' + F.opciones(['', 'FRIO', 'TIBIO', 'CALIENTE'], editando ? editando.temperatura : '', temperaturas) + '</select></div>'
                + '<div class="ew-field"><label for="lead-estado">Estado *</label>'
                + '<select id="lead-estado" name="estado" required>'
                + F.opciones(['NUEVO', 'CONTACTADO', 'CONVERTIDO', 'DESCARTADO'], editando ? editando.estado : 'NUEVO', estados) + '</select></div></div>'
                + '<div class="ew-acciones"><button class="ew-btn ew-btn-primary" type="submit">'
                + (editando ? 'Guardar cambios' : 'Registrar lead') + '</button>'
                + '<a class="ew-btn ew-btn-outline" href="#/crm">Cancelar</a></div></form></section>'
            : '';

        const tarjetas = leads.length ? leads.map(l => {
            const mensaje = 'Hola ' + (l.nombre || '') + ', te escribimos de Fresitas. '
                + 'Queremos compartirte nuestras novedades y ayudarte con tu pedido.';
            return '<article class="ew-card ew-lead-card">'
                + '<div class="ew-lead-cabecera"><div><h2>' + F.esc(l.nombre) + '</h2>'
                + '<p class="ew-texto-suave">' + F.esc(l.telefono) + ' · ' + F.esc(l.origen) + '</p></div>'
                + '<span class="ew-badge ew-badge-' + F.attr(l.estado) + '">' + F.esc(estados[l.estado] || l.estado) + '</span></div>'
                + '<dl class="ew-datos ew-datos-compactos">'
                + '<div><dt>Zona</dt><dd>' + F.esc(zonas[l.zona] || 'Sin zona') + '</dd></div>'
                + '<div><dt>Temperatura</dt><dd>' + F.esc(temperaturas[l.temperatura] || 'Sin definir') + '</dd></div>'
                + '<div><dt>Registrado por</dt><dd>' + F.esc(l.nombreUsuario || '—') + '</dd></div>'
                + '<div><dt>Último contacto</dt><dd>' + F.esc(l.ultimoContactoTexto) + '</dd></div>'
                + '<div><dt>Creado</dt><dd>' + F.esc(l.fechaCreacionTexto) + '</dd></div>'
                + '</dl>'
                + '<div class="ew-acciones">'
                + '<a class="ew-btn ew-btn-outline ew-btn-sm" href="#/crm?editar=' + l.idLead + '">Editar</a>'
                + '<form class="js-eliminar-lead" data-id="' + l.idLead + '" data-nombre="' + F.attr(l.nombre) + '">'
                + '<button class="ew-btn ew-btn-peligro ew-btn-sm" type="submit">Eliminar</button></form></div>'
                + '<details class="ew-whatsapp-panel"><summary>Contactar por WhatsApp</summary>'
                + '<form class="ew-form js-contactar-lead" data-id="' + l.idLead + '">'
                + '<div class="ew-field"><label for="msj-' + l.idLead + '">Mensaje *</label>'
                + '<textarea id="msj-' + l.idLead + '" name="mensaje" maxlength="1000" required>'
                + F.esc(mensaje) + '</textarea></div>'
                + '<button class="ew-btn ew-btn-primary ew-btn-sm" type="submit">Generar enlace y abrir WhatsApp</button>'
                + '</form></details></article>';
        }).join('')
            : '<div class="ew-vacio"><p>No hay leads que coincidan con los filtros.</p>'
                + '<a class="ew-btn ew-btn-primary" href="#/crm?nuevo=1">Registrar primer lead</a></div>';

        const contenido = cabecera('CRM / Leads', 'Gestiona contactos comerciales, segmentación por zona, temperatura y estado, y contacto directo por WhatsApp.',
            '<a class="ew-btn ew-btn-primary" href="#/crm?nuevo=1">Nuevo lead</a>')
            + formulario
            + '<section class="ew-card"><form id="form-filtro-leads" class="ew-filtros-inline">'
            + '<div class="ew-field-inline"><label for="fl-q">Buscar</label>'
            + '<input id="fl-q" name="q" type="search" maxlength="80" placeholder="Nombre, teléfono u origen" value="' + F.attr(q) + '"></div>'
            + '<div class="ew-field-inline"><label for="fl-zona">Zona</label>'
            + '<select id="fl-zona" name="zona">' + F.opciones(['', 'NORTE', 'CENTRO', 'SUR'], zona, filtrosZona) + '</select></div>'
            + '<div class="ew-field-inline"><label for="fl-temperatura">Temperatura</label>'
            + '<select id="fl-temperatura" name="temperatura">' + F.opciones(['', 'FRIO', 'TIBIO', 'CALIENTE'], temperatura, filtrosTemperatura) + '</select></div>'
            + '<div class="ew-field-inline"><label for="fl-estado">Estado</label>'
            + '<select id="fl-estado" name="estado">' + F.opciones(['', 'NUEVO', 'CONTACTADO', 'CONVERTIDO', 'DESCARTADO'], estado, filtrosEstado) + '</select></div>'
            + '<button class="ew-btn ew-btn-primary" type="submit">Filtrar</button>'
            + '<a class="ew-btn ew-btn-outline" href="#/crm">Limpiar</a></form></section>'
            + '<div class="ew-lead-grid">' + tarjetas + '</div>';

        return {
            titulo: 'CRM / Leads', contenido,
            montar: function () {
                F.escuchar('#form-filtro-leads', 'submit', (ev, form) => {
                    const fd = new FormData(form);
                    F.ir('/crm' + F.qs({
                        q: fd.get('q'), zona: fd.get('zona'),
                        temperatura: fd.get('temperatura'), estado: fd.get('estado')
                    }));
                });
                F.escuchar('#form-lead', 'submit', async (ev, form) => {
                    const fd = new FormData(form);
                    const payload = {
                        idLead: fd.get('idLead') ? Number(fd.get('idLead')) : null,
                        nombre: String(fd.get('nombre') || '').trim(),
                        telefono: String(fd.get('telefono') || '').trim(),
                        origen: String(fd.get('origen') || '').trim(),
                        zona: String(fd.get('zona') || '') || null,
                        temperatura: String(fd.get('temperatura') || '') || null,
                        estado: String(fd.get('estado') || '')
                    };
                    await F.ejecutar(() => F.api('/api/crm/leads', 'POST', payload),
                        payload.idLead ? 'Lead actualizado correctamente.' : 'Lead registrado correctamente.', '/crm');
                });
                F.escuchar('.js-eliminar-lead', 'submit', async (ev, form) => {
                    if (!window.confirm('¿Eliminar el lead "' + form.dataset.nombre + '"?')) return;
                    await F.ejecutar(async () => {
                        const res = await F.api('/api/crm/leads/' + form.dataset.id, 'DELETE');
                        F.flashOk(res.mensaje || 'Lead eliminado correctamente.');
                    });
                });
                F.escuchar('.js-contactar-lead', 'submit', async (ev, form) => {
                    const fd = new FormData(form);
                    const mensaje = String(fd.get('mensaje') || '').trim();
                    if (!mensaje) throw new Error('Escribe el mensaje que deseas enviar por WhatsApp.');
                    const ventana = window.open('', '_blank');
                    try {
                        const res = await F.api('/api/crm/leads/contactar', 'POST', {
                            idLead: Number(form.dataset.id), mensaje: mensaje
                        });
                        if (!res || !res.url) throw new Error('No fue posible generar el enlace de WhatsApp.');
                        if (ventana) {
                            ventana.opener = null;
                            ventana.location.href = res.url;
                        } else {
                            window.location.href = res.url;
                            return;
                        }
                        F.flashOk('Contacto registrado. Se abrió WhatsApp en una nueva pestaña.');
                        await F.render();
                    } catch (error) {
                        if (ventana) ventana.close();
                        throw error;
                    }
                });
            }
        };
    }

    /* ------------------------------- usuarios ------------------------------- */

    async function vistaUsuarios(ctx) {
        const editarId = ctx.query.editar ? Number(ctx.query.editar) : null;
        const [usuarios, roles] = await Promise.all([
            F.api('/api/usuarios'),
            F.api('/api/usuarios/roles')
        ]);
        const editando = editarId ? usuarios.find(u => Number(u.idUsuario) === editarId) : null;
        const mostrarFormulario = ctx.query.nuevo === '1' || !!editando;
        const opcionesRol = roles.map(r => '<option value="' + r.idRol + '"'
            + (editando && Number(editando.idRol) === Number(r.idRol) ? ' selected' : '') + '>'
            + F.esc(r.nombre) + '</option>').join('');

        const formulario = mostrarFormulario
            ? '<section class="ew-card" id="panel-usuario">'
                + '<div class="ew-card-head"><div><span class="ew-eyebrow">Administración</span>'
                + '<h2>' + (editando ? 'Editar usuario' : 'Nuevo usuario') + '</h2></div>'
                + '<a class="ew-btn ew-btn-outline ew-btn-sm" href="#/usuarios">Cerrar</a></div>'
                + '<form id="form-usuario" class="ew-form" novalidate>'
                + '<input type="hidden" name="idUsuario" value="' + (editando ? editando.idUsuario : '') + '">'
                + '<div class="ew-grid-2">'
                + '<div class="ew-field"><label for="usr-nombre">Nombre completo *</label>'
                + '<input id="usr-nombre" name="nombre" type="text" maxlength="100" required value="'
                + F.attr(editando ? editando.nombre : '') + '"></div>'
                + '<div class="ew-field"><label for="usr-email">Correo electrónico *</label>'
                + '<input id="usr-email" name="email" type="email" maxlength="120" required value="'
                + F.attr(editando ? editando.email : '') + '"></div>'
                + '<div class="ew-field"><label for="usr-rol">Rol *</label>'
                + '<select id="usr-rol" name="idRol" required>' + opcionesRol + '</select></div>'
                + '<div class="ew-field"><label for="usr-password">Contraseña '
                + (editando ? '(dejar vacío para conservar)' : '*') + '</label>'
                + '<input id="usr-password" name="password" type="password" minlength="8" maxlength="72" autocomplete="new-password"'
                + (editando ? '' : ' required') + ' placeholder="Mínimo 8 caracteres, letras y números"></div></div>'
                + '<div class="ew-field ew-field-check"><label for="usr-activo">'
                + '<input id="usr-activo" name="activo" type="checkbox"' + (!editando || editando.activo ? ' checked' : '') + '> Usuario activo</label></div>'
                + '<div class="ew-acciones"><button class="ew-btn ew-btn-primary" type="submit">'
                + (editando ? 'Guardar cambios' : 'Crear usuario') + '</button>'
                + '<a class="ew-btn ew-btn-outline" href="#/usuarios">Cancelar</a></div>'
                + '<p class="ew-ayuda">La contraseña se almacena con PBKDF2-HMAC-SHA256. Debe permanecer al menos un Administrador General activo.</p>'
                + '</form></section>'
            : '';

        const filas = usuarios.map(u => '<tr>'
            + '<td><strong>' + F.esc(u.nombre) + '</strong></td>'
            + '<td>' + F.esc(u.email) + '</td>'
            + '<td>' + F.esc(u.nombreRol) + '</td>'
            + '<td>' + (u.activo ? F.badge('VALIDADO', 'Activo') : F.badge('CANCELADO', 'Inactivo')) + '</td>'
            + '<td><div class="ew-acciones-tabla">'
            + '<a class="ew-btn ew-btn-outline ew-btn-sm" href="#/usuarios?editar=' + u.idUsuario + '">Editar</a>'
            + '<form class="js-estado-usuario" data-id="' + u.idUsuario + '" data-activo="' + (u.activo ? 'true' : 'false') + '">'
            + '<button class="ew-btn ew-btn-sm ' + (u.activo ? 'ew-btn-peligro' : 'ew-btn-outline') + '" type="submit">'
            + (u.activo ? 'Desactivar' : 'Activar') + '</button></form>'
            + '</div></td></tr>').join('');

        const contenido = cabecera('Usuarios y roles', 'Administra las cuentas internas y el control de acceso por rol del sistema.',
            '<a class="ew-btn ew-btn-primary" href="#/usuarios?nuevo=1">Nuevo usuario</a>')
            + formulario
            + '<section class="ew-card">'
            + '<div class="ew-table-wrap"><table class="ew-table"><thead><tr>'
            + '<th>Nombre</th><th>Correo</th><th>Rol</th><th>Estado</th><th>Acciones</th>'
            + '</tr></thead><tbody>' + filas + '</tbody></table></div></section>';

        return {
            titulo: 'Usuarios', contenido,
            montar: function () {
                F.escuchar('#form-usuario', 'submit', async (ev, form) => {
                    const fd = new FormData(form);
                    const password = String(fd.get('password') || '');
                    const idUsuario = fd.get('idUsuario') ? Number(fd.get('idUsuario')) : null;
                    if (!idUsuario && !password) {
                        throw new Error('La contraseña es obligatoria para un usuario nuevo.');
                    }
                    const idRol = Number(fd.get('idRol'));
                    if (!idRol) throw new Error('Selecciona un rol.');
                    const payload = {
                        idRol: idRol,
                        nombre: String(fd.get('nombre') || '').trim(),
                        email: String(fd.get('email') || '').trim(),
                        password: password || null,
                        activo: form.querySelector('input[name="activo"]').checked
                    };
                    await F.ejecutar(
                        () => F.api(idUsuario ? '/api/usuarios/' + idUsuario : '/api/usuarios',
                            idUsuario ? 'PUT' : 'POST', payload),
                        idUsuario ? 'Usuario actualizado correctamente.' : 'Usuario creado correctamente.',
                        '/usuarios');
                });
                F.escuchar('.js-estado-usuario', 'submit', async (ev, form) => {
                    const activoActual = form.dataset.activo === 'true';
                    const nuevoEstado = !activoActual;
                    await F.ejecutar(async () => {
                        await F.api('/api/usuarios/' + form.dataset.id + '/estado', 'POST', { activo: nuevoEstado });
                        F.flashOk(nuevoEstado ? 'Usuario activado correctamente.' : 'Usuario desactivado correctamente.');
                    });
                });
            }
        };
    }

    F.registrarPrivada('/dashboard', [1], 'dashboard', vistaDashboard);
    F.registrarPrivada('/crm', [1, 4], 'crm', vistaCrm);
    F.registrarPrivada('/usuarios', [1], 'usuarios', vistaUsuarios);
})();
