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
import org.openxava.model.*;

import lombok.*;
import sta.gestion.neucentral.acciones.*;
import sta.gestion.neucentral.anotaciones.*;


@Entity @Getter @Setter

////////////////////////////////////Vistas DETALLES ///////////

@View(	members=
"DATOS_DEL_CLIENTE { numero, fecha;" +
"nombre, rsocial;" +
"DIRECCION[" +
"direccion, codigoPostal; " +
"localidad, prov;" +
"];" +
"DATOS_DE_CONTACTO[" +
"tel, cel; " +
"email; " +
"web; " +
"];" +
"DATOS_DE_FACTURACION[" +
"cuit, iva, piva;" +
"dentrega, trans;" +
"tipov, descuento;"+
"];" +
"notas};" +
"CUENTACORRIENTE{lmtctacte, plazoCtaCte; saldoPositivoCtaCte, saldoDeudorCtaCte, calculaSaldo, tipoSaldo; movimientosCtaCte"+
"};"+

"presupuestos{presupuestos};"+
"ventasSaldo{ventasSaldo};"+
"ventasCobradas{ventasCobradas}"+
" ODT {}"
)

@View(name="nuevo",
members=
"DATOS_DEL_CLIENTE { numero, fecha;" +
"nombre, rsocial;" +
"DIRECCION[" +
"direccion, codigoPostal; " +
"localidad, prov;" +
"];" +
"DATOS_DE_CONTACTO[" +
"tel, cel; " +
"email; " +
"web; " +
"];" +
"DATOS_DE_FACTURACION[" +
"cuit, iva, piva;" +
"dentrega, trans;" +
"tipov, descuento;"+
"lmtctacte, plazoCtaCte;"+
"];" +
"notas}")




////////////////////////////////////Vista Lista///////////
@Tab ( editors ="List",
properties="numero, nombre, rsocial, cuit, cel,email, tipoSaldo",
defaultOrder="${numero} asc",
rowStyles={@RowStyle(style="deudor", property="tipoSaldo", value="COBROS PENDIENTES"),
		   @RowStyle(style="negritarojo", property="tipoSaldo", value="ATENCION: EL SALDO DEUDOR DEL CLIENTE ES SUPERIOR AL LIMITE")}
	)

public class Clientes extends Identifiable {

@ReadOnly
@SearchKey
@Column(length=8)
int numero;   

@Required
@DefaultValueCalculator(CurrentLocalDateCalculator.class) // Fecha actual
LocalDate fecha;

@Required @SearchKey
@Column(length=30) 
@Capitalizar
String nombre;

@Required 
@SearchKey
@Mayuscula
@Column(length=30)
@DefaultValueCalculator(
value=org.openxava.calculators.StringCalculator.class,
properties={ @PropertyValue(name="string", value="Consumidor Final")}
)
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

enum IVA { CONSUMIDOR_FINAL, RESPONSABLE_INSCRIPTO, MONOTRIBUTISTA, EXENTO, RESP_NO_INSCRIPTO, NO_CATEGORIZADO };
@Column(length=25)
@Enumerated(EnumType.STRING)
@Required
IVA iva;

@Digits(integer=2, fraction=2)
@DefaultValueCalculator
(
value=org.openxava.calculators.BigDecimalCalculator.class,
properties={ @PropertyValue(name="value", value="21.0") }      
)
BigDecimal piva;


public enum Tipov { CTACTE, EFECTIVO};
@Column(length=10)
@Enumerated(EnumType.STRING)
@Required
@OnChange(AccionCondicionTipoCobro.class)
Tipov tipov;

@Digits(integer=2, fraction=2)
@DefaultValueCalculator(ZeroBigDecimalCalculator.class)
BigDecimal descuento;


/////////////////////////////// CTA.CTE. //////////////////////////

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
		.createQuery("select sum(case when (mc.saldo < 0) then (mc.saldo) end )"+
		"from Ventas v inner join v.movimientoCaja mc where mc.numeroClienteProveedor = :numero AND "+
		"mc.tipo = :tipo AND "+
		"v.tipoDoc = :tipoDoc"); 
		querySaldo.setParameter("numero", numero);
		querySaldo.setParameter("tipo", "Registro_de_Cobro");
		querySaldo.setParameter("tipoDoc", "PR/ADELANTO");
		BigDecimal totalSaldo = (BigDecimal) querySaldo.getSingleResult(); 
		return totalSaldo == null ? BigDecimal.ZERO : totalSaldo;}
		return BigDecimal.ZERO;}


@ReadOnly
@Money 
@LabelStyle("italic-label")
public BigDecimal getSaldoPositivoCtaCte() {
	if("CTACTE".equals(tipov.toString())){
		Query querySaldo = XPersistence.getManager()
		.createQuery("select sum(case when (saldoCtaCte > 0) then (saldoCtaCte) end )"+
		"from MovimientoCaja mc where mc.numeroClienteProveedor = :numero AND "+
		"mc.tipo = :tipo AND "+
		"mc.tipoCtaCte = :ingreso"); 
		querySaldo.setParameter("numero", numero);
		querySaldo.setParameter("tipo", "Registro_de_Cobro");
		querySaldo.setParameter("ingreso", "INGRESO");
		BigDecimal totalSaldo = (BigDecimal) querySaldo.getSingleResult(); 
		return totalSaldo == null ? BigDecimal.ZERO : totalSaldo;}
		return BigDecimal.ZERO;}


