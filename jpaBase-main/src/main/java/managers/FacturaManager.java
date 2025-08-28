package managers;

import org.example.Articulo;
import org.example.Factura;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import javax.persistence.Query;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FacturaManager {
    EntityManagerFactory emf = null;
    EntityManager em = null;

    public FacturaManager(boolean anularShowSQL) {
        Map<String, Object> properties = new HashMap<>();
        if(anularShowSQL){
            // Desactivar el show_sql (si está activado en el persistence.xml o configuración por defecto)
            properties.put("hibernate.show_sql", "false");
        }else{
            properties.put("hibernate.show_sql", "true");
        }
        emf = Persistence.createEntityManagerFactory("example-unit", properties);
        em = emf.createEntityManager();

    }

    public List<Articulo> getArticulosXFactura(Long idFactura){
        String jpql = "SELECT df.articulo FROM Factura f JOIN f.detallesFactura df WHERE f.id = :idFactura";
        Query query = em.createQuery(jpql);
        query.setParameter("idFactura", idFactura);
        List<Articulo>articulos = query.getResultList();
        return articulos;
    }

    public List<Factura> getFacturasXClienteXTresMeses(LocalDate fechaInicio, LocalDate fechaActual, String cuitCliente){
        String jpql = "FROM Factura WHERE fechaComprobante >= :fechaInicio AND fechaComprobante <= :fechaActual AND cliente.cuit = :cuitCliente";
        Query query = em.createQuery(jpql);
        query.setParameter("fechaInicio", fechaInicio);
        query.setParameter("fechaActual", fechaActual);
        query.setParameter("cuitCliente", cuitCliente);
        List<Factura>facturas = query.getResultList();
        return facturas;
    }

    public List<Articulo> getArticulosMasVendidos(){
        String jpql="SELECT a FROM Articulo a JOIN a.FacturaDetalle f GROUP BY a ORDER BY SUM(f.cantidad)";
        Query query = em.createQuery(jpql);
        query.setMaxResults(3);
        List<Articulo> articulos = query.getResultList();
        return articulos;
    }

    public List<Factura> getFacturas(){
        String jpql = "FROM Factura";
        Query query = em.createQuery(jpql);

        List<Factura> facturas = query.getResultList();
        return facturas;
    }

    public List<Factura> getFacturasActivas(){
        //si quiero buscar distintos de NULL uso -> IS NOT NULL
        String jpql = "FROM Factura WHERE fechaBaja IS NULL ORDER BY fechaComprobante DESC";
        Query query = em.createQuery(jpql);

        List<Factura> facturas = query.getResultList();
        return facturas;
    }

    public List<Factura> getFacturasXNroComprobante(Long nroComprobante){
        String jpql = "FROM Factura WHERE nroComprobante = :nroComprobante";
        Query query = em.createQuery(jpql);
        query.setParameter("nroComprobante", nroComprobante);

        List<Factura> facturas = query.getResultList();
        return facturas;
    }

    public List<Factura> buscarFacturasXRangoFechas(LocalDate fechaInicio, LocalDate fechaFin){
        String jpql = "FROM Factura WHERE fechaComprobante >= :fechaInicio AND fechaComprobante <= :fechaFin";
        Query query = em.createQuery(jpql);
        query.setParameter("fechaInicio", fechaInicio);
        query.setParameter("fechaFin", fechaFin);

        List<Factura> facturas = query.getResultList();
        return facturas;
    }

    public Factura getFacturaXPtoVentaXNroComprobante(Integer puntoVenta, Long nroComprobante){
        String jpql = "FROM Factura WHERE puntoVenta = :puntoVenta AND nroComprobante = :nroComprobante";
        Query query = em.createQuery(jpql);
        query.setMaxResults(1);
        query.setParameter("puntoVenta", puntoVenta);
        query.setParameter("nroComprobante", nroComprobante);

        Factura factura = (Factura) query.getSingleResult();
        return factura;
    }

    public List<Factura> getFacturasXCliente(Long idCliente){
        String jpql = "FROM Factura WHERE cliente.id = :idCliente";
        Query query = em.createQuery(jpql);
        query.setParameter("idCliente", idCliente);

        List<Factura> facturas = query.getResultList();
        return facturas;
    }

    public List<Factura> getFacturasXCuitCliente(String cuitCliente){
        String jpql = "FROM Factura WHERE cliente.cuit = :cuitCliente";
        Query query = em.createQuery(jpql);
        query.setParameter("cuitCliente", cuitCliente);

        List<Factura> facturas = query.getResultList();
        return facturas;
    }

    public List<Factura> getFacturasXArticulo(Long idArticulo){ //INNER JOIN, LEFT JOIN, LEFT OUTER JOIN, etc
        StringBuilder jpql = new StringBuilder("SELECT fact FROM Factura AS fact LEFT OUTER JOIN fact.detallesFactura AS detalle");
        jpql.append(" WHERE detalle.id = :idArticulo");
        Query query = em.createQuery(jpql.toString());
        query.setParameter("idArticulo", idArticulo);

        List<Factura> facturas = query.getResultList();
        return facturas;
    }

    public List<Factura> getFacturasXArticulo(String nombreArticulo){
        StringBuilder jpql = new StringBuilder("SELECT fact FROM Factura AS fact LEFT OUTER JOIN fact.detallesFactura AS detalle");
        jpql.append(" WHERE detalle.articulo.denominacion LIKE :nombreArticulo");
        Query query = em.createQuery(jpql.toString());
        query.setParameter("nombreArticulo", nombreArticulo);

        List<Factura> facturas = query.getResultList();
        return facturas;
    }

    public Long getMaxNroComprobanteFactura(){ //MAX, MIN, COUNT, AVG, SUM
        StringBuilder jpql = new StringBuilder("SELECT MAX(nroComprobante) FROM Factura WHERE fechaBaja IS NULL");
        Query query = em.createQuery(jpql.toString());

        Long maxNroFactura = (Long) query.getSingleResult();
        return maxNroFactura;
    }

    public Factura buscarFacturaXID(Long idFactura){
        StringBuilder jpql = new StringBuilder("FROM Factura WHERE id = :idFactura");
        Query query = em.createQuery(jpql.toString());
        query.setParameter("idFactura", idFactura);

        Factura facturaEncontrada = (Factura) query.getSingleResult();
        return facturaEncontrada;
    }

    public int getCantidadFacturas(){
        int totalFacturas = 0;
        String jpql = "SELECT COUNT(*) FROM Factura";
        Query query = em.createQuery(jpql);
        totalFacturas = (int) query.getSingleResult();

        return totalFacturas;
    }

    public List<Factura> getFacturasMayoresAUnValor(double valorMin){
        StringBuilder jpql = new StringBuilder("FROM Factura WHERE total >= :valorMin");
        Query query = em.createQuery(jpql.toString());
        query.setParameter("valorMin", valorMin);
        List<Factura> facturas = query.getResultList();

        return facturas;
    }

    public List<Articulo> getArticulosXCodigoParcial(String codigoParcial){
        StringBuilder jpql = new StringBuilder("SELECT DISTINCT a FROM Factura f JOIN f.detallesFactura d JOIN d.articulo a");
        jpql.append(" WHERE a.codigo LIKE %:codigoParcial%");
        Query query = em.createQuery(jpql.toString());
        query.setParameter("codigoParcial", codigoParcial);
        List<Articulo> articulos = query.getResultList();

        return articulos;
    }

    public double getAvgArticulos(){
        String jpql = "SELECT AVG(a.precioVenta) FROM Articulo a";
        Query query = em.createQuery(jpql);
        double promedio = (double) query.getSingleResult();
        return promedio;
    }

    public List<Articulo> getArticulosMayoresAVG(double promedio){
        StringBuilder jpql = new StringBuilder("SELECT DISTINCT a FROM FACTURA f JOIN f.detallesFactura d");
        jpql.append(" JOIN d.articulo a WHERE a.precioVenta > :promedio");
        Query query = em.createQuery(jpql.toString());
        query.setParameter("promedio", promedio);
        List<Articulo> articulos = query.getResultList();
        return articulos;
    }

    public List<Factura> getFacturasConArticulosMayoresAMil(){
        String jpql = "FROM Factura f WHERE EXISTS (SELECT d FROM f.detallesFactura d WHERE d.articulo.precioVenta > 1000)";
        // La sentencia EXISTS se usa para una subconsulta, lo que hace es devolver un booleano de la subconsulta,
        // en este caso, si existe un detalle que posea un artículo con precio de venta mayor a 1000, devuelve True
        // y en caso contrario False, lo que derivaría en decidir decidir si selecciona factura y la agrega a la lista.
        Query query = em.createQuery(jpql);
        List<Factura> facturas = query.getResultList();
        return facturas;
    }

    public void cerrarEntityManager(){
        em.close();
        emf.close();
    }
}
