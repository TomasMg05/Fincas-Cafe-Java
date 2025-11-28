import { api, tokenManager } from './api.js';

// ===================================
// VARIABLES GLOBALES
// ===================================
let municipios = [];
let fincas = [];
let usuarioActual = null;

// ===================================
// INICIALIZACIÓN
// ===================================
document.addEventListener('DOMContentLoaded', async () => {
    verificarAutenticacion();
    inicializarEventListeners();
    await cargarDatosIniciales();
    await cargarTodasLasFincas();
});

// ===================================
// AUTENTICACIÓN Y PERMISOS
// ===================================
function verificarAutenticacion() {
    if (api.auth.isAuthenticated()) {
        usuarioActual = api.auth.getUsuarioActual();
        console.log('Usuario autenticado:', usuarioActual);
        mostrarBarraUsuario();
        mostrarSeccionesSegunRol();
    } else {
        console.log('Usuario no autenticado');
        ocultarSeccionesProtegidas();
    }
}

function mostrarBarraUsuario() {
    const userBar = document.getElementById('userBar');
    const userGreeting = document.getElementById('userGreeting');
    const userType = document.getElementById('userType');

    userBar.style.display = 'flex';
    userGreeting.textContent = `Bienvenido, ${usuarioActual.nombreCompleto}`;
    userType.textContent = usuarioActual.tipoUsuario;
}

function mostrarSeccionesSegunRol() {
    const adminSection = document.querySelector('[data-section="admin"]');
    const reportesSection = document.querySelector('[data-section="reportes"]');

    // Solo ADMIN y CAMPESINO pueden ver Administración y Reportes
    if (usuarioActual.tipoUsuario === 'ADMIN' || usuarioActual.tipoUsuario === 'CAMPESINO') {
        if (adminSection) adminSection.style.display = 'block';
        if (reportesSection) reportesSection.style.display = 'block';
    } else {
        if (adminSection) adminSection.style.display = 'none';
        if (reportesSection) reportesSection.style.display = 'none';
    }
}

function ocultarSeccionesProtegidas() {
    const adminSection = document.querySelector('[data-section="admin"]');
    const reportesSection = document.querySelector('[data-section="reportes"]');
    if (adminSection) adminSection.style.display = 'none';
    if (reportesSection) reportesSection.style.display = 'none';
}

function esAdmin() {
    return usuarioActual && usuarioActual.tipoUsuario === 'ADMIN';
}

function esCampesino() {
    return usuarioActual && usuarioActual.tipoUsuario === 'CAMPESINO';
}

function puedeEditarFinca(fincaId) {
    // Admin puede editar todo
    if (esAdmin()) return true;
    
    // Campesino solo puede editar sus fincas asignadas
    if (esCampesino()) {
        // TODO: Verificar si la finca está asignada al campesino
        // Por ahora, permitimos que edite solo si está asignado
        return true; // Cambiaremos esto cuando implementemos la verificación
    }
    
    return false;
}

window.cerrarSesion = () => {
    api.auth.logout();
    window.location.href = 'login.html';
};

// ===================================
// EVENT LISTENERS
// ===================================
function inicializarEventListeners() {
    // Navegación entre secciones
    document.querySelectorAll('.nav-btn').forEach(btn => {
        btn.addEventListener('click', () => {
            const section = btn.getAttribute('data-section');
            cambiarSeccion(section);
        });
    });

    // Filtros
    const btnBuscar = document.getElementById('btnBuscar');
    const btnLimpiar = document.getElementById('btnLimpiar');
    if (btnBuscar) btnBuscar.addEventListener('click', aplicarFiltros);
    if (btnLimpiar) btnLimpiar.addEventListener('click', limpiarFiltros);

    // Historial de compras
    const btnHistorial = document.getElementById('btnHistorial');
    if (btnHistorial) btnHistorial.addEventListener('click', cargarHistorialCompras);

    // Formularios
    const compraForm = document.getElementById('compraForm');
    const formAgregarMunicipio = document.getElementById('formAgregarMunicipio');
    const formAgregarFinca = document.getElementById('formAgregarFinca');
    const formAgregarProducto = document.getElementById('formAgregarProducto');
    
    if (compraForm) compraForm.addEventListener('submit', realizarCompra);
    if (formAgregarMunicipio) formAgregarMunicipio.addEventListener('submit', agregarMunicipio);
    if (formAgregarFinca) formAgregarFinca.addEventListener('submit', agregarFinca);
    if (formAgregarProducto) formAgregarProducto.addEventListener('submit', agregarProducto);

    // Calcular total en tiempo real
    const cantidadCompra = document.getElementById('cantidadCompra');
    if (cantidadCompra) cantidadCompra.addEventListener('input', calcularTotalCompra);
}

