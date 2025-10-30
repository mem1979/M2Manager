package sta.gestion.neucentral.modelo;

import java.io.*;
import java.math.*;
import java.time.*;
import java.util.*;

import javax.persistence.*;
import javax.validation.constraints.*;

import org.openxava.annotations.*;
import org.openxava.annotations.File;
import org.openxava.calculators.*;
import org.openxava.jpa.*;

import lombok.*;
import sta.gestion.neucentral.acciones.*;
import sta.gestion.neucentral.auxiliares.*;

@Entity
@Getter @Setter

@View (members=
"FOTOS[foto];"+
"DETALLE[ numero, fecha;" +
"descripcion;" +
"proveedores; codprod;"+
"];"+
"DETALLES [;" +
           "rubro, categoria, und;" +
           "stk, stockReserv, stockmin;" +
           "];"+// Punto y coma significa nueva línea 
           "actualizaCosto, costo, dolar ,costoEnPesos;" +
             
"PASE_Y_LISTA [;" +
           "pase, lista1;" +
           "plista2, lista2;" +
           "];" 
//"FOTOS[foto]"
      //     "PEDIDOS{cantidadPedidos; odc}"
 ) 
               

@Tab ( editors ="List",
properties="foto, numero, descripcion, categoria.nombre, rubro.nombre, costo, lista1, lista2, dolar, stk, proveedores.descripcion"
)


public class Articulos {
	
	@Required
	@DefaultValueCalculator(CurrentLocalDateCalculator.class) // Fecha actual
	LocalDate fecha;
	
	@Id
	@SearchKey
	@ReadOnly(onCreate=true) 
	@SequenceGenerator(name="Articulos_SEQ", sequenceName="SEQ_Articulos", allocationSize=1 )
	@GeneratedValue(strategy=GenerationType.SEQUENCE, generator="Articulos_SEQ")
	@DisplaySize(5) 
	Integer numero;
	
	@Column(length=20)
	String codprod;
	
	@Required
	@Column(length=70)
	String descripcion;
		
	//@ReadOnly
	@DefaultValueCalculator(ZeroBigDecimalCalculator.class)
	@DisplaySize(10)
	BigDecimal stk;
	
	
	@DisplaySize(10)
	@DefaultValueCalculator(ZeroBigDecimalCalculator.class)
	BigDecimal stockReserv;
	
	
	@DisplaySize(6)
	@DefaultValueCalculator(ZeroBigDecimalCalculator.class)
	BigDecimal stockmin;
	
	//@Money 
	@DefaultValueCalculator(ZeroBigDecimalCalculator.class)
	@Required
	BigDecimal costo; 
	
	@Column(columnDefinition="BOOLEAN DEFAULT FALSE")
	@OnChange(AccionArticuloMontoDolarenPesos.class)
	Boolean dolar;
	
	@Label
	@Money
	@Depends("costo, dolar")
	public BigDecimal getCostoEnPesos() throws IOException {
	if(dolar != true ) return BigDecimal.ZERO;
		  Properties properties= new Properties();
		  properties.load(this.getClass().getResourceAsStream("/neucentral.properties"));
		  BigDecimal valor = new BigDecimal(properties.getProperty("valorDolar"));
	return valor = costo == null ? BigDecimal.ZERO : costo.multiply(valor);	  
	}
	
	@Column(columnDefinition="BOOLEAN DEFAULT FALSE")
	Boolean actualizaCosto; 
	
	@Digits(integer=2, fraction=2)
	@DefaultValueCalculator
    (
        value=org.openxava.calculators.BigDecimalCalculator.class,
        properties={ @PropertyValue(name="value", value="1.0") }
        )
	BigDecimal pase;
		
	@Digits(integer=2, fraction=2)
	@DefaultValueCalculator(ZeroBigDecimalCalculator.class)
	BigDecimal plista2;
	
	@Money @ReadOnly
	@Depends("costo, pase")
	@Calculation( "costo * pase")
	BigDecimal lista1;
	
	@Money @ReadOnly
	@Depends("lista1, plista2, costo")
	@Calculation( "(lista1 * plista2)/100 + lista1")
	BigDecimal lista2;
	
	@LabelFormat(LabelFormatType.NO_LABEL)
	@File(acceptFileTypes="image/*", maxFileSizeInKb=300)
	@Column(length=32)
	private String foto;
	  	
	  // Solo RUBROS  (enGastos = false) → R**
	  @NoCreate
	  @NoModify
	  @ManyToOne(optional = false)
	  @DescriptionsList(
	    descriptionProperties = "nombre",
	    order = "${codigo} asc",
	    condition = "${enGastos} = false"     // filtra Rubros R
	    // alternativa por prefijo: condition = "${codigo} like 'R__'"
	  )
	  private Rubros rubro;

	  // Solo CATEGORÍAS  (enGastos = false) del rubro elegido
	  @ManyToOne(optional = false)
	  @DescriptionsList(
	    descriptionProperties = "nombre",
	    depends = "rubro",
	    order = "${codigo} asc",
	    condition = "${enGastos} = false and ${rubro.id} = ?" // Categorías C del rubro seleccionado
	    // alternativa por prefijo: "... and ${codigo} like 'C__'"
	  )
	 private Categorias categoria;
		
	public enum Unidades { M2, ML, UND, Horas };
	@Column(length=5)
	@Enumerated(EnumType.STRING)
	@Required
	Unidades und;
		
	@ManyToOne(fetch=FetchType.LAZY)
	@DescriptionsList(descriptionProperties="descripcion", order="${numero} asc")
	@Required
	Proveedores proveedores;

  @EditOnly
	@Transient 
	@EditAction("Proveedores.EditarODC") //
	@OneToMany(mappedBy="articulos")
	@Condition(
				"${tipoDoc} = 'PEDIDO DE COMPRA' AND "+
				"${detalle.articulos.numero} = ${this.numero}" 
				) 
	@CollectionView("comprasProveedores")
	@ListProperties("detalle.articulos.numero, numero, fecha")
	public Collection<Compras> odc;
	
	public BigDecimal getCantidadPedidos() { 
		Query query = XPersistence.getManager() 
		.createQuery("select sum(d.cantidadStock) from Compras c inner join c.detalle d inner join d.articulos a where "
		        	+ "a.numero = :numero AND"
	        		+ " c.tipoDoc = :tipo"); 
				query.setParameter("numero", numero);
				query.setParameter("tipo", "PEDIDO DE COMPRA");
		       		        
		 BigDecimal total = (BigDecimal) query.getSingleResult();
		 return total == null ? BigDecimal.ZERO : total;
	    	} 	 
	
	
}	
