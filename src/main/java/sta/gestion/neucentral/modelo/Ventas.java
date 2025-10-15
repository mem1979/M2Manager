package sta.gestion.neucentral.modelo;

import java.math.*;
import java.time.*;
import java.util.*;

import javax.persistence.*;
import javax.validation.constraints.*;

import org.openxava.annotations.*;
import org.openxava.calculators.*;
import org.openxava.jpa.*;
import org.openxava.model.*;

import lombok.*;
import sta.gestion.neucentral.acciones.*;
import sta.gestion.neucentral.calculadores.*;

//////////////////////////// Vistas ///////////////////////////////////

@View (members="numero,fecha, tipoDoc , aprobado;" +
			  "clientes;" +
		      "detalle;"+
			  "porcentajeDTO, cdto, subtotalDto, porcentajeIVA, iva, subtotalIva, ajuste, importeTotal ;" +
			  "notas{notas}")

@View (name="conCobros",
	   members= " DETALLE{numero,fecha, tipoDoc, clientes; detalle; porcentajeDTO, cdto, subtotalDto, porcentajeIVA, iva, subtotalIva, ajuste, importeTotal; notas };" 
			  +	" COBROS {importeTotalFactura, calculaCobroTotal, calculaSaldo; movimientoCaja};"
			  + " ODT {}")
			 
@View (name="cobrada",
	   members= " DETALLE{numero,fecha, tipoDoc; clientes; detalle; porcentajeDTO, cdto, subtotalDto, porcentajeIVA, iva, subtotalIva, ajuste, importeTotal; notas };" 
			  +	" COBROS {importeTotalFactura, calculaCobroTotal, calculaSaldo; movimientoCaja};"
			  + " ODT {}")
		
@View (name="simple",
	   members= "numero, fecha, tipoDoc, clientes")

@View (name="ventasCliente",
members="numero,fecha, tipoDoc , aprobado;" +
		  "clientes;" +
	      "detalle;"+
		  "porcentajeDTO, cdto, subtotalDto, porcentajeIVA, iva, subtotalIva, ajuste, importeTotal;" +
		  "notas{notas}")


////////////////////////////Vistas ///////////////////////////////////

@Tab (editors ="List",
properties="tipoDoc, numero, fecha, clientes.nombre, importeTotal, movimientoCaja.cobroCaja, movimientoCaja.saldo ",
defaultOrder="${fecha} desc, ${numero} desc ",
rowStyles={ @RowStyle(style="propio", property="tipoDoc", value="PRESUPUESTO"),
			  @RowStyle(style="depositado", property="tipoDoc", value="PR/COBRADO"),
			  @RowStyle(style="cartera", property="tipoDoc", value="PR/ADELANTO")
			 }
	)


@Entity
@Getter @Setter

public class Ventas extends Identifiable {
	
	
@ReadOnly
@DefaultValueCalculator(
		 value=org.openxava.calculators.StringCalculator.class,
		 properties={ @PropertyValue(name="string", value="PRESUPUESTO") }
			)
@LabelFormat(LabelFormatType.SMALL)
@Column(length=20)
String tipoDoc;	
	
@Required
@DisplaySize(10) 
@ReadOnly(forViews="conCobros, cobrada")
@LabelFormat(LabelFormatType.SMALL)
@DefaultValueCalculator(CurrentLocalDateCalculator.class) // Fecha actual
LocalDate fecha;
	
@ReadOnly
@SearchKey
@LabelFormat(LabelFormatType.SMALL)
@Column(length=8)
Integer numero; 


@ReadOnly(forViews="conCobros, cobrada")
@Column(columnDefinition="BOOLEAN DEFAULT FALSE")
@LabelStyle("bold-label")
@OnChange(AccionVentasAprobadoVerBotones.class)
Boolean aprobado;

@ReadOnly(forViews="cobrada")
@TextArea
String notas;
	
	
	@LabelFormat(LabelFormatType.SMALL)
	@ReadOnly(forViews="conCobros, cobrada")
	@ReferenceView(value="nuevo") 
	@ManyToOne(fetch=FetchType.LAZY, optional=false)
	@DescriptionsList(descriptionProperties="descripcion", order="${numero} asc")
	@DescriptionsList(forViews="ventasCliente", descriptionProperties="this.numero")
	@Required
	Clientes clientes;
	