function cambiarSeccion(seccionId) {
    // Cambiar botones activos
    document.querySelectorAll('.nav-btn').forEach(btn => btn.classList.remove('active'));
    const btnActivo = document.querySelector(`[data-section="${seccionId}"]`);
    if (btnActivo) btnActivo.classList.add('active');

    // Cambiar secciones activas
    document.querySelectorAll('.section').forEach(section => section.classList.remove('active'));
    const seccion = document.getElementById(seccionId);
    if (seccion) seccion.classList.add('active');

    // Cargar datos según la sección
    if (seccionId === 'reportes') {
        cargarReportes();
    }
}

// ===================================
// CARGA DE DATOS INICIALES
// ===================================
async function cargarDatosIniciales() {
    try {
        municipios = await api.municipios.obtenerTodos();
        cargarMunicipiosEnFiltros();
        cargarMunicipiosEnFormularios();
    } catch (error) {
        console.error('Error al cargar municipios:', error);
        mostrarAlerta('Error al cargar municipios: ' + error.message, 'danger');
    }
}

function cargarMunicipiosEnFiltros() {
    const select = document.getElementById('municipioFilter');
    if (!select) return;
    
    select.innerHTML = '<option value="">Todos los municipios</option>';
    
    municipios.forEach(m => {
        const option = document.createElement('option');
        option.value = m.id;
        option.textContent = `${m.nombre} - ${m.departamento}`;
        select.appendChild(option);
    });
}

function cargarMunicipiosEnFormularios() {
    const select = document.getElementById('nuevaFincaMunicipio');
    if (!select) return;
    
    select.innerHTML = '<option value="">Seleccione un municipio</option>';
    municipios.forEach(m => {
        const option = document.createElement('option');
        option.value = m.id;
        option.textContent = `${m.nombre} - ${m.departamento}`;
        select.appendChild(option);
    });
}

// ===================================
// FINCAS
// ===================================
async function cargarTodasLasFincas() {
    try {
        fincas = await api.fincas.obtenerTodas();
        mostrarFincas(fincas);
        cargarFincasEnFormularios();
    } catch (error) {
        console.error('Error al cargar fincas:', error);
        mostrarAlerta('Error al cargar fincas: ' + error.message, 'danger');
    }
}

