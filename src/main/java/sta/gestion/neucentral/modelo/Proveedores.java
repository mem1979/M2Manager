package sta.gestion.neucentral.modelo;

import java.math.*;
import java.time.*;
import java.util.*;

import javax.persistence.*;
import javax.validation.constraints.*;
import javax.validation.constraints.Email;

import org.hibernate.validator.constraints.*;
import org.openxava.annotations.*;
import org.openxava.calculators.*;
import org.openxava.jpa.*;

import lombok.*;
import sta.gestion.neucentral.acciones.*;
import sta.gestion.neucentral.anotaciones.*;

@Entity
@Getter @Setter

///////////////////////////////////Vistas DETALLES ///////////

@View(members=
"DATOS_DEL_PROVEEDOR {numero, fecha;" +
"nombre, rsocial;" +
"DIRECCION[" +
"direccion, codigoPostal; " +
"localidad, prov;" +
"];" +
"DATOS_DE_CONTACTO[" +
"tel,cel; " +
"email; " +
"web; " +
"];" +
"DATOS_DE_FACTURACION[" +
"cuit, iva, piva;" +
"tipov, descuento;"+
"];" +
"notas};"+
"articulos{articulos};"+
"CUENTACORRIENTE{lmtctacte, plazoCtaCte; calculaSaldo, tipoSaldo;"+
"};"+
"odc{odc};"+
"odcAdelantos{odcAdelantos};"+
"odcPagas{odcPagas}"
)

@View(name="nuevo",
members=
"DATOS_DEL_PROVEEDOR {numero, fecha;" +
"nombre, rsocial;" +
"DIRECCION[" +
"direccion, codigoPostal; " +
"localidad, prov;" +
"];" +
"DATOS_DE_CONTACTO[" +
"tel,cel; " +
"email; " +
"web; " +
"];" +
"DATOS_DE_FACTURACION[" +
"cuit, iva, piva;" +
"tipov, descuento;"+
"lmtctacte, plazoCtaCte;"+
"];" +
"notas}")

@View(name="Simple",
members="numero, nombre, rsocial" ) 


//////////////////////////////////// Vista Lista //////////////////////
@Tab ( editors ="List",
properties="numero, nombre, rsocial, cuit, cel, email, tipoSaldo",
defaultOrder="${numero} asc",
rowStyles={@RowStyle(style="deudor", property="tipoSaldo", value="PAGOS PENDIENTES")}
	)

public class Proveedores   {

