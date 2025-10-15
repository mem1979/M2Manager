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

@Entity
@Getter @Setter

////////////////////////////Vista Nuevo ///////////////////////////////////
@View (members="categoriaCompra;"+
		  "numero,fecha, tipoDoc , aprobado;" +
		  "proveedores;" +
	      "detalle;"+
		  "porcentajeDTO, cdto, subtotalDto, porcentajeIVA, iva, subtotalIva, ajuste, importeTotal;" +
		  "notas{notas}")

@View (name="conPagos",
	   members= "DETALLE{categoriaCompra, numero,fecha, tipoDoc, proveedores; detalle; porcentajeDTO, cdto, subtotalDto, porcentajeIVA, iva, subtotalIva, ajuste, importeTotal; notas };" 
			   +"PAGOS {importeTotalCompra, calculaCobroTotal, calculaSaldo; movimientoCaja}")
			   
			  
		 
@View (name="Pagada",
	   members= " DETALLE{categoriaCompra, numero,fecha, tipoDoc; proveedores; detalle; porcentajeDTO, cdto, subtotalDto, porcentajeIVA, iva, subtotalIva, ajuste, importeTotal; notas };" 
		   +	" PAGOS {importeTotalCompra, calculaCobroTotal, calculaSaldo; movimientoCaja}")
		   

@View (name="simple",
members= "proveedores, tipoDoc, numero, fecha, categoriaCompra ")

@View (name="comprasProveedores",
members="numero,fecha, tipoDoc , aprobado;" +
		  "proveedores;" +
	      "detalle;"+
		  "porcentajeDTO, cdto, subtotalDto, porcentajeIVA, iva, subtotalIva, ajuste, importeTotal ;" +
		  "notas{notas}")



@Tab (editors ="List",
properties="tipoDoc, categoriaCompra, numero, fecha, proveedores.nombre, importeTotal+, movimientoCaja.Saldo+ ",
defaultOrder="${fecha} desc, ${numero} desc ",
rowStyles={ @RowStyle(style="propio", property="tipoDoc", value="PEDIDO DE COMPRA"),
			@RowStyle(style="depositado", property="tipoDoc", value="ODC/PAGADA"),
			@RowStyle(style="cartera", property="tipoDoc", value="ODC/ADELANTO")
			 }
	)

public class Compras extends Identifiable {
	
	
	public enum CategoriaCompra {ARTICULOS, INSUMOS, MANTENIMIENTO, REPUESTOS, SERVICIOS};
	@ReadOnly(forViews="conPagos, Pagada")
		@Column(length=16, nullable=true)
		@Enumerated(EnumType.STRING)
		@Required
		@LabelFormat(LabelFormatType.SMALL)	
	CategoriaCompra categoriaCompra;
	
	@ReadOnly
	@DefaultValueCalculator(
			 value=org.openxava.calculators.StringCalculator.class,
			 properties={ @PropertyValue(name="string", value="PEDIDO DE COMPRA") }
				)
	@LabelFormat(LabelFormatType.SMALL)
	@Column(length=20)
	String tipoDoc;	
		
	@Required
	@DisplaySize(10) 
	@ReadOnly(forViews="conPagos, Pagada")
	@LabelFormat(LabelFormatType.SMALL)
	@DefaultValueCalculator(CurrentLocalDateCalculator.class) // Fecha actual
	LocalDate fecha;
		
	@ReadOnly
	@SearchKey
	@LabelFormat(LabelFormatType.SMALL)
	@Column(length=8)
	Integer numero; 


	@ReadOnly(forViews="conPagos, Pagada")
	@Column(columnDefinition="BOOLEAN DEFAULT FALSE")
	@LabelStyle("bold-label")
	@OnChange(AccionComprasAprobadoVerBotones.class)
	Boolean aprobado;

	@ReadOnly(forViews="Pagada")
	@TextArea
	String notas;
	
	@ReadOnly(forViews="conPagos, Pagada")
	@ManyToOne(fetch=FetchType.LAZY, optional=false)
	@LabelFormat(LabelFormatType.SMALL)
	@DescriptionsList(descriptionProperties="descripcion", order="${numero} asc")
	@Required
	Proveedores proveedores;
	
////////////////////////////////////////////////// DETALLES COMPRAS /////////////////////////
	
	@ReadOnly(forViews="Pagada")
	@ElementCollection
	@ListsProperties({
	@ListProperties("articulos.numero, detalle, costoPorUnidad, cantidad, ancho, importeCompra+" ),
	@ListProperties(forViews="Pagada",value= "articulos.numero,detalle, costoPorUnidad, cantidad, ancho, importeCompra+, compraRecibida"),
	@ListProperties(forViews="conPagos",value= "articulos.numero,detalle, costoPorUnidad, cantidad, ancho, importeCompra+, compraRecibida")
	})
	Collection<Detalle> detalle;
	
/*	
	
 @ReadOnly
	@ViewAction("")
	@ListProperties("articulos.numero, detalle, cantidadStock, articulos.und" )
	public Collection<Detalle> getArticulosTotales(){ //Colleccion Calculada
	if(detalle == null || numero == null) return null;	 // Si no hay detalles y la Compra no tiene numero devuelve Nulo
	 ArrayList<Detalle> articulosStock = new ArrayList<>();
		for(Detalle unArticulo: detalle){
		  Optional<Detalle> articuloEnArticulos = articulosStock.stream().filter(p -> p.getArticulos().getNumero().equals(unArticulo.getArticulos().getNumero())).findAny();
	         unArticulo.setCantidadStock(unArticulo.getCantidad().multiply(unArticulo.getAncho()));  
		  if (articuloEnArticulos.isEmpty()) {
		       articulosStock.add(unArticulo);
		  }else {
				  Detalle existingProduct = articuloEnArticulos.get();
				  existingProduct.setCantidadStock(existingProduct.getCantidadStock().add(unArticulo.getCantidadStock()));
			  	}
		}return articulosStock;
	 }	
	*/
//////////////////////////////////////////////////campos calculados IVA y DTO Cliente  ////////////////////////////////////////////////////////	
	