function mostrarFincas(fincasArray) {
    const container = document.getElementById('fincasContainer');
    if (!container) return;
    
    container.innerHTML = '';

    if (fincasArray.length === 0) {
        container.innerHTML = '<p style="text-align: center; padding: 40px; color: #666;">No se encontraron fincas</p>';
        return;
    }

    fincasArray.forEach(finca => {
        const card = document.createElement('div');
        card.className = 'card';

        // CONTROL DE PERMISOS: Solo mostrar botones si tiene permisos
        let botonesAdmin = '';
        if (esAdmin()) {
            // Admin puede editar y eliminar todo
            botonesAdmin = `
                <button class="btn btn-warning" onclick="editarFinca(${finca.id})">
                    ✏️ Editar
                </button>
                <button class="btn btn-danger" onclick="eliminarFinca(${finca.id})">
                    🗑️ Eliminar
                </button>
            `;
        } else if (esCampesino()) {
            // Campesino solo puede editar (eliminar no)
            botonesAdmin = `
                <button class="btn btn-warning" onclick="editarFinca(${finca.id})">
                    ✏️ Editar
                </button>
            `;
        }

        card.innerHTML = `
            <h4>🏠 ${finca.nombre}</h4>
            <div class="card-info">
                <strong>📍 Municipio:</strong> ${finca.municipio?.nombre || 'N/A'}, ${finca.municipio?.departamento || ''}
            </div>
            <div class="card-info">
                <strong>📌 Ubicación:</strong> ${finca.ubicacion || 'No especificada'}
            </div>
            <div class="card-info">
                <strong>📞 Contacto:</strong> ${finca.contacto || 'No disponible'}
            </div>
            <div class="card-info">
                <strong>📦 Capacidad:</strong> ${finca.capacidadProductiva || 'No especificada'}
            </div>
            <div class="card-actions">
                <button class="btn btn-primary" onclick="verProductos(${finca.id}, '${finca.nombre}')">
                    ☕ Ver Productos
                </button>
                ${botonesAdmin}
            </div>
        `;
        container.appendChild(card);
    });

    const resultsTitle = document.getElementById('resultsTitle');
    if (resultsTitle) {
        resultsTitle.textContent = `${fincasArray.length} Fincas Encontradas`;
    }
}

function cargarFincasEnFormularios() {
    const select = document.getElementById('nuevoProductoFinca');
    if (!select) return;
    
    select.innerHTML = '<option value="">Seleccione una finca</option>';
    fincas.forEach(f => {
        const option = document.createElement('option');
        option.value = f.id;
        option.textContent = f.nombre;
        select.appendChild(option);
    });
}

window.verProductos = async (fincaId, fincaNombre) => {
    try {
        const productos = await api.productos.obtenerPorFinca(fincaId);
        mostrarModalProductos(productos, fincaNombre, fincaId);
    } catch (error) {
        console.error('Error al cargar productos:', error);
        mostrarAlerta('Error al cargar productos: ' + error.message, 'danger');
    }
};

function mostrarModalProductos(productos, fincaNombre, fincaId) {
    const modalTitle = document.getElementById('modalFincaNombre');
    if (modalTitle) modalTitle.textContent = `☕ Productos de ${fincaNombre}`;
    
    const container = document.getElementById('productosContainer');
    if (!container) return;
    
    container.innerHTML = '';

    if (productos.length === 0) {
        container.innerHTML = '<p style="text-align: center; padding: 30px;">Esta finca no tiene productos disponibles</p>';
    } else {
        productos.forEach(producto => {
            const item = document.createElement('div');
            item.className = 'producto-item';
            
            // CONTROL DE PERMISOS: Botones de edición/eliminación
            let botonesAdmin = '';
            if (esAdmin() || esCampesino()) {
                botonesAdmin = `
                    <button class="btn btn-warning btn-sm" onclick="editarProducto(${producto.id})">
                        ✏️ Editar
                    </button>
                    ${esAdmin() ? `<button class="btn btn-danger btn-sm" onclick="eliminarProducto(${producto.id})">🗑️ Eliminar</button>` : ''}
                `;
            }
            
            item.innerHTML = `
                <h5>${producto.nombre}</h5>
                <p><strong>Variedad:</strong> ${producto.variedad}</p>
                <p><strong>Precio:</strong> $${producto.precio.toLocaleString('es-CO')}/kg</p>
                <p><strong>Disponible:</strong> ${producto.disponibilidad} kg</p>
                <p>${producto.descripcion || ''}</p>
                <div style="display: flex; gap: 10px; margin-top: 10px;">
                    <button class="btn btn-success" onclick="abrirModalCompra(${producto.id}, '${producto.nombre}', ${producto.precio}, ${producto.disponibilidad})" 
                            ${producto.disponibilidad === 0 ? 'disabled' : ''}>
                        🛒 ${producto.disponibilidad === 0 ? 'Sin Stock' : 'Comprar'}
                    </button>
                    ${botonesAdmin}
                </div>
            `;
            container.appendChild(item);
        });
    }

    abrirModal('productosModal');
}