	@Id
	@SearchKey
	@ReadOnly(onCreate=true) 
	@SequenceGenerator(name="Articulos_SEQ", sequenceName="SEQ_Articulos", allocationSize=1 )
	@GeneratedValue(strategy=GenerationType.SEQUENCE, generator="Articulos_SEQ")
	int numero;

@DefaultValueCalculator(CurrentLocalDateCalculator.class) // Fecha actual
@Required
LocalDate fecha;

@SearchKey
@Required
@Column(length=30)
@Capitalizar
String nombre;

@SearchKey
@Required
@Column(length=30)
@Mayuscula
String rsocial;


///////////////////// Datos de Contacto /////////////////////
@Email  
String email;

@Mask ("0000-0000")
String tel;

@Mask("000000-0000")
String cel;

@URL
String web;

///////////////////// Datos de Direccion /////////////////////

@Column(length = 30) 
String direccion;

@Column(length = 5)
int codigoPostal;

@Column(length = 20)
String localidad;

enum Provincia { BUENOS_AIRES, CAPITAL_FEDERAL, CATAMARCA, CHACO, CHUBUT, CORDOBA, CORRIENTES, ENTRE_RIOS, FORMOSA, JUJUY, LA_PAMPA, LA_RIOJA, MENDOZA, MISIONES, NEUQUEN, RIO_NEGRO, SALTA, SAN_JUAN, SAN_LUIS, SANTA_CRUZ, SANTA_FE, SANTIAGO_DEL_ESTERO, TIERRA_DEL_FUEGO, TUCUMAN };
@Column(length=20)
@Enumerated(EnumType.STRING)
@Required
Provincia prov;

///////////////////// condicion de venta /////////////////////

@Mask("00-00000000-0")
String cuit;

enum IVA { CONSUMIDOR_FINAL, RESPONSABLE_INSCRIPTO, MONOTRIBUTISTA, EXENTO, RESP_NO_INSCRIPTO, NO_CATEGORIZADO};
@Column(length=25)
@Enumerated(EnumType.STRING)
@Required
IVA iva;

@Digits(integer=2, fraction=2)
@DefaultValueCalculator
(
value=org.openxava.calculators.BigDecimalCalculator.class,
properties={ @PropertyValue(name="value", value="21.00") }      
)
BigDecimal piva;

public enum Tipov {CTACTE, EFECTIVO};
@Column(length=10)
@Enumerated(EnumType.STRING)
@Required
@OnChange(AccionCondicionTipoCobro.class)
Tipov tipov;

///////////////////////////// CTA.CTE.//////////////////////////
@Money
@DefaultValueCalculator(ZeroBigDecimalCalculator.class)
@LabelStyle("bold-label")
BigDecimal lmtctacte;


@ReadOnly
@Money 
@LabelStyle("italic-label")
public BigDecimal getSaldoDeudorCtaCte() {
if("CTACTE".equals(tipov.toString())){
	Query querySaldo = XPersistence.getManager()
	.createQuery("select sum(case when (saldo < 0) then (saldo) end ) from MovimientoCaja mc where mc.numeroClienteProveedor = :numero AND mc.tipo = :tipo"); 
	querySaldo.setParameter("numero", numero);
	querySaldo.setParameter("tipo", "Registro_de_Pago");
	BigDecimal totalSaldo = (BigDecimal) querySaldo.getSingleResult(); 
return totalSaldo == null ? BigDecimal.ZERO : totalSaldo;}
return BigDecimal.ZERO;
}

@ReadOnly
@Money 
@LabelStyle("italic-label")
public BigDecimal getSaldoPositivoCtaCte() {
if("CTACTE".equals(tipov.toString())){
	Query querySaldo = XPersistence.getManager()
	.createQuery("select sum(case when (saldo > 0) then (saldo) end ) from MovimientoCaja mc where mc.numeroClienteProveedor = :numero AND mc.tipo = :tipo"); 
	querySaldo.setParameter("numero", numero);
	querySaldo.setParameter("tipo", "Registro_de_Pago");
	BigDecimal totalSaldo = (BigDecimal) querySaldo.getSingleResult(); 
return totalSaldo == null ? BigDecimal.ZERO : totalSaldo;}
return BigDecimal.ZERO;
}

@ReadOnly
@Money 
@LabelStyle("italic-label")
@Depends("ventasCobradas, ventasSaldo")
public BigDecimal getCalculaSaldo() {
if(getSaldoPositivoCtaCte() == null || getSaldoDeudorCtaCte() == null) return BigDecimal.ZERO;
return getSaldoPositivoCtaCte().add(getSaldoDeudorCtaCte()) ;
}



@Label
@Depends("ventasCobradas, ventasSaldo")
public String getTipoSaldo() {
if(getCalculaSaldo().signum() == 0 ) return "";
else if(getCalculaSaldo().signum() > 0 ) return "SALDO A FAVOR (DEUDA DEL PROVEEDOR)";
else if (getCalculaSaldo().signum() == -1 &&  getCalculaSaldo().abs().compareTo(getLmtctacte()) < 0) return "PAGOS PENDIENTES";
else return " ATENCION: EL SALDO DEUDOR CON EL PROVEEDOR ES SUPERIOR AL LIMITE POR:  $"+ getLmtctacte().subtract(getCalculaSaldo().abs())  ;
}

@DefaultValueCalculator
( value=IntegerCalculator.class,
properties={ @PropertyValue(name="value", value="15") }
)
@Column(length=2, nullable=true)
int plazoCtaCte;

@Digits(integer=2, fraction=2)
@DefaultValueCalculator
(
value=org.openxava.calculators.BigDecimalCalculator.class,
properties={ @PropertyValue(name="value", value="00.00") }      
)
BigDecimal	descuento;

@TextArea
String notas;

////////////////////////////Articulos DB ////////////////////////////

@EditOnly
@ListProperties ("foto, numero, descripcion, categoria, costo, lista1, lista2, dolar, stk")
@OneToMany(mappedBy="proveedores", cascade=CascadeType.ALL, fetch=FetchType.LAZY)
Collection<Articulos> articulos; 


/////////////////// relaciones BD ////////////////////////////////////////

@EditOnly
@Transient 
@EditAction("Proveedores.EditarODC") //
@OneToMany(mappedBy="proveedores")
@Condition(
			"${tipoDoc} = 'PEDIDO DE COMPRA' AND "+
			"${proveedores.numero} = ${this.numero}" 
			) 
@CollectionView("comprasProveedores")
@ListProperties("proveedores.numero, tipoDoc, numero, fecha, importeTotal+,")
Collection<Compras> odc;

@ReadOnly
@Transient 
@ViewAction("Proveedores.PagoSaldo")
@Condition(
			"${tipoDoc} = 'ODC/ADELANTO'  AND  "+
			"${proveedores.numero} = ${this.numero}" 
			) 
@OneToMany(mappedBy="proveedores")
@ListProperties("proveedores.numero, tipoDoc, numero, fecha, importeTotal+,  movimientoCaja.cobroCaja+, movimientoCaja.saldo+")
Collection<Compras> odcAdelantos;

@ReadOnly
@Transient 
@Condition(
			"${tipoDoc} = 'ODC/PAGADA'  AND  "+
			"${proveedores.numero} = ${this.numero}" 
			) 
@OneToMany(mappedBy="proveedores")
@CollectionView("Pagada")
@ListProperties("proveedores.numero, tipoDoc, numero, fecha, importeTotal,  movimientoCaja.cobroCaja, movimientoCaja.saldo+")
Collection<Compras> odcPagas;


public String getDescripcion() {
return "Nº" + getNumero() + "  -  " + getNombre() + " / " + getRsocial();
}


 

}
