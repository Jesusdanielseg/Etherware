/* Fresitas · núcleo de la aplicación de una sola página (API REST Spring Boot) */
(function () {
    'use strict';

    const app = document.getElementById('app');
    const CLAVE_CARRITO = 'fresitas_aa3_carrito';
    const rutas = [];
    let tokenRender = 0;

    const state = {
        usuario: null,
        rutaInicio: '/catalogo',
        flash: null,
        loginError: null,
        carrito: leerCarrito()
    };

    /* ----------------------------- utilidades ----------------------------- */

    function esc(valor) {
        return String(valor == null ? '' : valor)
            .replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;').replace(/'/g, '&#39;');
    }

    function attr(valor) {
        return esc(valor == null ? '' : valor);
    }

    function moneda(valor) {
        const numero = Number(valor || 0);
        return '$ ' + numero.toLocaleString('es-CO', { maximumFractionDigits: 2 });
    }

    function qs(objeto) {
        const parametros = new URLSearchParams();
        Object.entries(objeto || {}).forEach(([clave, valor]) => {
            if (valor !== null && valor !== undefined && String(valor).trim() !== '') {
                parametros.set(clave, valor);
            }
        });
        const cadena = parametros.toString();
        return cadena ? '?' + cadena : '';
    }

    function leerCarrito() {
        try {
            const crudo = JSON.parse(localStorage.getItem(CLAVE_CARRITO) || '[]');
            if (!Array.isArray(crudo)) return [];
            return crudo.filter(i => i && Number.isInteger(Number(i.idProducto)) && Number.isInteger(Number(i.cantidad)))
                .map(i => ({ idProducto: Number(i.idProducto), cantidad: Number(i.cantidad) }))
                .filter(i => i.cantidad > 0);
        } catch (e) {
            return [];
        }
    }

    function guardarCarrito() {
        try {
            localStorage.setItem(CLAVE_CARRITO, JSON.stringify(state.carrito));
        } catch (e) {
            /* almacenamiento local no disponible */
        }
    }

    function unidadesCarrito() {
        return state.carrito.reduce((total, item) => total + item.cantidad, 0);
    }

    function imagenProducto(producto) {
        const url = producto && producto.imagenUrl ? String(producto.imagenUrl).trim() : '';
        if (url) return url;
        const nombre = (producto && producto.nombre ? producto.nombre : '').toLowerCase();
        if (nombre.includes('cheesecake')) return '/assets/img/fresas-crema-arequipe.png';
        if (nombre.includes('cupcake')) return '/assets/img/mini-fresas-crema.png';
        if (nombre.includes('fresa')) return '/assets/img/fresas-crema-clasica.png';
        return '/assets/img/etherware-marca-fresa.svg';
    }

    function badge(estado, texto) {
        const visible = texto || String(estado || '').replace(/_/g, ' ');
        return '<span class="ew-badge ew-badge-' + esc(estado || '') + '">' + esc(visible) + '</span>';
    }

    function fechaHora(valor) {
        if (!valor) return '—';
        const fecha = new Date(valor);
        if (isNaN(fecha.getTime())) return String(valor);
        return fecha.toLocaleString('es-CO', { dateStyle: 'short', timeStyle: 'short' });
    }

    function hoy() {
        const ahora = new Date();
        const local = new Date(ahora.getTime() - ahora.getTimezoneOffset() * 60000);
        return local.toISOString().slice(0, 10);
    }

    function opciones(valores, seleccionado, etiquetas) {
        return (valores || []).map(valor => {
            const etiqueta = etiquetas && etiquetas[valor] ? etiquetas[valor] : valor;
            return '<option value="' + attr(valor) + '"' + (String(valor) === String(seleccionado || '') ? ' selected' : '') + '>'
                + esc(etiqueta) + '</option>';
        }).join('');
    }

    function alertaHtml(flash) {
        if (!flash) return '';
        const clase = flash.tipo === 'ok' ? 'ew-alert-ok' : flash.tipo === 'info' ? 'ew-alert-info' : 'ew-alert-error';
        const rol = flash.tipo === 'error' ? 'alert' : 'status';
        return '<div class="ew-alert ' + clase + '" role="' + rol + '">' + esc(flash.texto) + '</div>';
    }

    /* ------------------------------- API REST ------------------------------ */

    async function api(ruta, metodo, cuerpo) {
        const opciones = { method: metodo || 'GET', headers: {}, credentials: 'same-origin' };
        if (cuerpo !== undefined && cuerpo !== null) {
            opciones.headers['Content-Type'] = 'application/json';
            opciones.body = JSON.stringify(cuerpo);
        }
        let respuesta;
        try {
            respuesta = await fetch(ruta, opciones);
        } catch (e) {
            const error = new Error('No fue posible conectar con el servidor. Intenta nuevamente.');
            error.status = 0;
            throw error;
        }
        const texto = await respuesta.text();
        let datos = null;
        if (texto) {
            try {
                datos = JSON.parse(texto);
            } catch (e) {
                datos = null;
            }
        }
        if (!respuesta.ok) {
            let mensaje = datos && (datos.mensaje || datos.error || datos.message);
            if (!mensaje) {
                if (respuesta.status === 401) mensaje = 'Debes iniciar sesión para continuar.';
                else if (respuesta.status === 403) mensaje = 'No tienes permisos para realizar esta acción.';
                else if (respuesta.status === 404) mensaje = 'El recurso solicitado no existe.';
                else mensaje = 'No fue posible completar la solicitud.';
            }
            const error = new Error(mensaje);
            error.status = respuesta.status;
            throw error;
        }
        return datos;
    }

    /* ------------------------------- rutas --------------------------------- */

    function normalizarRuta(ruta) {
        let r = (ruta || '/catalogo').trim();
        if (!r.startsWith('/')) r = '/' + r;
        if (r.length > 1) r = r.replace(/\/+$/, '');
        const alias = {
            '/': '/catalogo', '/inicio': '/catalogo', '/index': '/catalogo',
            '/inventario': '/inventario/productos',
            '/pedidos/rutas': '/rutas',
            '/repartidor/entregas': '/repartidor'
        };
        return alias[r] || r;
    }

    function parsearHash() {
        const bruto = (location.hash || '').replace(/^#/, '') || '/catalogo';
        const indice = bruto.indexOf('?');
        const ruta = normalizarRuta(indice >= 0 ? bruto.slice(0, indice) : bruto);
        const query = {};
        if (indice >= 0) {
            new URLSearchParams(bruto.slice(indice + 1)).forEach((valor, clave) => { query[clave] = valor; });
        }
        return { ruta, query };
    }

    function registrarPublica(patron, seccion, fn) {
        rutas.push({ patron, seccion, privada: false, roles: null, fn });
    }

    function registrarPrivada(patron, roles, seccion, fn) {
        rutas.push({ patron, seccion, privada: true, roles: Array.isArray(roles) ? roles : [roles], fn });
    }

    function resolverRuta(ruta) {
        for (const definicion of rutas) {
            const partes = definicion.patron.split('/').filter(Boolean);
            const actuales = ruta.split('/').filter(Boolean);
            if (partes.length !== actuales.length) continue;
            const params = {};
            let coincide = true;
            for (let i = 0; i < partes.length; i++) {
                if (partes[i].startsWith(':')) {
                    params[partes[i].slice(1)] = decodeURIComponent(actuales[i]);
                } else if (partes[i] !== actuales[i]) {
                    coincide = false;
                    break;
                }
            }
            if (coincide) return { definicion, params };
        }
        return null;
    }

    function ir(ruta) {
        const destino = '#' + ruta;
        if (location.hash === destino) render();
        else location.hash = destino;
    }

    function flashOk(texto) { state.flash = { tipo: 'ok', texto }; }
    function flashInfo(texto) { state.flash = { tipo: 'info', texto }; }
    function flashError(texto) { state.flash = { tipo: 'error', texto }; }

    function manejarError(error) {
        const status = error && error.status;
        const mensaje = (error && error.message) || 'No fue posible completar la acción.';
        if (status === 401) {
            state.usuario = null;
            flashError(mensaje || 'Debes iniciar sesión.');
            ir('/login');
            return;
        }
        flashError(mensaje);
        render();
    }

    async function ejecutar(accion, exito, destino) {
        try {
            const resultado = await accion();
            if (exito) flashOk(exito);
            if (destino) ir(destino);
            else await render();
            return resultado;
        } catch (error) {
            manejarError(error);
            return undefined;
        }
    }

    function escuchar(selector, evento, fn, raiz) {
        (raiz || app).querySelectorAll(selector).forEach(el => {
            el.addEventListener(evento, async ev => {
                if (evento === 'submit' || (evento === 'click' && !el.matches('a'))) ev.preventDefault();
                try {
                    await fn(ev, el);
                } catch (error) {
                    manejarError(error);
                }
            });
        });
    }

    /* ------------------------------ plantillas ----------------------------- */

    function marca(extra) {
        return '<a class="ew-marca" href="#/catalogo">'
            + '<img class="ew-marca-logo-img" src="/assets/img/etherware-marca-fresa.svg" alt="">'
            + '<span>Fresitas <small>' + esc(extra) + '</small></span></a>';
    }

    function cabeceraPublica() {
        const unidades = unidadesCarrito();
        const rutaActual = parsearHash().ruta;
        const enlace = (ruta, texto, seccion) =>
            '<a class="ew-nav-link ' + (rutaActual === ruta ? 'activo' : '') + '" href="#' + ruta + '">' + texto + '</a>';
        return '<header class="ew-publico-header"><div class="ew-contenedor ew-publico-header-inner">'
            + marca('Catálogo')
            + '<nav class="ew-nav" aria-label="Navegación pública">'
            + enlace('/catalogo', 'Catálogo')
            + enlace('/carrito', 'Carrito <span class="ew-carrito-contador">' + unidades + '</span>')
            + (state.usuario
                ? '<a class="ew-nav-link" href="#' + attr(state.rutaInicio || '/catalogo') + '">Mi panel</a>'
                : enlace('/login', 'Ingresar'))
            + '</nav></div></header>';
    }

    function piePublico() {
        return '<footer class="ew-footer"><div class="ew-contenedor">'
            + '<span>Fresitas · Pedidos por WhatsApp con pago validado manualmente.</span>'
            + '<a class="ew-footer-link" href="#/login">Acceso interno</a></div></footer>';
    }

    function cabeceraPrivada(seccion) {
        const usr = state.usuario || {};
        const rol = Number(usr.idRol || 0);
        const activo = s => s === seccion ? 'activo' : '';
        const enlaces = [];
        if (rol === 1) enlaces.push('<a class="ew-nav-link ' + activo('dashboard') + '" href="#/dashboard">Dashboard</a>');
        if (rol === 1 || rol === 2) enlaces.push('<a class="ew-nav-link ' + activo('inventario') + '" href="#/inventario/productos">Inventario</a>');
        if (rol === 1 || rol === 3 || rol === 4) enlaces.push('<a class="ew-nav-link ' + activo('pedidos') + '" href="#/pedidos">Pedidos</a>');
        if (rol === 1 || rol === 3) enlaces.push('<a class="ew-nav-link ' + activo('rutas') + '" href="#/rutas">Rutas</a>');
        if (rol === 1 || rol === 4) enlaces.push('<a class="ew-nav-link ' + activo('crm') + '" href="#/crm">CRM / Leads</a>');
        if (rol === 1) enlaces.push('<a class="ew-nav-link ' + activo('usuarios') + '" href="#/usuarios">Usuarios</a>');
        if (rol === 5) enlaces.push('<a class="ew-nav-link ' + activo('repartidor') + '" href="#/repartidor">Mis entregas</a>');
        return '<header class="ew-topbar"><div class="ew-contenedor ew-topbar-inner">'
            + marca('Gestión')
            + '<nav class="ew-nav" aria-label="Navegación principal">' + enlaces.join('') + '</nav>'
            + '<div class="ew-usuario"><span class="ew-usuario-info"><strong>' + esc(usr.nombre || '')
            + '</strong><small>' + esc(usr.nombreRol || '') + '</small></span>'
            + '<form id="ew-logout" class="ew-logout-form"><button class="ew-btn ew-btn-outline ew-btn-sm" type="submit">Salir</button></form>'
            + '</div></div></header>';
    }

    function piePrivado() {
        return '<footer class="ew-footer"><div class="ew-contenedor">'
            + 'Fresitas · Gestión de inventario, pedidos, entregas y clientes</div></footer>';
    }

    function pantallaError(titulo, detalle, codigo) {
        return '<section class="ew-error-card ew-error-en-linea"><span class="ew-marca-logo ew-marca-logo-grande" aria-hidden="true">F</span>'
            + (codigo ? '<p class="ew-error-codigo">' + esc(codigo) + '</p>' : '')
            + '<h1>' + esc(titulo) + '</h1><p class="ew-error-detalle">' + esc(detalle) + '</p>'
            + '<div class="ew-error-acciones"><a class="ew-btn ew-btn-primary" href="#/catalogo">Ir al catálogo</a>'
            + (state.usuario ? '<a class="ew-btn ew-btn-outline" href="#' + attr(state.rutaInicio) + '">Volver a mi panel</a>'
                : '<a class="ew-btn ew-btn-outline" href="#/login">Iniciar sesión</a>') + '</div></section>';
    }

    function pintarVista(vista, definicion) {
        const flash = state.flash;
        state.flash = null;
        const tipo = vista.tipo || (definicion.privada ? 'privado' : 'publico');
        document.title = (vista.titulo || 'Fresitas') + ' | Fresitas';
        if (tipo === 'login') {
            document.body.className = 'ew-body ew-login-body';
            app.innerHTML = vista.contenido;
        } else if (tipo === 'privado') {
            document.body.className = 'ew-body ew-privado';
            app.innerHTML = cabeceraPrivada(vista.seccion || definicion.seccion)
                + '<main class="ew-contenedor ew-main">' + alertaHtml(flash) + vista.contenido + '</main>' + piePrivado();
        } else {
            document.body.className = 'ew-body ew-publico';
            app.innerHTML = cabeceraPublica()
                + '<main class="ew-contenedor ew-main ew-main-publico">' + alertaHtml(flash) + vista.contenido + '</main>' + piePublico();
        }
        const salir = app.querySelector('#ew-logout');
        if (salir) {
            salir.addEventListener('submit', async ev => {
                ev.preventDefault();
                try { await api('/api/auth/logout', 'POST', {}); } catch (e) { /* sesión ya cerrada */ }
                state.usuario = null;
                state.rutaInicio = '/catalogo';
                flashOk('Sesión cerrada correctamente.');
                ir('/catalogo');
            });
        }
        if (typeof vista.montar === 'function') vista.montar();
        window.scrollTo(0, 0);
    }

    async function render() {
        const token = ++tokenRender;
        const parsed = parsearHash();
        let ruta = parsed.ruta;
        if (ruta === '/login' && state.usuario) {
            ruta = normalizarRuta(state.rutaInicio || '/catalogo');
            history.replaceState(null, '', '#' + ruta);
        }
        const encontrada = resolverRuta(ruta);
        if (!encontrada) {
            pintarVista({ tipo: state.usuario ? 'privado' : 'publico', titulo: 'Página no encontrada',
                contenido: pantallaError('Página no encontrada', 'La dirección solicitada no existe dentro de la aplicación.', '404') },
                { privada: !!state.usuario, seccion: '' });
            return;
        }
        const { definicion, params } = encontrada;
        if (definicion.privada && !state.usuario) {
            flashInfo('Inicia sesión para acceder al panel de gestión.');
            if (ruta !== '/login') ir('/login');
            return;
        }
        if (definicion.privada && !definicion.roles.includes(Number(state.usuario.idRol))) {
            pintarVista({ tipo: 'privado', titulo: 'Acceso no autorizado',
                contenido: pantallaError('Acceso no autorizado', 'Tu rol no tiene permisos para acceder a esta sección.', '403') }, definicion);
            return;
        }
        try {
            const vista = await definicion.fn({ params, query: parsed.query, ruta });
            if (token !== tokenRender) return;
            if (!vista) return;
            if (vista.redirigir) {
                if (vista.flash) state.flash = vista.flash;
                ir(vista.redirigir);
                return;
            }
            pintarVista(vista, definicion);
        } catch (error) {
            if (token !== tokenRender) return;
            if (error && error.status === 401) {
                state.usuario = null;
                flashError(error.message || 'Tu sesión expiró. Inicia sesión nuevamente.');
                ir('/login');
                return;
            }
            if (error && error.status === 403) {
                pintarVista({ tipo: 'privado', titulo: 'Acceso no autorizado',
                    contenido: pantallaError('Acceso no autorizado', error.message || 'Tu rol no tiene permisos para acceder a esta sección.', '403') }, definicion);
                return;
            }
            pintarVista({ tipo: definicion.privada ? 'privado' : 'publico', titulo: 'No fue posible cargar la vista',
                contenido: pantallaError('No fue posible cargar la vista', (error && error.message) || 'Intenta nuevamente.', '') }, definicion);
        }
    }

    window.F = {
        state, app, api, esc, attr, moneda, qs, badge, opciones, imagenProducto,
        fechaHora, hoy,
        ir, render, flashOk, flashInfo, flashError, manejarError, ejecutar, escuchar,
        registrarPublica, registrarPrivada, alertaHtml, pantallaError, guardarCarrito,
        unidadesCarrito, parsearHash, normalizarRuta, cabeceraPublica, piePublico,
        cabeceraPrivada, piePrivado
    };

    async function iniciar() {
        try {
            const sesion = await api('/api/auth/sesion');
            state.usuario = sesion.usuario;
            state.rutaInicio = sesion.rutaInicio || '/catalogo';
        } catch (e) {
            state.usuario = null;
            state.rutaInicio = '/catalogo';
        }
        window.addEventListener('hashchange', render);
        if (!location.hash || location.hash === '#') history.replaceState(null, '', '#/catalogo');
        render();
    }

    if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', iniciar);
    else iniciar();
})();