window.abrirModalCompra = (productoId, nombre, precio, disponibilidad) => {
    if (!api.auth.isAuthenticated()) {
        mostrarAlerta('Debes iniciar sesión para realizar compras', 'warning');
        setTimeout(() => window.location.href = 'login.html', 2000);
        return;
    }

    document.getElementById('productoIdCompra').value = productoId;
    document.getElementById('precioUnitarioCompra').value = precio;
    document.getElementById('productoNombreCompra').value = nombre;
    document.getElementById('precioMostrarCompra').value = `$${precio.toLocaleString('es-CO')}/kg`;
    document.getElementById('cantidadCompra').value = 1;
    document.getElementById('cantidadCompra').max = disponibilidad;
    
    // Autocompletar con datos del usuario si está logueado
    if (usuarioActual) {
        document.getElementById('clienteNombre').value = usuarioActual.nombreCompleto || '';
        document.getElementById('clienteContacto').value = usuarioActual.email || '';
    }
    
    calcularTotalCompra();
    abrirModal('compraModal');
};

function calcularTotalCompra() {
    const cantidad = parseFloat(document.getElementById('cantidadCompra')?.value) || 0;
    const precio = parseFloat(document.getElementById('precioUnitarioCompra')?.value) || 0;
    const total = cantidad * precio;
    const totalElement = document.getElementById('totalCompra');
    if (totalElement) {
        totalElement.textContent = `$${total.toLocaleString('es-CO')}`;
    }
}

async function realizarCompra(e) {
    e.preventDefault();

    const data = {
        productoId: parseInt(document.getElementById('productoIdCompra').value),
        cantidad: parseFloat(document.getElementById('cantidadCompra').value),
        precioUnitario: parseFloat(document.getElementById('precioUnitarioCompra').value),
        clienteNombre: document.getElementById('clienteNombre').value,
        clienteContacto: document.getElementById('clienteContacto').value
    };

    try {
        await api.compras.crear(data);
        mostrarAlerta('¡Compra realizada exitosamente! Recibirás un correo de confirmación.', 'success');
        cerrarModal('compraModal');
        cerrarModal('productosModal');
        document.getElementById('compraForm').reset();
    } catch (error) {
        console.error('Error al realizar compra:', error);
        mostrarAlerta('Error al realizar compra: ' + error.message, 'danger');
    }
}

window.eliminarFinca = async (id) => {
    if (!esAdmin()) {
        mostrarAlerta('Solo los administradores pueden eliminar fincas', 'danger');
        return;
    }

    if (!confirm('¿Estás seguro de eliminar esta finca? Se eliminarán todos sus productos y registros relacionados.')) {
        return;
    }

    try {
        await api.fincas.eliminar(id);
        mostrarAlerta('Finca eliminada exitosamente', 'success');
        await cargarTodasLasFincas();
    } catch (error) {
        console.error('Error al eliminar finca:', error);
        mostrarAlerta('Error al eliminar finca: ' + error.message, 'danger');
    }
};

// ===================================
// FILTROS
// ===================================
async function aplicarFiltros() {
    const municipioId = document.getElementById('municipioFilter')?.value;

    try {
        let fincasFiltradas = [...fincas];

        if (municipioId) {
            fincasFiltradas = await api.fincas.obtenerPorMunicipio(municipioId);
        }

        mostrarFincas(fincasFiltradas);
    } catch (error) {
        console.error('Error al aplicar filtros:', error);
        mostrarAlerta('Error al aplicar filtros: ' + error.message, 'danger');
    }
}

