package sta.gestion.neucentral.modelo;

import java.math.*;
import java.time.*;
import java.util.*;

import javax.persistence.*;

import org.openxava.annotations.*;
import org.openxava.calculators.*;

import lombok.*;

//view Defoul y pagos CtaCte
@View( 	members="tipoDePago;"+
		"fecha;"+
		"totalCompraVenta;"+
		"calculaCobroTotal;"+
		"calculaSaldo, MovimientoCaja.Ajuste/Redondeo de CAJA(), fechaVencimientoCalculada;"+
		" COBROS [" +
		"efectivo{efectivo;"
		+ " dolar};"+
		"tarjetasTransferencias{tarjetas;transferencias};"+
		"chequesPagos{chequesPagos};"+
        "ctacte{tipoCtaCte; limiteCtaCte, saldoCtaCte};" +
         "]")


@View( 	name="cobroCtaCte",
		members="tipoDePago;"+
		"fecha;"+
		"totalCompraVenta;"+
		"calculaCobroTotal;"+
		"calculaSaldo, MovimientoCaja.Ajuste/Redondeo de CAJA(), fechaVencimientoCalculada;"+
		" COBROS [" +
		"efectivo{efectivo;"
		+ " dolar};"+
		"tarjetasTransferencias{tarjetas; transferencias};"+
		"chequesCobros{chequesCobros};"+
		"ctacte{tipoCtaCte; limiteCtaCte, saldoCtaCte};" +
         "]")

		@View( 	name="anulaCheque",
		members="tipoDePago;"+
		"fecha;"+
		"totalCompraVenta;"+
		"calculaCobroTotal;"+
		"calculaSaldo, fechaVencimientoCalculada;"+
		" COBROS [" +
			"chequesCobros{chequesCobros};"+
		 "]")


		@View(  name="sinCtaCte",
		members="tipoDePago;"+
		"fecha;"+
		"totalCompraVenta;"+
		"calculaCobroTotal;"+
		"calculaSaldo, MovimientoCaja.Ajuste/Redondeo de CAJA(), fechaVencimientoCalculada;"+
		" COBROS [" +
		"EFECTIVO{efectivo;"
		+ " dolar};"+
		"tarjetasTransferencias{tarjetas;transferencias};"+
         "]")

@View(  name="soloLectura",
		members="fecha;"+
		"totalCompraVenta, calculaCobroTotal;"+
		"efectivo;"+
		"dolar;"+
        "tarjetas;"+
        "transferencias;"+
		"chequesCobros")

@View( name="TotalesCobros",
		members=  " fecha;"
				+ " calculaTotalEfectivo;"
				+ " calculaTotalDolarPesos, calculaTotalDolar ;"
				+ " calculaTotalTarjetas;"
				+ " calculaTotalTransferencias;"
				+ " calculaTotalCheques"
				) 
@View( name="TotalesPagos",
members=  " fecha;"
		+ " calculaTotalEfectivo;"
		+ " calculaTotalDolarPesos, calculaTotalDolar ;"
		+ " calculaTotalTarjetas;"
		+ " calculaTotalTransferencias;"
		+ " calculaTotalChequesPagos"
		) 

@View( name="cheques",
members= "ventas;"+
"compras")

@View( name="chequesCobros",
members= "ventas")

@View( name="chequesPagos",
members= "compras")

@View( name="CtaCte",
members= "compras;"+
		 "ventas")

		
@Tab ( editors ="List, Calendar",
	   properties="tipo, fecha, totalCompraVenta, cobroCaja+, saldo")

