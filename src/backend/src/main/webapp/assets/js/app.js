/* Fresitas · interacciones del portal público y panel interno */
(function () {
    'use strict';

    document.addEventListener('submit', function (evento) {
        var formulario = evento.target;
        if (!(formulario instanceof HTMLFormElement)) {
            return;
        }
        var mensaje = formulario.getAttribute('data-confirm');
        if (mensaje && formulario.dataset.confirmado !== '1') {
            if (!window.confirm(mensaje)) {
                evento.preventDefault();
                return;
            }
            formulario.dataset.confirmado = '1';
            window.setTimeout(function () {
                delete formulario.dataset.confirmado;
            }, 700);
        }
    });

    function iniciarFormularioPedido() {
        var formulario = document.getElementById('formPedido');
        if (!formulario) {
            return;
        }
        var selectCliente = document.getElementById('idCliente');
        var bloqueNuevo = document.getElementById('bloqueClienteNuevo');
        var bloqueDireccion = document.getElementById('bloqueDireccionExistente');
        var direccion = document.getElementById('direccionEntrega');
        var camposNuevos = Array.prototype.slice.call(
            formulario.querySelectorAll('#bloqueClienteNuevo input, #bloqueClienteNuevo select, #bloqueClienteNuevo textarea')
        );
        var requeridosNuevos = Array.prototype.slice.call(
            formulario.querySelectorAll('[data-requerido-nuevo]')
        );

        function sincronizarCliente() {
            var esNuevo = !selectCliente.value;
            if (bloqueNuevo) {
                bloqueNuevo.hidden = !esNuevo;
            }
            camposNuevos.forEach(function (campo) {
                campo.disabled = !esNuevo;
            });
            requeridosNuevos.forEach(function (campo) {
                campo.required = esNuevo;
            });
            if (bloqueDireccion) {
                bloqueDireccion.hidden = esNuevo;
            }
            if (direccion) {
                direccion.disabled = esNuevo;
            }
        }

        if (selectCliente) {
            selectCliente.addEventListener('change', sincronizarCliente);
            sincronizarCliente();
        }

        var contenedor = document.getElementById('filasProductos');
        var plantilla = document.getElementById('plantillaFilaProducto');
        var botonAgregar = document.getElementById('btnAgregarProducto');
        if (contenedor && plantilla && botonAgregar) {
            botonAgregar.addEventListener('click', function () {
                var clon = plantilla.content.cloneNode(true);
                contenedor.appendChild(clon);
                var ultimaFila = contenedor.lastElementChild;
                if (ultimaFila) {
                    var primerSelect = ultimaFila.querySelector('select');
                    if (primerSelect) {
                        primerSelect.focus();
                    }
                }
            });

            contenedor.addEventListener('click', function (evento) {
                var boton = evento.target.closest('.ew-btn-quitar-fila');
                if (!boton) {
                    return;
                }
                var fila = boton.closest('.ew-fila-producto');
                if (!fila) {
                    return;
                }
                if (contenedor.querySelectorAll('.ew-fila-producto').length > 1) {
                    fila.remove();
                } else {
                    var select = fila.querySelector('select[name="idProducto"]');
                    var cantidad = fila.querySelector('input[name="cantidad"]');
                    if (select) {
                        select.value = '';
                    }
                    if (cantidad) {
                        cantidad.value = '1';
                    }
                    if (select) {
                        select.focus();
                    }
                }
            });
        }

        formulario.addEventListener('submit', function (evento) {
            if (!contenedor) {
                return;
            }
            var ids = Array.prototype.slice.call(
                contenedor.querySelectorAll('select[name="idProducto"]')
            ).map(function (select) {
                return select.value;
            }).filter(function (valor) {
                return valor !== '';
            });
            var unicos = new Set(ids);
            if (ids.length !== unicos.size) {
                evento.preventDefault();
                window.alert('No repitas un producto en dos filas del mismo pedido.');
            }
        });
    }

    function iniciarFormularioMovimiento() {
        var formulario = document.getElementById('formMovimiento');
        if (!formulario) {
            return;
        }
        var selects = Array.prototype.slice.call(
            formulario.querySelectorAll('[data-movimiento-item]')
        );
        selects.forEach(function (select) {
            select.addEventListener('change', function () {
                if (!select.value) {
                    return;
                }
                selects.forEach(function (otro) {
                    if (otro !== select) {
                        otro.value = '';
                    }
                });
            });
        });
        formulario.addEventListener('submit', function (evento) {
            var seleccionados = selects.filter(function (select) {
                return select.value !== '';
            });
            if (seleccionados.length !== 1) {
                evento.preventDefault();
                window.alert('Selecciona exactamente un producto o un insumo para el movimiento.');
            }
        });
    }

    function iniciar() {
        iniciarFormularioPedido();
        iniciarFormularioMovimiento();
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', iniciar);
    } else {
        iniciar();
    }
})();