async function limpiarFiltros() {
    const municipioFilter = document.getElementById('municipioFilter');
    const variedadFilter = document.getElementById('variedadFilter');
    if (municipioFilter) municipioFilter.value = '';
    if (variedadFilter) variedadFilter.value = '';
    await cargarTodasLasFincas();
}

// ===================================
// REPORTES
// ===================================
async function cargarReportes() {
    if (!api.auth.isAuthenticated()) {
        mostrarAlerta('Debes iniciar sesión para ver los reportes', 'warning');
        return;
    }

    try {
        const estadisticas = await api.reportes.estadisticas();
        mostrarEstadisticas(estadisticas);

        const productosMasVendidos = await api.reportes.productosMasVendidos(5);
        mostrarProductosMasVendidos(productosMasVendidos);

        const ventasPorMunicipio = await api.reportes.ventasPorMunicipio();
        mostrarVentasPorMunicipio(ventasPorMunicipio);
    } catch (error) {
        console.error('Error al cargar reportes:', error);
        mostrarAlerta('Error al cargar reportes: ' + error.message, 'danger');
    }
}

function mostrarEstadisticas(stats) {
    const container = document.getElementById('estadisticasContainer');
    if (!container) return;
    
    container.innerHTML = `
        <div class="stat-card">
            <h4>🏠 Total Fincas</h4>
            <div class="stat-value">${stats.totalFincas || 0}</div>
        </div>
        <div class="stat-card">
            <h4>☕ Total Productos</h4>
            <div class="stat-value">${stats.totalProductos || 0}</div>
        </div>
        <div class="stat-card">
            <h4>🛒 Total Compras</h4>
            <div class="stat-value">${stats.totalCompras || 0}</div>
        </div>
        <div class="stat-card">
            <h4>💰 Total Ventas</h4>
            <div class="stat-value">$${parseFloat(stats.totalVentas || 0).toLocaleString('es-CO')}</div>
        </div>
        <div class="stat-card">
            <h4>👥 Total Usuarios</h4>
            <div class="stat-value">${stats.totalUsuarios || 0}</div>
        </div>
    `;
}

function mostrarProductosMasVendidos(productos) {
    const container = document.getElementById('productosMasVendidosContainer');
    if (!container) return;
    
    if (productos.length === 0) {
        container.innerHTML = '<p>No hay datos de ventas disponibles</p>';
        return;
    }

    let html = '<table><thead><tr><th>Producto</th><th>Finca</th><th>Ventas</th><th>Kg Vendidos</th><th>Ingresos</th></tr></thead><tbody>';
    
    productos.forEach(p => {
        html += `
            <tr>
                <td>${p.producto}</td>
                <td>${p.finca}</td>
                <td>${p.cantidadVentas || 0}</td>
                <td>${parseFloat(p.totalKgVendidos || 0).toFixed(2)} kg</td>
                <td>$${parseFloat(p.ingresosTotales || 0).toLocaleString('es-CO')}</td>
            </tr>
        `;
    });
    
    html += '</tbody></table>';
    container.innerHTML = html;
}

function mostrarVentasPorMunicipio(ventas) {
    const container = document.getElementById('ventasPorMunicipioContainer');
    if (!container) return;
    
    if (ventas.length === 0) {
        container.innerHTML = '<p>No hay datos de ventas por municipio</p>';
        return;
    }

    let html = '<table><thead><tr><th>Municipio</th><th>Total Ventas</th><th>Kg Vendidos</th><th>Ingresos</th></tr></thead><tbody>';
    
    ventas.forEach(v => {
        html += `
            <tr>
                <td>${v.municipio}</td>
                <td>${v.totalVentas || 0}</td>
                <td>${parseFloat(v.kgVendidos || 0).toFixed(2)} kg</td>
                <td>$${parseFloat(v.ingresosTotales || 0).toLocaleString('es-CO')}</td>
            </tr>
        `;
    });
    
    html += '</tbody></table>';
    container.innerHTML = html;
}