	@ReadOnly(forViews="Pagada")
	@LabelFormat(LabelFormatType.SMALL)
	@DisplaySize(6)
	@DefaultValueCalculator(
	value=CalculadorDtoProveedor.class, // Esta clase calcula el valor inicial
	properties=@PropertyValue(
				name="numeroProveedor", // ....La propiedad numeroProveedor del calculador...
				from="proveedores.numero") // ... se llena con el valor de Provvedores numero de la entidad
	)
	@Digits(integer=2, fraction=2) 
	BigDecimal porcentajeDTO; 
	
	
	@ReadOnly(forViews="conPagos, Pagada")
	@DefaultValueCalculator(
	value=CalculadorIvaProveedor.class, // Esta clase calcula el valor inicial
	properties=@PropertyValue(
				name="numeroProveedor", // ....La propiedad numeroProveedor del calculador...
				from="proveedores.numero") // ... se llena con el valor de Provvedores numero de la entidad
	)
	@Digits(integer=4, fraction=2) 
	@LabelFormat(LabelFormatType.SMALL)
	@DisplaySize(5)
	BigDecimal porcentajeIVA;
	
	//////////////////////////////////////////////////campos calculados descuento/subtotal - IVA - Importe Total  /////////////////////////////
	
	
	@ReadOnly
	@Money
	@Calculation("sum(detalle.importeCompra) * porcentajeDTO / 100")
	@LabelFormat(LabelFormatType.SMALL)
	@DisplaySize(9)
	BigDecimal cdto;
	
	@ReadOnly
	@Money
	@LabelStyle("italic-label")
	@LabelFormat(LabelFormatType.SMALL)
	@Calculation("sum(detalle.importeCompra) - cdto")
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
	public BigDecimal getImporteTotalCompra() {
	return this.importeTotal = this.importeTotal == null ? BigDecimal.ZERO : this.importeTotal;
	}

	@PrePersist // Ejecutado justo antes de grabar el objeto por primera vez
	private void calcularNumero() {
	Query query = XPersistence.getManager().createQuery(
	"select max(numero) from " + getClass().getSimpleName());
	Integer ultimoNumero = (Integer) query.getSingleResult();
	this.numero = ultimoNumero == null ? 1 : ultimoNumero + 1;
	      }

	public static Compras findByNumber(int numero) throws NoResultException { 			
		Query query = XPersistence.getManager().createQuery("from Compras where numero = :numero"); 
		query.setParameter("numero", numero); 
		return (Compras) query.getSingleResult();
		}


	@ReadOnly
	@ReferenceView(value="TotalesPagos")
	@OneToOne(cascade = CascadeType.ALL)
	@JoinColumn(name = "movimientoCaja_id") //, referencedColumnName = "id")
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
			return movimientoCaja.getCalculaCobroTotal();
	}

	@ReadOnly
	@Money
	@LabelStyle("bold-label")
	@DisplaySize(12)
	@Depends("importeTotal, movimientoCaja.cobroCaja")
	public BigDecimal getCalculaSaldo() {
		if(movimientoCaja == null)
			return BigDecimal.ZERO;
		else
			return movimientoCaja.getCalculaCobroTotal().subtract(importeTotal);
	}

	//------------------------------- Metodo // Crear un Nuevo movimiento de Caja -----------------------

				public void registrarPagos() throws Exception { 
				if(movimientoCaja != null) return ; // Si ya tiene un movimiento de caja no se ejecuta el metodo
				  MovimientoCaja movimientoCaja = new MovimientoCaja(); 
				   movimientoCaja.setId(this.getId()); 
		           movimientoCaja.setFecha(LocalDate.now());
		           movimientoCaja.setTipo("Registro_de_Pago");
		           movimientoCaja.setNumeroClienteProveedor(proveedores.getNumero());
		           movimientoCaja.setLimiteCtaCte(proveedores.getLmtctacte());
		           movimientoCaja.setTipoDePago(proveedores.getTipov().toString());
		           movimientoCaja.setTotalCompraVenta(importeTotal);
		           movimientoCaja.setDiasVto(proveedores.getPlazoCtaCte());
		           movimientoCaja.setCobroCaja(BigDecimal.ZERO);
			       movimientoCaja.setSaldo(BigDecimal.ZERO);
		    	   XPersistence.getManager().persist(movimientoCaja); 
		           this.movimientoCaja = movimientoCaja; 
		           }
				
				//------------------------------- Metodo //Ingresar Stock en articulos -----------------------	
				
				
				public void ingresaArticulos() throws Exception { 
				
				if(detalle == null || this.numero == null) return;	 // Si no hay detalles y la Compra no tiene numero no se ejecuta
					for(Detalle unArticulo: detalle){
					if(unArticulo.getArticulos()== null)return;
					if(unArticulo.getCompraRecibida() != true) return;
					   unArticulo.setCantidadStock(unArticulo.getCantidad().multiply(unArticulo.getAncho())); 
					   Articulos articulo =  XPersistence.getManager().find(Articulos.class, unArticulo.getArticulos().getNumero());
					   articulo.setStk(unArticulo.cantidadStock.add(articulo.getStk()));
						if(articulo.getActualizaCosto() != false) 
							 articulo.setCosto(unArticulo.getCostoPorUnidad());} 
							}
	}

