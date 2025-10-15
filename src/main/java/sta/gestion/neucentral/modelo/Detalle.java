 package sta.gestion.neucentral.modelo;

import java.math.*;

import javax.persistence.*;
import javax.validation.constraints.*;

import org.openxava.annotations.*;
import org.openxava.calculators.*;

import lombok.*;
import sta.gestion.neucentral.acciones.*;
import sta.gestion.neucentral.auxiliares.*;
import sta.gestion.neucentral.calculadores.*;

@Embeddable
@Getter @Setter

public class Detalle {

	@Column(columnDefinition="BOOLEAN DEFAULT FALSE")
	Boolean odtCheck;
	
	//@Column(columnDefinition="BOOLEAN DEFAULT FALSE")
//	@OnChange(AccionArticuloSumaStock.class)
	Boolean compraRecibida;
	
	@Column(columnDefinition="BOOLEAN DEFAULT FALSE")
//	@OnChange(AccionArticuloSumaStock.class)
	Boolean ingresado;
	
	@Required
	@OnChange(AccionArticuloDetalleAnchocondicion.class)
	@Digits(integer=4, fraction=2)
	BigDecimal cantidad;
 	
	@Digits(integer=4, fraction=2) 
	@DefaultValueCalculator
    	( value=BigDecimalCalculator.class,
          properties={ @PropertyValue(name="value", value="1") }
        )
	BigDecimal ancho;
	
	 ///////////////////////////campo calculado Mts2 ////////////////////////////////////////////////////

	@DefaultValueCalculator(ZeroBigDecimalCalculator.class)
	BigDecimal cantidadStock;
	
    ///////////////////Campo Asigna precio por unidad segun Lista y Moneda del articulo ////////////////////////////////////////////
   
	@DisplaySize(2) 
	@DefaultValueCalculator
    	( value=IntegerCalculator.class,
          properties={ @PropertyValue(name="value", value="1") }
        )
	int lista;
	
	@Money
	@DefaultValueCalculator(
	    	   value=CalculadorPrecioPorUnidad.class, // Esta clase calcula el valor inicial
	    	   properties= { @PropertyValue( name="numeroProducto", from="articulos.numero"),
	    			         @PropertyValue( name="lista")
	    	                })
	@DisplaySize(10)
	BigDecimal precioPorUnidad;
	
	@Money
	@DefaultValueCalculator(
	    	   value=CalculadorCostoPorUnidad.class, // Esta clase calcula el valor inicial
	    	   properties= { @PropertyValue( name="numeroProducto", from="articulos.numero"),
	    			        	    	                })
	@DisplaySize(10)
	BigDecimal costoPorUnidad;
	
	 ///////////////////////////campo calculado Importe////////////////////////////////////////////////////

	@Money
	@Depends("articulos.numero, costoPorUnidad,ancho,cantidad")
	@DisplaySize(10)
	public BigDecimal getImporteCompra() {
		if(costoPorUnidad == null || cantidad == null || ancho == null) return BigDecimal.ZERO;
    	return cantidad.multiply(costoPorUnidad).multiply(ancho);}
	
	@Money
	@Depends("articulos.numero, precioPorUnidad,ancho,cantidad")
	@DisplaySize(10)
	public BigDecimal getImporteVenta() {
		if(precioPorUnidad == null || cantidad == null || ancho == null) return BigDecimal.ZERO;
	return cantidad.multiply(precioPorUnidad).multiply(ancho);}
	
    ///////////////////////////////////////////////////////////////////////////////
  
   @ManyToOne(fetch=FetchType.LAZY) 
   @DescriptionsList
   Usos usos;
    
    @ManyToOne(fetch=FetchType.LAZY) 
    @OnChange(AccionArticuloDetalleAnchocondicion.class)
    @SearchAction("Compras.BuscarArticuloFiltroProveedor")
    @OnChangeSearch(BuscarArticuloProveedorAlCambiar.class)
   // @Required
    Articulos articulos;
    
    
    @Column(length=100)
    @DefaultValueCalculator(
	  value=calculadorDetalleArticulo.class, // Esta clase calcula el valor inicial
	  properties= { @PropertyValue( name="numeroProducto", from="articulos.numero")})
    @DisplaySize(70)
    String detalle;
    
   }