// ===================================
// HISTORIAL DE COMPRAS
// ===================================
async function cargarHistorialCompras() {
    if (!api.auth.isAuthenticated()) {
        mostrarAlerta('Debes iniciar sesión para ver el historial', 'warning');
        return;
    }

    try {
        const compras = await api.compras.obtenerMisCompras();
        mostrarHistorial(compras);
    } catch (error) {
        console.error('Error al cargar historial:', error);
        mostrarAlerta('Error al cargar historial: ' + error.message, 'danger');
    }
}

function mostrarHistorial(compras) {
    const container = document.getElementById('historialComprasContainer');
    if (!container) return;
    
    if (compras.length === 0) {
        container.innerHTML = '<p>No tienes compras registradas</p>';
        return;
    }

    let html = '<table><thead><tr><th>Fecha</th><th>Producto</th><th>Cantidad</th><th>Total</th><th>Estado</th></tr></thead><tbody>';
    
    compras.forEach(c => {
        const fecha = new Date(c.fecha).toLocaleDateString('es-CO');
        html += `
            <tr>
                <td>${fecha}</td>
                <td>${c.producto?.nombre || 'N/A'}</td>
                <td>${c.cantidad} kg</td>
                <td>$${parseFloat(c.total).toLocaleString('es-CO')}</td>
                <td><span class="badge">${c.estado}</span></td>
            </tr>
        `;
    });
    
    html += '</tbody></table>';
    container.innerHTML = html;
}

// ===================================
// FORMULARIOS DE ADMINISTRACIÓN
// ===================================
async function agregarMunicipio(e) {
    e.preventDefault();

    if (!esAdmin()) {
        mostrarAlerta('Solo los administradores pueden agregar municipios', 'danger');
        return;
    }

    const data = {
        nombre: document.getElementById('nuevoMunicipioNombre').value,
        departamento: document.getElementById('nuevoMunicipioDepartamento').value,
        descripcion: document.getElementById('nuevoMunicipioDescripcion').value
    };

    try {
        await api.municipios.crear(data);
        mostrarAlerta('Municipio agregado exitosamente', 'success');
        cerrarModal('agregarMunicipioModal');
        await cargarDatosIniciales();
        e.target.reset();
    } catch (error) {
        console.error('Error al agregar municipio:', error);
        mostrarAlerta('Error al agregar municipio: ' + error.message, 'danger');
    }
}

async function agregarFinca(e) {
    e.preventDefault();

    if (!esAdmin() && !esCampesino()) {
        mostrarAlerta('No tienes permisos para agregar fincas', 'danger');
        return;
    }

    const municipioId = document.getElementById('nuevaFincaMunicipio').value;
    const data = {
        nombre: document.getElementById('nuevaFincaNombre').value,
        ubicacion: document.getElementById('nuevaFincaUbicacion').value,
        contacto: document.getElementById('nuevaFincaContacto').value,
        capacidadProductiva: document.getElementById('nuevaFincaCapacidad').value
    };

    try {
        await api.fincas.crear(data, municipioId);
        mostrarAlerta('Finca agregada exitosamente', 'success');
        cerrarModal('agregarFincaModal');
        await cargarTodasLasFincas();
        e.target.reset();
    } catch (error) {
        console.error('Error al agregar finca:', error);
        mostrarAlerta('Error al agregar finca: ' + error.message, 'danger');
    }
}

async function agregarProducto(e) {
    e.preventDefault();

    if (!esAdmin() && !esCampesino()) {
        mostrarAlerta('No tienes permisos para agregar productos', 'danger');
        return;
    }

    const fincaId = document.getElementById('nuevoProductoFinca').value;
    const data = {
        nombre: document.getElementById('nuevoProductoNombre').value,
        variedad: document.getElementById('nuevoProductoVariedad').value,
        precio: parseFloat(document.getElementById('nuevoProductoPrecio').value),
        disponibilidad: parseInt(document.getElementById('nuevoProductoDisponibilidad').value),
        descripcion: document.getElementById('nuevoProductoDescripcion').value
    };

    try {
        await api.productos.crear(data, fincaId);
        mostrarAlerta('Producto agregado exitosamente', 'success');
        cerrarModal('agregarProductoModal');
        e.target.reset();
    } catch (error) {
        console.error('Error al agregar producto:', error);
        mostrarAlerta('Error al agregar producto: ' + error.message, 'danger');
    }
}

