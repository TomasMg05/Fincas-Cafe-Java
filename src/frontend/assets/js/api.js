// Configuración de API
const API_BASE_URL = 'http://localhost:8080/api';

// Utilidad para manejar el token
const tokenManager = {
    get: () => localStorage.getItem('token'),
    set: (token) => localStorage.setItem('token', token),
    remove: () => localStorage.removeItem('token'),
    getUsuario: () => JSON.parse(localStorage.getItem('usuario') || '{}'),
    setUsuario: (usuario) => localStorage.setItem('usuario', JSON.stringify(usuario))
};

// Clase API principal
class API {
    constructor() {
        this.baseUrl = API_BASE_URL;
    }

    async fetch(endpoint, options = {}) {
        const token = tokenManager.get();
        const headers = {
            'Content-Type': 'application/json',
            ...options.headers
        };

        if (token) {
            headers['Authorization'] = `Bearer ${token}`;
        }

        try {
            const response = await fetch(`${this.baseUrl}${endpoint}`, {
                ...options,
                headers
            });

            if (!response.ok) {
                const error = await response.json().catch(() => ({}));
                throw new Error(error.error || error.mensaje || `Error ${response.status}`);
            }

            return await response.json();
        } catch (error) {
            console.error('API Error:', error);
            throw error;
        }
    }

    // ===== AUTH =====
    auth = {
        login: async (email, password) => {
            const data = await this.fetch('/auth/login', {
                method: 'POST',
                body: JSON.stringify({ email, password })
            });
            tokenManager.set(data.token);
            tokenManager.setUsuario({
                id: data.id,
                nombreCompleto: data.nombreCompleto,
                email: data.email,
                tipoUsuario: data.tipoUsuario
            });
            return data;
        },

        registro: async (userData) => {
            const data = await this.fetch('/auth/registro', {
                method: 'POST',
                body: JSON.stringify(userData)
            });
            tokenManager.set(data.token);
            tokenManager.setUsuario(data.usuario);
            return data;
        },

        logout: () => {
            tokenManager.remove();
            localStorage.removeItem('usuario');
        },

        isAuthenticated: () => !!tokenManager.get(),

        getUsuarioActual: () => tokenManager.getUsuario()
    };

    // ===== MUNICIPIOS =====
    municipios = {
        obtenerTodos: () => this.fetch('/municipios'),
        obtenerPorId: (id) => this.fetch(`/municipios/${id}`),
        crear: (data) => this.fetch('/municipios', {
            method: 'POST',
            body: JSON.stringify(data)
        }),
        actualizar: (id, data) => this.fetch(`/municipios/${id}`, {
            method: 'PUT',
            body: JSON.stringify(data)
        }),
        eliminar: (id) => this.fetch(`/municipios/${id}`, {
            method: 'DELETE'
        })
    };

    // ===== FINCAS =====
    fincas = {
        obtenerTodas: () => this.fetch('/fincas'),
        obtenerPorId: (id) => this.fetch(`/fincas/${id}`),
        obtenerPorMunicipio: (municipioId) => this.fetch(`/fincas/municipio/${municipioId}`),
        obtenerMisFincas: () => this.fetch('/fincas/mis-fincas'),
        crear: (data, municipioId) => this.fetch(`/fincas?municipioId=${municipioId}`, {
            method: 'POST',
            body: JSON.stringify(data)
        }),
        actualizar: (id, data, municipioId) => this.fetch(`/fincas/${id}?municipioId=${municipioId}`, {
            method: 'PUT',
            body: JSON.stringify(data)
        }),
        eliminar: (id) => this.fetch(`/fincas/${id}`, {
            method: 'DELETE'
        })
    };

    // ===== PRODUCTOS =====
    productos = {
        obtenerTodos: () => this.fetch('/productos'),
        obtenerPorId: (id) => this.fetch(`/productos/${id}`),
        obtenerPorFinca: (fincaId) => this.fetch(`/productos/finca/${fincaId}`),
        obtenerDisponibles: () => this.fetch('/productos/disponibles'),
        crear: (data, fincaId) => this.fetch(`/productos?fincaId=${fincaId}`, {
            method: 'POST',
            body: JSON.stringify(data)
        }),
        actualizar: (id, data) => this.fetch(`/productos/${id}`, {
            method: 'PUT',
            body: JSON.stringify(data)
        }),
        eliminar: (id) => this.fetch(`/productos/${id}`, {
            method: 'DELETE'
        })
    };

    // ===== COMPRAS =====
    compras = {
        obtenerTodas: () => this.fetch('/compras'),
        obtenerMisCompras: () => this.fetch('/compras/mis-compras'),
        crear: (data) => this.fetch('/compras', {
            method: 'POST',
            body: JSON.stringify(data)
        })
    };

    // ===== REPORTES =====
    reportes = {
        estadisticas: () => this.fetch('/reportes/estadisticas'),
        ventasPorMunicipio: () => this.fetch('/reportes/ventas-por-municipio'),
        productosMasVendidos: (limite = 10) => this.fetch(`/reportes/productos-mas-vendidos?limite=${limite}`),
        ventasPorFecha: (fechaInicio, fechaFin) => {
            let url = '/reportes/ventas-por-fecha';
            if (fechaInicio && fechaFin) {
                url += `?fechaInicio=${fechaInicio}&fechaFin=${fechaFin}`;
            }
            return this.fetch(url);
        },
        reporteFinca: (fincaId) => this.fetch(`/reportes/reporte-finca/${fincaId}`)
    };
}

export const api = new API();
export { tokenManager };
