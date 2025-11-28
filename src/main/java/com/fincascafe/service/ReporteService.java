package com.fincascafe.service;

import com.fincascafe.repository.CompraRepository;
import com.fincascafe.repository.FincaRepository;
import com.fincascafe.repository.ProductoRepository;
import com.fincascafe.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReporteService {

    @Autowired
    private CompraRepository compraRepository;

    @Autowired
    private FincaRepository fincaRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public Map<String, Object> obtenerEstadisticasGenerales() {
        Map<String, Object> estadisticas = new HashMap<>();

        Long totalFincas = fincaRepository.count();
        Long totalProductos = productoRepository.count();
        Long totalCompras = compraRepository.countAllCompras();
        BigDecimal totalVentas = compraRepository.sumTotalVentas();
        Long totalUsuarios = usuarioRepository.count();

        estadisticas.put("totalFincas", totalFincas);
        estadisticas.put("totalProductos", totalProductos);
        estadisticas.put("totalCompras", totalCompras);
        estadisticas.put("totalVentas", totalVentas != null ? totalVentas : BigDecimal.ZERO);
        estadisticas.put("totalUsuarios", totalUsuarios);

        return estadisticas;
    }

    public List<Map<String, Object>> obtenerVentasPorMunicipio() {
        String query = """
            SELECT m.nombre AS municipio, 
                   COUNT(c.id) AS totalVentas, 
                   SUM(c.total) AS ingresosTotales,
                   SUM(c.cantidad) AS kgVendidos
            FROM municipios m
            LEFT JOIN fincas f ON m.id = f.municipioid
            LEFT JOIN productos p ON f.id = p.fincaid
            LEFT JOIN compras c ON p.id = c.productoid
            GROUP BY m.id, m.nombre
            ORDER BY ingresosTotales DESC
            """;

        return jdbcTemplate.queryForList(query);
    }

    public List<Map<String, Object>> obtenerProductosMasVendidos(int limite) {
        String query = """
            SELECT p.nombre AS producto,
                   f.nombre AS finca,
                   COUNT(c.id) AS cantidadVentas,
                   SUM(c.cantidad) AS totalKgVendidos,
                   SUM(c.total) AS ingresosTotales
            FROM productos p
            LEFT JOIN compras c ON p.id = c.productoid
            LEFT JOIN fincas f ON p.fincaid = f.id
            GROUP BY p.id, p.nombre, f.nombre
            ORDER BY ingresosTotales DESC
            LIMIT ?
            """;

        return jdbcTemplate.queryForList(query, limite);
    }

    public List<Map<String, Object>> obtenerVentasPorFecha(String fechaInicio, String fechaFin) {
        StringBuilder query = new StringBuilder("""
            SELECT c.id,
                   p.nombre AS producto,
                   f.nombre AS finca,
                   c.cantidad,
                   c.preciounitario,
                   c.total,
                   c.clientenombre,
                   c.fecha
            FROM compras c
            JOIN productos p ON c.productoid = p.id
            JOIN fincas f ON p.fincaid = f.id
            """);

        if (fechaInicio != null && fechaFin != null) {
            query.append("WHERE c.fecha BETWEEN ? AND ? ");
            return jdbcTemplate.queryForList(query.toString(), fechaInicio, fechaFin);
        }

        query.append("ORDER BY c.fecha DESC");
        return jdbcTemplate.queryForList(query.toString());
    }

    public Map<String, Object> obtenerReporteFinca(Long fincaId) {
        Map<String, Object> reporte = new HashMap<>();

        // Información de la finca
        String queryFinca = """
            SELECT f.nombre, f.ubicacion, f.contacto, f.capacidadproductiva,
                   m.nombre AS municipio, m.departamento
            FROM fincas f
            JOIN municipios m ON f.municipioid = m.id
            WHERE f.id = ?
            """;
        
        List<Map<String, Object>> infoFinca = jdbcTemplate.queryForList(queryFinca, fincaId);
        if (!infoFinca.isEmpty()) {
            reporte.put("finca", infoFinca.get(0));
        }

        // Productos de la finca
        String queryProductos = """
            SELECT nombre, variedad, precio, disponibilidad
            FROM productos
            WHERE fincaid = ?
            """;
        reporte.put("productos", jdbcTemplate.queryForList(queryProductos, fincaId));

        // Ventas totales de la finca
        String queryVentas = """
            SELECT COUNT(c.id) AS totalVentas,
                   SUM(c.cantidad) AS totalKgVendidos,
                   SUM(c.total) AS ingresosTotales
            FROM compras c
            JOIN productos p ON c.productoid = p.id
            WHERE p.fincaid = ?
            """;
        List<Map<String, Object>> ventasFinca = jdbcTemplate.queryForList(queryVentas, fincaId);
        if (!ventasFinca.isEmpty()) {
            reporte.put("estadisticas", ventasFinca.get(0));
        }

        return reporte;
    }
}