// ===================================
// UTILIDADES
// ===================================
window.abrirModal = (modalId) => {
    const modal = document.getElementById(modalId);
    if (modal) modal.style.display = 'block';
};

window.cerrarModal = (modalId) => {
    const modal = document.getElementById(modalId);
    if (modal) modal.style.display = 'none';
};

function mostrarAlerta(mensaje, tipo) {
    const container = document.getElementById('alertContainer');
    if (!container) {
        console.warn('Alert container no encontrado');
        return;
    }
    
    const alert = document.createElement('div');
    alert.className = `alert alert-${tipo}`;
    alert.textContent = mensaje;
    container.appendChild(alert);
    
    setTimeout(() => {
        alert.remove();
    }, 5000);
}

// Cerrar modal al hacer clic fuera
window.onclick = (event) => {
    if (event.target.classList.contains('modal')) {
        event.target.style.display = 'none';
    }
};

// Placeholder para funciones que se implementarán
// ===================================
// EDITAR FINCA
// ===================================
window.editarFinca = async (id) => {
    if (!esAdmin() && !esCampesino()) {
        mostrarAlerta('No tienes permisos para editar fincas', 'danger');
        return;
    }

    try {
        // Obtener datos de la finca
        const finca = fincas.find(f => f.id === id);
        if (!finca) {
            mostrarAlerta('Finca no encontrada', 'danger');
            return;
        }

        // Rellenar formulario con datos actuales
        document.getElementById('nuevaFincaMunicipio').value = finca.municipio.id;
        document.getElementById('nuevaFincaNombre').value = finca.nombre;
        document.getElementById('nuevaFincaUbicacion').value = finca.ubicacion || '';
        document.getElementById('nuevaFincaContacto').value = finca.contacto || '';
        document.getElementById('nuevaFincaCapacidad').value = finca.capacidadProductiva || '';

        // Cambiar el comportamiento del formulario para actualizar en lugar de crear
        const form = document.getElementById('formAgregarFinca');
        form.onsubmit = async (e) => {
            e.preventDefault();
            await actualizarFinca(id);
        };

        // Cambiar título del modal
        const modalHeader = document.querySelector('#agregarFincaModal .modal-header h3');
        if (modalHeader) modalHeader.textContent = 'Editar Finca';

        // Abrir modal
        abrirModal('agregarFincaModal');
    } catch (error) {
        console.error('Error al cargar finca:', error);
        mostrarAlerta('Error al cargar datos de la finca', 'danger');
    }
};

async function actualizarFinca(id) {
    const municipioId = document.getElementById('nuevaFincaMunicipio').value;
    const data = {
        nombre: document.getElementById('nuevaFincaNombre').value,
        ubicacion: document.getElementById('nuevaFincaUbicacion').value,
        contacto: document.getElementById('nuevaFincaContacto').value,
        capacidadProductiva: document.getElementById('nuevaFincaCapacidad').value
    };

    try {
        await api.fincas.actualizar(id, data, municipioId);
        mostrarAlerta('Finca actualizada exitosamente', 'success');
        cerrarModal('agregarFincaModal');
        await cargarTodasLasFincas();
        
        // Restaurar comportamiento original del formulario
        restaurarFormularioFinca();
    } catch (error) {
        console.error('Error al actualizar finca:', error);
        mostrarAlerta('Error al actualizar finca: ' + error.message, 'danger');
    }
}