@ReadOnly
@ViewAction("")
@Transient 
@RowStyle(style="fondoVerde", property="tipoCtaCte", value="INGRESO")
@RowStyle(style="fondorojo", property="tipoCtaCte", value="EGRESO")
@OrderBy("ventas.fecha desc")
@Condition(
			"${numeroClienteProveedor} = ${this.numero}  AND  "+
			"${tipo} = 'Registro_de_Cobro' AND "+ 
			"${tipoCtaCte} = 'INGRESO' OR ${tipoCtaCte} = 'EGRESO'"
			) 
@ListProperties("tipoCtaCte, ventas.fecha, ventas.numero, totalCompraVenta, cobroCaja, saldoCtaCte")
Collection<MovimientoCaja> movimientosCtaCte;

/*public BigDecimal getSaldoPositivoCtaCte() {
	BigDecimal total  = BigDecimal.ZERO;     
	if(movimientosCtaCte == null) return  BigDecimal.ZERO;
	 for (MovimientoCaja  saldoCtaCte: movimientosCtaCte){          
		total = total.add(saldoCtaCte.getSaldoCtaCte());
    	  }
   	return total;
	}*/
		



@ReadOnly
@Money 
@LabelStyle("italic-label")
@Depends("ventasCobradas, ventasSaldo")
public BigDecimal getCalculaSaldo() {
	if(getSaldoPositivoCtaCte() == null || getSaldoDeudorCtaCte() == null) return BigDecimal.ZERO;
	return getSaldoPositivoCtaCte().add(getSaldoDeudorCtaCte());}


@Label
@LabelStyle("italic-label")
@Depends("ventasCobradas, ventasSaldo")
public String getTipoSaldo() {
	if(getCalculaSaldo().signum() == 0 ) return "";
	else if(getCalculaSaldo().signum() > 0 ) return "SALDO A FAVOR DEL CLIENTE";
	else if (getCalculaSaldo().signum() == -1 &&  getCalculaSaldo().abs().compareTo(getLmtctacte()) < 0)return "COBROS PENDIENTES";
	else return "ATENCION: EL SALDO DEUDOR DEL CLIENTE ES SUPERIOR AL LIMITE";}

////////////////////////////////////////////////////////////////

@DefaultValueCalculator
( value=IntegerCalculator.class,
properties={ @PropertyValue(name="value", value="15") }
)
@Column(length=2, nullable=true)
int plazoCtaCte;

@Column(length=50)
String dentrega;

enum Transporte { PROPIO, A_CARGO, OTRO };
@Column(length=7, nullable=true)
@Enumerated(EnumType.STRING)
Transporte trans;

@TextArea
String notas;


///////////////////// campo calculado que concatena propiedades y texto para la lista de clientes ////////

@DisplaySize(25) 
public String getDescripcion() {
return "Nº"+getNumero() + "  -  " + getNombre() + " / " + getRsocial();
}

public String getDirecionFactura() {
return getDireccion()+ " - " +getLocalidad();
}

/////////////////// relaciones BD ////////////////////////////////////////

@EditOnly
@Transient 
@EditAction("Clientes.EditarPresupuesto")
@OneToMany(mappedBy="clientes")
@RowStyle(style="row-highlight", property="tipoDoc", value="PRESUPUESTO")
@Condition(
				"${tipoDoc} = 'PRESUPUESTO' AND "+
				 "${clientes.numero} = ${this.numero}" 
				) 
//@CollectionView("ventasCliente")
@ListProperties("clientes.numero, tipoDoc, numero, fecha, importeTotal+,")
Collection<Ventas> presupuestos;

@ReadOnly
@Transient 
@Condition(
			"${tipoDoc} = 'PR/COBRADO'  AND  "+
			"${clientes.numero} = ${this.numero}" 
			) 
@OneToMany(mappedBy="clientes")
@ListProperties("clientes.numero, tipoDoc, numero, fecha, importeTotal+")
Collection<Ventas> ventasCobradas;


@ReadOnly
@Transient 
@ViewAction("Clientes.CobraSaldo")
@RowStyle(style="row-highlight", property="tipoDoc", value="PR/ADELANTO")
@Condition(
		
		"${tipoDoc} = 'PR/ADELANTO'  AND  "+
	    "${clientes.numero} = ${this.numero}" 
		) 
@OneToMany(mappedBy="clientes")
@CollectionView("ventasCliente")
@ListProperties("clientes.numero, tipoDoc, numero, fecha, importeTotal,  movimientoCaja.cobroCaja, movimientoCaja.saldo+")
Collection<Ventas> ventasSaldo;




			





///////////////////////////////Calcula Numeracion
@PrePersist // Ejecutado justo antes de grabar el objeto por primera vez
private void calcularNumero() {
Query query = XPersistence.getManager().createQuery(
"select max(numero) from " + getClass().getSimpleName());
Integer ultimoNumero = (Integer) query.getSingleResult();
this.numero = ultimoNumero == null ? 1 : ultimoNumero + 1;}

}  