	@ReadOnly(forViews="cobrada")
	@ElementCollection
	@ListsProperties({
	@ListProperties("articulos.numero, detalle, subCat, usos, lista, precioPorUnidad, cantidad, ancho, importeVenta+" ),
	@ListProperties(forViews="cobrada",value= "articulos.numero, detalle, subCat,usos, lista, precioPorUnidad, cantidad, ancho, importeVenta+")
	})
	Collection<Detalle> detalle;
	
		
//////////////////////////////////////////////////campos calculados IVA y DTO Cliente  ////////////////////////////////////////////////////////	

@ReadOnly(forViews="cobrada")
@DisplaySize(6)
@DefaultValueCalculator(
value=CalculadorDtoCliente.class, // Esta clase calcula el valor inicial
properties=@PropertyValue(
name="numeroCliente", // La propiedad numeroCliente del calculador...
from="clientes.id") // ... se llena con el valor de cliente.cnumero de la entidad
)
@Digits(integer=2, fraction=2)
@LabelFormat(LabelFormatType.SMALL)
BigDecimal porcentajeDTO; 


@ReadOnly(forViews="conCobros, cobrada")
@DefaultValueCalculator(
value=CalculadorIvaCliente.class, // Esta clase calcula el valor inicial
properties=@PropertyValue(
name="numeroCliente", // La propiedad numeroCliente del calculador...
from="clientes.id") // ... se llena con el valor de cliente.cnumero de la entidad
)
@Digits(integer=2, fraction=2)
@LabelFormat(LabelFormatType.SMALL)
@DisplaySize(5)
BigDecimal porcentajeIVA;

//////////////////////////////////////////////////campos calculados descuento/subtotal - IVA - Importe Total  /////////////////////////////


@ReadOnly
@Money
@Calculation("sum(detalle.importeVenta) * porcentajeDTO / 100")
@LabelFormat(LabelFormatType.SMALL)
@DisplaySize(9)
BigDecimal cdto;

@ReadOnly
@Money
@LabelStyle("italic-label")
@LabelFormat(LabelFormatType.SMALL)
@Calculation("sum(detalle.importeVenta) - cdto")
@DisplaySize(9)
BigDecimal subtotalDto;

@ReadOnly
@Money
@LabelStyle(value="normal-label")
@LabelFormat(LabelFormatType.SMALL)
@Calculation("subtotalDto * porcentajeIVA / 100")
@DisplaySize(9)
BigDecimal iva;

@ReadOnly
@Money
@LabelStyle(value="bold-label")
@LabelFormat(LabelFormatType.SMALL)
@Calculation("subtotalDto + iva")
@DisplaySize(9)
BigDecimal subtotalIva;

@ReadOnly
@Money
@LabelFormat(LabelFormatType.SMALL)
@DefaultValueCalculator(ZeroBigDecimalCalculator.class)
@DisplaySize(9)
BigDecimal ajuste;

@ReadOnly
@Money
@Calculation("subtotalIva-ajuste") 
@LabelFormat(LabelFormatType.SMALL)
@DisplaySize(12)
BigDecimal importeTotal;


//------------- Detalle Movimiento de Caja ------------------------

@ReadOnly
@Money
@LabelStyle("bold-label")
@DisplaySize(12)
@Depends("importeTotal")
public BigDecimal getImporteTotalFactura() {
return this.importeTotal = this.importeTotal == null ? BigDecimal.ZERO : this.importeTotal;
}


@PrePersist // Ejecutado justo antes de grabar el objeto por primera vez
private void calcularNumero() {
Query query = XPersistence.getManager().createQuery(
"select max(numero) from " + getClass().getSimpleName());
Integer ultimoNumero = (Integer) query.getSingleResult();
this.numero = ultimoNumero == null ? 1 : ultimoNumero + 1;
}


public static Ventas findByNumber(int numero) throws NoResultException { 			
	Query query = XPersistence.getManager().createQuery("from Ventas where numero = :numero"); 
	query.setParameter("numero", numero); 
	return (Ventas) query.getSingleResult();
	}


@ReadOnly
@ReferenceView(value="TotalesCobros")
@OneToOne(cascade = CascadeType.ALL)
@JoinColumn(name = "movimientoCaja_id", referencedColumnName = "id")
public MovimientoCaja movimientoCaja;

@ReadOnly
@Money
@LabelStyle("bold-label")
@DisplaySize(12)
@Depends("movimientoCaja")
public BigDecimal getCalculaCobroTotal() {
	if(movimientoCaja.getCalculaCobroTotal() == BigDecimal.ZERO || movimientoCaja.getCalculaCobroTotal() == null)
		return BigDecimal.ZERO;
	else
		return movimientoCaja.getCalculaCobroTotal();}

@ReadOnly
@Money
@LabelStyle("bold-label")
@DisplaySize(12)
@Depends("importeTotal, movimientoCaja.calculaCobroTotal")
public BigDecimal getCalculaSaldo() {
	if(movimientoCaja == null)
		return BigDecimal.ZERO;
	else
		return movimientoCaja.getCalculaCobroTotal().subtract(importeTotal);
}

//------------------------------- Metodos -----------------------

public void registrarCobro() throws Exception {
		
			if(movimientoCaja != null) return ;
			
			   MovimientoCaja movimientoCaja = new MovimientoCaja(); 
			   
	           movimientoCaja.setId(this.getId()); 
	           movimientoCaja.setFecha(LocalDate.now());
	           movimientoCaja.setTipo("Registro_de_Cobro");
	           movimientoCaja.setNumeroClienteProveedor(clientes.getNumero());
	           movimientoCaja.setLimiteCtaCte(clientes.getLmtctacte());
	           movimientoCaja.setTipoDePago(clientes.getTipov().toString());
	           movimientoCaja.setSaldoCtaCte(clientes.getSaldoPositivoCtaCte());
	           movimientoCaja.setTotalCompraVenta(importeTotal);
	           movimientoCaja.setDiasVto(clientes.getPlazoCtaCte());
	           movimientoCaja.setCobroCaja(BigDecimal.ZERO);
	           movimientoCaja.setSaldo(BigDecimal.ZERO);
	    	         
	           XPersistence.getManager().persist(movimientoCaja);
	           this.movimientoCaja = movimientoCaja;
	           }

//------------------------------- Metodo //Reserva Stock en articulos -----------------------	


public void reservaArticulos() throws Exception { 

if(detalle == null || this.numero == null) return;	 // Si no hay detalles y la Compra no tiene numero no se ejecuta
	for(Detalle unArticulo: detalle){
	//if(unArticulo.getArticulos()== null)return;	
	   Articulos articulo =  XPersistence.getManager().find(Articulos.class, unArticulo.getArticulos().getNumero());
	   unArticulo.setCantidadStock(unArticulo.getCantidad().multiply(unArticulo.getAncho()));
	   articulo.setStockReserv(articulo.getStockReserv().add(unArticulo.cantidadStock));
	   XPersistence.getManager().persist(articulo);
//	   detalle.addAll(((Collection<? extends Detalle>) unArticulo));
	   
	   }
	}
//------------------------------- Metodo //Reserva Stock en articulos -----------------------	


public void eliminarReservaArticulos() throws Exception { 

if(detalle == null || this.numero == null) return;	 // Si no hay detalles y la Compra no tiene numero no se ejecuta
	for(Detalle unArticulo: detalle){
	//if(unArticulo.getArticulos()== null)return;	
	   Articulos articulo =  XPersistence.getManager().find(Articulos.class, unArticulo.getArticulos().getNumero());
	   unArticulo.setCantidadStock(unArticulo.getCantidad().multiply(unArticulo.getAncho()));
	   articulo.setStockReserv(articulo.getStockReserv().subtract(unArticulo.cantidadStock));
	   XPersistence.getManager().persist(articulo);
	   
	   }
	}

}

