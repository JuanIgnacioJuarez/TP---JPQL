package managers;

import funciones.FuncionApp;
import org.example.*;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import java.rmi.server.ExportException;
import java.sql.SQLOutput;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class MainConsultasJPQL {
    public static Scanner sc = new Scanner(System.in);
    public static void main(String[] args) {
        //REPOSITORIO-> https://github.com/gerardomagni/jpqlquerys.git

        //buscarFacturas();
        //buscarFacturasActivas();
        //buscarFacturasXNroComprobante();
        //buscarFacturasXRangoFechas();
        //buscarFacturaXPtoVentaXNroComprobante();
        //buscarFacturasXCliente();
        //buscarFacturasXCuitCliente();
        //buscarFacturasXArticulo();
        //mostrarMaximoNroFactura();
        //buscarClientesXIds();
        //buscarClientesXRazonSocialParcial();


        //listarClientes(); // Punto 1
        //listarFacturasUltimoMes(); // Punto 2
        //obtenerClienteConMasFacturas(); // Punto 3
        //listarArticulosMasVendidos(); // Punto 4
        //consultarFacturasXClienteXTresMeses(); // Punto 5
        //calcularMontoTotalCliente(); // Punto 6
        //listarArticulosVendidosXFactura(); // Punto 7
        //articuloMasCaroFactura(); // Punto 8
        //facturasGeneradas(); // Punto 9
        //facturasMayoresAUnValor(); // Punto 10
        //facturasXUnArticulo(); // Punto 11
        //articulosXCodigoParcial(); // Punto 12
        //articulosMayoresAVG(); // Punto 13
        //facturasConArticulosMayoresAMil(); // Punto 14
    }

    //Ejercicio 1: Listar todos los clientes
    public static void listarClientes(){
        ClienteManager mCliente = new ClienteManager(true);
        try{
            List<Cliente> clientes = mCliente.getClientes();
            for(Cliente cliente : clientes){
                System.out.println("ID: "+ cliente.getId());
                System.out.println("CUIT: "+ cliente.getCuit());
                System.out.println("RAZON SOCIAL: "+ cliente.getRazonSocial());
            }
        }catch (Exception ex){
            ex.printStackTrace();
        }finally {
            mCliente.cerrarEntityManager();
        }
    }

    //Ejercicio 2: Listar todas las facturas generadas en el último mes
    public static void listarFacturasUltimoMes(){
        FacturaManager mFactura = new FacturaManager(true);
        try {
            LocalDate fechaActual = LocalDate.now();
            LocalDate fechaInicio = FuncionApp.restarMes(fechaActual,1);
            List<Factura> facturas = mFactura.buscarFacturasXRangoFechas(fechaInicio, fechaActual);
            mostrarFacturas(facturas);
        }catch (Exception ex){
            ex.printStackTrace();
        }finally {
            mFactura.cerrarEntityManager();
        }
    }

    //Ejercicio 3: Obtener el cliente que ha generado más facturas
    public static void obtenerClienteConMasFacturas(){
        ClienteManager mCliente = new ClienteManager(true);
        try {
            Cliente cliente = mCliente.getClienteConMasFacturas();
            System.out.println("El cliente con mas facturas generadas es: " + cliente.getRazonSocial() + ", Cuit: " + cliente.getCuit());
        }catch (Exception ex){
            ex.printStackTrace();
        }finally {
            mCliente.cerrarEntityManager();
        }
    }

    //Ejercicio 4: Listar los artículos más vendidos.
    public static void listarArticulosMasVendidos(){
        FacturaManager mFactura = new FacturaManager(true);
        try {
            List<Articulo> articulos = mFactura.getArticulosMasVendidos();
            System.out.println("Los 3 artículos mas vendidos son: ");
            for (Articulo a : articulos) {
                System.out.println(a.getDenominacion());
            }
        }catch(Exception ex){
            ex.printStackTrace();
        }finally {
            mFactura.cerrarEntityManager();
        }
    }

    //Ejercicio 5: Consultar las facturas emitidas en los 3 últimos meses de un cliente específico
    public static void consultarFacturasXClienteXTresMeses(){
        FacturaManager mFactura = new FacturaManager(true);
        try{
            LocalDate fechaActual = LocalDate.now();
            LocalDate fechaInicio = FuncionApp.restarMes(fechaActual,3);
            System.out.println("Ingrese el cuit del Cliente:");
            String cuitCliente = sc.nextLine();
            List<Factura>facturas = mFactura.getFacturasXClienteXTresMeses(fechaInicio,fechaActual, cuitCliente);
            mostrarFacturas(facturas);
        }catch(Exception ex){
            ex.printStackTrace();
        }finally {
            mFactura.cerrarEntityManager();
        }
    }

    // Ejercicio 6: Calcular el monto total facturado por un cliente.
    public static void calcularMontoTotalCliente(){
        ClienteManager mCliente = new ClienteManager(true);
        try{
            String cuitCliente = FuncionApp.generateRandomCUIT();
            Double totalFacturasCliente = mCliente.getMontoTotalXCliente(cuitCliente);
            System.out.println("El monto total de facturas del cuit '"+cuitCliente+"' es: $"+totalFacturasCliente);
        }catch(Exception ex){
            ex.printStackTrace();
        }finally {
            mCliente.cerrarEntityManager();
        }
    }

    // Ejercicio 7: Listar los Artículos vendidos en una factura
    public static void listarArticulosVendidosXFactura(){
        FacturaManager mFactura = new FacturaManager(true);
        try{
            System.out.println("Ingrese el ID de la factura: ");
            Long idFactura = sc.nextLong();
            List<Articulo> articulosXIdFactura = mFactura.getArticulosXFactura(idFactura);
            for(Articulo a : articulosXIdFactura){
                System.out.println("Código: "+a.getCodigo());
                System.out.println("Denominación: "+a.getDenominacion());
                System.out.println("------------ ------------");
            }
        }catch (Exception ex){
            ex.printStackTrace();
        }finally {
            mFactura.cerrarEntityManager();
        }
    }

    // Ejercicio 8: Obtener el Artículo más caro vendido en una factura.
    public static void articuloMasCaroFactura(){
        FacturaManager mFactura = new FacturaManager(true);
        try{
            System.out.println("Ingrese el ID de la factura a investigar");
            Long idFactura = sc.nextLong();
            Factura facturaInvestigar = mFactura.buscarFacturaXID(idFactura);
            Articulo articuloMasCaro = facturaInvestigar.buscarArticuloMasCaro();
            System.out.println("El articulo mas caro de la factura ID:" + idFactura + " es el articulo:");
            System.out.println(articuloMasCaro);
        }catch (Exception ex){
            ex.printStackTrace();
        }finally {
            mFactura.cerrarEntityManager();
        }
    }

    // Ejercicio 9: Contar la cantidad total de facturas generadas en el sistema.
    public static void facturasGeneradas(){
        FacturaManager mFactura = new FacturaManager(true);
        try{
            int cantidadFacturas = mFactura.getCantidadFacturas();
            System.out.println("La cantidad de facturas generadas es de: " + cantidadFacturas + " facturas.");
        }catch (Exception ex){
            ex.printStackTrace();
        }finally {
            mFactura.cerrarEntityManager();
        }
    }

    // Ejercicio 10: Listar las facturas cuyo total es mayor a un valor determinado.
    public static void facturasMayoresAUnValor(){
        FacturaManager mFactura = new FacturaManager(true);
        try{
            System.out.println("Ingrese el valor: ");
            double valorMin = sc.nextInt();
            List<Factura> facturas = mFactura.getFacturasMayoresAUnValor(valorMin);
            System.out.println("Las facturas con total mayor a " + valorMin + " son:");
            mostrarFacturas(facturas);
        }catch (Exception ex){
            ex.printStackTrace();
        }finally {
            mFactura.cerrarEntityManager();
        }
    }

    // Ejercicio 11: Consultar las facturas que contienen un Artículo específico, filtrando por el nombre del artículo.
    public static void facturasXUnArticulo(){
        FacturaManager mFactura = new FacturaManager(true);
        try{
            System.out.println("Ingrese el nombre del articulo que desea buscar en las factuas: ");
            String nombreArticulo = sc.nextLine();
            List<Factura> facturas = mFactura.getFacturasXArticulo(nombreArticulo);
            mostrarFacturas(facturas);
        }catch (Exception ex){
            ex.printStackTrace();
        }finally {
            mFactura.cerrarEntityManager();
        }
    }

    // Ejercicio 12: Listar los Artículos filtrando por código parcial.
    public static void articulosXCodigoParcial(){
        FacturaManager mFactura = new FacturaManager(true);
        try{
            System.out.println("Ingrese el codigo parcial: ");
            String codigoParcial = sc.nextLine();
            List<Articulo> articulos = mFactura.getArticulosXCodigoParcial(codigoParcial);
            System.out.println("Los articulos encontrados con el codigo parcial " + codigoParcial + " son: " );
            mostrarArticulos(articulos);
        }catch (Exception ex){
            ex.printStackTrace();
        }finally {
            mFactura.cerrarEntityManager();
        }
    }

    // Ejercicio 13: Listar todos los Artículos cuyo precio sea mayor que el promedio de los precios de todos los Artículos.
    public static void articulosMayoresAVG(){
        FacturaManager mFactura = new FacturaManager(true);
        try{
            double promedio = mFactura.getAvgArticulos();
            List<Articulo> articulos = mFactura.getArticulosMayoresAVG(promedio);
            System.out.println("Los artículos que tienen un precio mayor al promedio (" + promedio + ") son: ");
            mostrarArticulos(articulos);
        }catch (Exception ex){
            ex.printStackTrace();
        }finally {
            mFactura.cerrarEntityManager();
        }
    }

    // Ejercicio 14: Explique y ejemplifique la cláusula EXISTS aplicando la misma en el modelo aplicado en el presente trabajo practico.
    // Devuelve una lista de facturas que tienen en sus detalles al menos un artículo con precio de venta > 1000
    public static void facturasConArticulosMayoresAMil(){
        FacturaManager mFactura = new FacturaManager(true);
        try {
            List<Factura> facturas = mFactura.getFacturasConArticulosMayoresAMil();
            System.out.println("Las facturas que poseen al menos un artículo con valor mayor a 1000 son: ");
            mostrarFacturas(facturas);
        } catch (Exception ex) {
            ex.printStackTrace();
        }finally {
            mFactura.cerrarEntityManager();
        }
    }

    public static void buscarFacturas(){
        FacturaManager mFactura = new FacturaManager(true);
        try {
            List<Factura> facturas = mFactura.getFacturas();
            mostrarFacturas(facturas);
        } catch (Exception ex) {
            ex.printStackTrace();
        }finally {
            mFactura.cerrarEntityManager();
        }
    }

    public static void buscarFacturasActivas(){
        FacturaManager mFactura = new FacturaManager(true);
        try {
            List<Factura> facturas = mFactura.getFacturasActivas();
            mostrarFacturas(facturas);
        } catch (Exception ex) {
            ex.printStackTrace();
        }finally {
            mFactura.cerrarEntityManager();
        }
    }

    public static void buscarFacturasXNroComprobante(){
        FacturaManager mFactura = new FacturaManager(true);
        try {
            List<Factura> facturas = mFactura.getFacturasXNroComprobante(796910l);
            mostrarFacturas(facturas);
        } catch (Exception ex) {
            ex.printStackTrace();
        }finally {
            mFactura.cerrarEntityManager();
        }
    }

    public static void buscarFacturasXRangoFechas(){
        FacturaManager mFactura = new FacturaManager(true);
        try {
            LocalDate fechaActual = LocalDate.now();
            LocalDate fechaInicio = FuncionApp.restarSeisMeses(fechaActual);
            List<Factura> facturas = mFactura.buscarFacturasXRangoFechas(fechaInicio, fechaActual);
            mostrarFacturas(facturas);
        } catch (Exception ex) {
            ex.printStackTrace();
        }finally {
            mFactura.cerrarEntityManager();
        }
    }

    public static void buscarFacturaXPtoVentaXNroComprobante(){
        FacturaManager mFactura = new FacturaManager(true);
        try {
            Factura factura = mFactura.getFacturaXPtoVentaXNroComprobante(2024, 796910l);
            mostrarFactura(factura);
        } catch (Exception ex) {
            ex.printStackTrace();
        }finally {
            mFactura.cerrarEntityManager();
        }
    }

    public static void buscarFacturasXCliente(){
        FacturaManager mFactura = new FacturaManager(true);
        try {
            List<Factura> facturas = mFactura.getFacturasXCliente(7l);
            mostrarFacturas(facturas);
        } catch (Exception ex) {
            ex.printStackTrace();
        }finally {
            mFactura.cerrarEntityManager();
        }
    }

    public static void buscarFacturasXCuitCliente(){
        FacturaManager mFactura = new FacturaManager(true);
        try {
            List<Factura> facturas = mFactura.getFacturasXCuitCliente("27236068981");
            mostrarFacturas(facturas);
        } catch (Exception ex) {
            ex.printStackTrace();
        }finally {
            mFactura.cerrarEntityManager();
        }
    }

    public static void buscarFacturasXArticulo(){
        FacturaManager mFactura = new FacturaManager(true);
        try {
            List<Factura> facturas = mFactura.getFacturasXArticulo(6l);
            mostrarFacturas(facturas);
        } catch (Exception ex) {
            ex.printStackTrace();
        }finally {
            mFactura.cerrarEntityManager();
        }
    }

    public static void mostrarMaximoNroFactura(){
        FacturaManager mFactura = new FacturaManager(true);
        try {
            Long nroCompMax = mFactura.getMaxNroComprobanteFactura();
            System.out.println("N° " + nroCompMax);
        } catch (Exception ex) {
            ex.printStackTrace();
        }finally {
            mFactura.cerrarEntityManager();
        }
    }

    public static void buscarClientesXIds(){
        ClienteManager mCliente = new ClienteManager(true);
        try {
            List<Long> idsClientes = new ArrayList<>();
            idsClientes.add(1l);
            idsClientes.add(2l);
            List<Cliente> clientes = mCliente.getClientesXIds(idsClientes);
            for(Cliente cli : clientes){
                System.out.println("Id: " + cli.getId());
                System.out.println("CUIT: " + cli.getCuit());
                System.out.println("Razon Social: " + cli.getRazonSocial());
                System.out.println("-----------------");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }finally {
            mCliente.cerrarEntityManager();
        }
    }


    public static void buscarClientesXRazonSocialParcial(){
        ClienteManager mCliente = new ClienteManager(true);
        try {
            List<Long> idsClientes = new ArrayList<>();
            idsClientes.add(1l);
            idsClientes.add(2l);
            List<Cliente> clientes = mCliente.getClientesXRazonSocialParcialmente("Lui");
            for(Cliente cli : clientes){
                System.out.println("Id: " + cli.getId());
                System.out.println("CUIT: " + cli.getCuit());
                System.out.println("Razon Social: " + cli.getRazonSocial());
                System.out.println("-----------------");
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }finally {
            mCliente.cerrarEntityManager();
        }
    }

    public static void mostrarFactura(Factura factura){
        List<Factura> facturas = new ArrayList<>();
        facturas.add(factura);
        mostrarFacturas(facturas);
    }

    public static void mostrarFacturas(List<Factura> facturas){
        for(Factura fact : facturas){
            System.out.println("N° Comp: " + fact.getStrProVentaNroComprobante());
            System.out.println("Fecha: " + FuncionApp.formatLocalDateToString(fact.getFechaComprobante()));
            System.out.println("CUIT Cliente: " + FuncionApp.formatCuitConGuiones(fact.getCliente().getCuit()));
            System.out.println("Cliente: " + fact.getCliente().getRazonSocial() + " ("+fact.getCliente().getId() + ")");
            System.out.println("------Articulos------");
            for(FacturaDetalle detalle : fact.getDetallesFactura()){
                System.out.println(detalle.getArticulo().getDenominacion() + ", " + detalle.getCantidad() + " unidades, $" + FuncionApp.getFormatMilDecimal(detalle.getSubTotal(), 2));
            }
            System.out.println("Total: $" + FuncionApp.getFormatMilDecimal(fact.getTotal(),2));
            System.out.println("*************************");
        }
    }

    public static void mostrarArticulos(List<Articulo> articulos){
        for(Articulo art : articulos){
            System.out.println("Codigo: " + art.getCodigo());
            System.out.println("Denominacion: " + art.getDenominacion());
            System.out.println("Precio venta: " + art.getPrecioVenta());
            System.out.println("Unidad medida: " + art.getUnidadMedida());
        }
    }
}