@Entity
@Getter @Setter

 public class MovimientoCaja {


	@Id
	String id;
    	
    String tipo;
    	
    @ReadOnly
   	@DefaultValueCalculator(CurrentLocalDateCalculator.class) // Fecha actual
	LocalDate fecha;
    
////////////////////////////////////////////Cheques Recibidos Cobro//////////////////////////////////	
   
    
    @AddAction("")
    @ViewAction("")
    @RemoveAction("")
    @RemoveSelectedAction("")    
   	@CollectionView("Cheques")
	@ListProperties("fecha, bancoNombre, numeroCheque, monto[movimientoCajaCobro.calculaTotalCheques],condicion")
	@OneToMany(mappedBy = "movimientoCajaCobro",cascade={CascadeType.MERGE}, orphanRemoval=true, fetch=FetchType.LAZY)
	private Collection <McajaCheques> chequesCobros ;
       	
    public BigDecimal getCalculaTotalCheques(){
  	  BigDecimal chks = BigDecimal.ZERO;
  	  if(chequesCobros == null) return  BigDecimal.ZERO;
      	for (McajaCheques  monto: chequesCobros){
            if (!"ANULADO".equalsIgnoreCase(monto.getCondicion().toString()))
              	chks = chks.add(monto.monto);
              }
      	return chks; }
    
////////////////////////////////////////////Cheques Entregados Pagos//////////////////////////////////

    @EditAction("McajaCheques.QuitarChequePago")
    @AddAction("McajaCheques.SeleccionarChequesEnCartera")
    @NewAction("McajaCheques.ChequePropio")
    @RemoveAction("")
    @RemoveSelectedAction("")
    @CollectionView("Cheques")
	@ListProperties("fechaVencimiento, bancoNombre, numeroCheque, monto[movimientoCajaPago.calculaTotalChequesPagos],condicion")
    @SearchListCondition(value="${condicion} = 'CARTERA'")
    @OrderBy("fechaVencimiento asc")
	@OneToMany(mappedBy = "movimientoCajaPago", fetch=FetchType.LAZY)
	private Collection <McajaCheques> chequesPagos;
    
      	
    public BigDecimal getCalculaTotalChequesPagos(){
  	  BigDecimal chks = BigDecimal.ZERO;
  	if(chequesPagos == null) return  BigDecimal.ZERO;
      	for (McajaCheques  monto: chequesPagos){
            if ("ENTREGADO".equalsIgnoreCase(monto.getCondicion().toString()) || "PROPIO".equalsIgnoreCase(monto.getCondicion().toString()))
              	chks = chks.add(monto.monto);
              }
      	return chks;    
      }
  
 ///////////////////////////////////////////Targetas///////////////////////////
	
@ElementCollection
@ListProperties("fechaTarjeta, tarjetaNombre, numeroTarjeta, monto[movimientoCaja.calculaTotalTarjetas]")
Collection<McajaTarjetas> tarjetas;


public BigDecimal getCalculaTotalTarjetas(){
BigDecimal tjts  = BigDecimal.ZERO;  
if(tarjetas == null) return  BigDecimal.ZERO;
for (McajaTarjetas  monto: tarjetas) {          
tjts = tjts.add(monto.monto);
}

return tjts ;
}	

///////////////////////////////////////////TRANSFERENCIAS///////////////////////////

@ElementCollection
@ListProperties("fecha, banco, numeroCuenta, monto[movimientoCaja.calculaTotalTransferencias],comprobante")
Collection<McajaTransferencias> transferencias;


public BigDecimal getCalculaTotalTransferencias(){
BigDecimal trans  = BigDecimal.ZERO;  
if(transferencias == null) return  BigDecimal.ZERO;
for (McajaTransferencias  monto: transferencias) {          
	trans = trans.add(monto.monto);
}
return trans ;}
	
////////////////////////////////////////////Efectivo//////////////////////////////////	
	
	@ElementCollection
	@ListProperties("numero, fechaEfectivo, monto[movimientoCaja.calculaTotalEfectivo]")
	Collection<McajaEfectivoPesosDolar> efectivo; 
	
	
	public BigDecimal getCalculaTotalEfectivo() {
	BigDecimal eft  = BigDecimal.ZERO;     
	if(efectivo == null) return  BigDecimal.ZERO;
    for (McajaEfectivoPesosDolar  monto: efectivo) {          
    	eft = eft.add(monto.monto);
    	  }
       	return eft ;
}
		
////////////////////////////////////////////Total pago en Dolar pase a Pesos///////////////////////////
	
	@ElementCollection
	@ListProperties("numero, fechaEfectivo, valorDolar, monto+, totalPesos[movimientoCaja.calculaTotalDolarPesos]")
	Collection<McajaEfectivoPesosDolar> dolar; 
	
	
	public BigDecimal getCalculaTotalDolarPesos() {
		BigDecimal dlr  = BigDecimal.ZERO;     
		if(dolar == null) return  BigDecimal.ZERO;
		for (McajaEfectivoPesosDolar  monto: dolar) {          
	    	dlr = dlr.add(monto.getTotalPesos());
	    	  }
	    	return dlr;
		}
	
	public BigDecimal getCalculaTotalDolar() {
		BigDecimal dlr  = BigDecimal.ZERO; 
		if(dolar == null) return  BigDecimal.ZERO;
		for (McajaEfectivoPesosDolar  monto: dolar) {          
	    	dlr = dlr.add(monto.monto);
	    	  }
	    	return dlr;	}

///////////////////////////////////////// Devuelve el Total u$s + total $ //////////////////
			
   
	@Depends("calculaTotalEfectivo, calculaTotalDolarPesos")
	public BigDecimal getCalculaTotalDolarMasPesos() {
	if(getCalculaTotalDolarPesos() == null && getCalculaTotalEfectivo() == null) return BigDecimal.ZERO;
	return getCalculaTotalDolarPesos().add(getCalculaTotalEfectivo());}


//////////////////////////////////////////////Referencia de Venta///////////////////////////

	@ReadOnly
	@AsEmbedded(forViews="simple")
	@ReferenceView(value="simple") 
	@OneToOne(mappedBy = "movimientoCaja", cascade=CascadeType.ALL, fetch=FetchType.LAZY)
    Ventas ventas;
	
//////////////////////////////////////////////Referencia de Compra///////////////////////////

	@ReadOnly
	@AsEmbedded(forViews="simple")
	@ReferenceView(value="simple") 
	@OneToOne(mappedBy = "movimientoCaja", cascade=CascadeType.ALL, fetch=FetchType.LAZY)
	Compras compras;
	
///////////////////////////////////////////////////////////////////////////////////////
	
	@ReadOnly
	@Money
	@DefaultValueCalculator(ZeroBigDecimalCalculator.class)
	BigDecimal totalCompraVenta;
	

//------------------CUENTA CORRIENTE-------------------------------------------------------------------
	
	@Label
	@ReadOnly
	String tipoDePago;
	
	int numeroClienteProveedor;
	
	@ReadOnly
	@Money
	@LabelFormat(LabelFormatType.SMALL)
	@Transient
	@DefaultValueCalculator(ZeroBigDecimalCalculator.class)
	BigDecimal limiteCtaCte;
	
	@Label
	@ReadOnly
	String tipoCtaCte;
	
	@ReadOnly
	@Money
	@LabelFormat(LabelFormatType.SMALL)
	@DefaultValueCalculator(ZeroBigDecimalCalculator.class)
	@Action(value="MovimientoCaja.AsignarCtaCte")//, alwaysEnabled=true)
	BigDecimal saldoCtaCte;
	
	int diasVto;
				
	@ReadOnly
	@Label
	@Depends("fecha, calculaSaldo")
	public String getFechaVencimientoCalculada() {
	if(fecha == null || getCalculaSaldo() == null ) return "";
	if("EFECTIVO".equalsIgnoreCase(tipoDePago)) return "Ajuste/Redondeo de Caja";
	if (getCalculaSaldo().signum() == -1 ) 
		  return  "El Saldo Deudor a cuenta Vence el: " + fecha.plusDays(diasVto);
	else if (getCalculaSaldo().signum() == 1 )  
		  return  "Saldo a Favor Cta.Cte.";
	else return "";  
	}
	
	
	//////////////////////////////////////////// Cobro Total * Saldo  //////////////////////////////////

	@Money
	@DefaultValueCalculator(ZeroBigDecimalCalculator.class)
	BigDecimal cobroCaja;
	
	@Money	
	@ReadOnly
	@Depends("calculaTotalEfectivo, calculaTotalDolarPesos, calculaTotalTarjetas, calculaTotalTransferencias, calculaTotalCheques, calculaTotalChequesPagos")
	public BigDecimal getCalculaCobroTotal() {
	cobroCaja = getCalculaTotalCheques().add(getCalculaTotalChequesPagos()).add(getCalculaTotalTarjetas()).add(getCalculaTotalDolarMasPesos()).add(getCalculaTotalTransferencias());
	return getCalculaTotalCheques().add(getCalculaTotalChequesPagos()).add(getCalculaTotalTarjetas()).add(getCalculaTotalDolarMasPesos()).add(getCalculaTotalTransferencias());
	} 


//----------------------- SALDO ------------------------------------------------------------	
	
	@Money
	@DefaultValueCalculator(ZeroBigDecimalCalculator.class)
	BigDecimal saldo;
	
	@Money
	@ReadOnly
	@LabelStyle("bold-label")
	@Depends("calculaCobroTotal, totalCompraVenta ")
	public BigDecimal getCalculaSaldo() {
	if(getCalculaCobroTotal() == null || totalCompraVenta == null )return BigDecimal.ZERO;
	  saldo = getCalculaCobroTotal().subtract(totalCompraVenta);
	return getCalculaCobroTotal().subtract(totalCompraVenta);
	}
	

//-------------------------------------------------------------------------------------	

 @PrePersist @PreUpdate
public void actualizarCobroSaldo() throws Exception {
	
	setFecha(LocalDate.now());
//--------------------------------- Guarda Saldo ----------------------	
	 if(getCalculaSaldo().signum() == 1 )
	    setSaldo(BigDecimal.ZERO);
	 else
	   setSaldo(getCalculaSaldo());
//	   ventas.setTipoDoc("PR/ADELANTO"); arreglar!!!!!
	 
//--------------------------------- Guarda Caja ----------------------	
	setCobroCaja(getCalculaCobroTotal());

   }
 
}