function restaurarFormularioFinca() {
    const form = document.getElementById('formAgregarFinca');
    const modalHeader = document.querySelector('#agregarFincaModal .modal-header h3');
    
    if (modalHeader) modalHeader.textContent = 'Agregar Nueva Finca';
    form.onsubmit = agregarFinca;
    form.reset();
}

// ===================================
// EDITAR PRODUCTO
// ===================================
window.editarProducto = async (id) => {
    if (!esAdmin() && !esCampesino()) {
        mostrarAlerta('No tienes permisos para editar productos', 'danger');
        return;
    }

    try {
        // Obtener datos del producto
        const producto = await api.productos.obtenerPorId(id);
        if (!producto) {
            mostrarAlerta('Producto no encontrado', 'danger');
            return;
        }

        // Rellenar formulario con datos actuales
        document.getElementById('nuevoProductoFinca').value = producto.finca.id;
        document.getElementById('nuevoProductoNombre').value = producto.nombre;
        document.getElementById('nuevoProductoVariedad').value = producto.variedad;
        document.getElementById('nuevoProductoPrecio').value = producto.precio;
        document.getElementById('nuevoProductoDisponibilidad').value = producto.disponibilidad;
        document.getElementById('nuevoProductoDescripcion').value = producto.descripcion || '';

        // Cambiar el comportamiento del formulario
        const form = document.getElementById('formAgregarProducto');
        form.onsubmit = async (e) => {
            e.preventDefault();
            await actualizarProducto(id);
        };

        // Cambiar título del modal
        const modalHeader = document.querySelector('#agregarProductoModal .modal-header h3');
        if (modalHeader) modalHeader.textContent = 'Editar Producto';

        // Cerrar modal de productos y abrir modal de edición
        cerrarModal('productosModal');
        abrirModal('agregarProductoModal');
    } catch (error) {
        console.error('Error al cargar producto:', error);
        mostrarAlerta('Error al cargar datos del producto', 'danger');
    }
};

async function actualizarProducto(id) {
    const data = {
        nombre: document.getElementById('nuevoProductoNombre').value,
        variedad: document.getElementById('nuevoProductoVariedad').value,
        precio: parseFloat(document.getElementById('nuevoProductoPrecio').value),
        disponibilidad: parseInt(document.getElementById('nuevoProductoDisponibilidad').value),
        descripcion: document.getElementById('nuevoProductoDescripcion').value
    };

    try {
        await api.productos.actualizar(id, data);
        mostrarAlerta('Producto actualizado exitosamente', 'success');
        cerrarModal('agregarProductoModal');
        
        // Restaurar comportamiento original del formulario
        restaurarFormularioProducto();
        
        // Recargar productos en el modal si estaba abierto
        // (esto requeriría guardar el fincaId, por ahora solo cerramos)
    } catch (error) {
        console.error('Error al actualizar producto:', error);
        mostrarAlerta('Error al actualizar producto: ' + error.message, 'danger');
    }
}

function restaurarFormularioProducto() {
    const form = document.getElementById('formAgregarProducto');
    const modalHeader = document.querySelector('#agregarProductoModal .modal-header h3');
    
    if (modalHeader) modalHeader.textContent = 'Agregar Nuevo Producto';
    form.onsubmit = agregarProducto;
    form.reset();
}

// ===================================
// ELIMINAR PRODUCTO
// ===================================
window.eliminarProducto = async (id) => {
    if (!esAdmin()) {
        mostrarAlerta('Solo los administradores pueden eliminar productos', 'danger');
        return;
    }
    
    if (!confirm('¿Estás seguro de eliminar este producto?')) {
        return;
    }
    
    try {
        await api.productos.eliminar(id);
        mostrarAlerta('Producto eliminado exitosamente', 'success');
        cerrarModal('productosModal');
    } catch (error) {
        console.error('Error al eliminar producto:', error);
        mostrarAlerta('Error al eliminar producto: ' + error.message, 'danger');
    }
};
