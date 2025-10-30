package sta.gestion.neucentral.modelo;

import java.io.*;
import java.math.*;
import java.time.*;
import java.util.*;

import javax.persistence.*;

import org.openxava.annotations.*;
import org.openxava.calculators.*;
import org.openxava.jpa.*;
import org.openxava.model.*;
import org.quartz.*;

import lombok.*;
import sta.gestion.neucentral.calculadores.*;

@View( members="fechaHora,"
		+ "calculaTotalIngresos, calculaTotalEgreso, calculaTotalCaja;"+

		"INGRESOS[" +
		"calculaTotalIngresoEfectivoCaja;"+
		"calculaTotalingresoTarjetasCaja;"+
		"calculaTotalIngresoChequesCaja;"+
		"calculaTotalingresoTransferenciasCaja;"+
		"]" +
		"EGRESOS[" +
		"calculaTotalEgresoEfectivoCaja;"+
		"calculaTotaEgresoTarjetasCaja;"+
		"calculaTotaEgresoTransferenciasCaja;"+
		"calculaTotalEgresosChequesCaja;"+
		"calculaTotalEgresosGastos;"+
		"]"
		)

@Tab ( editors ="List, Charts",
properties="fechaHora, totalIngresos, totalGastos, totalCaja")

@Entity
@Getter @Setter

public class CajaDiaria extends Identifiable implements Job {
		
	@ReadOnly
	@Stereotype("DATETIME")
	@LabelFormat(LabelFormatType.NO_LABEL)
	@LargeDisplay(icon="calendar-clock-outline")
	@DefaultValueCalculator(CurrentDateCalculator.class)
	Date fechaHora; 

	
	@ReadOnly
	@Money
	@LabelFormat(LabelFormatType.NO_LABEL)
	@LargeDisplay(icon="cash-minus")
	@Depends("calculaTotalEgresoEfectivoCaja, calculaTotalEgresosChequesCaja, calculaTotaEgresoTarjetasCaja, calculaTotalEgresosGastos, calculaTotaEgresoTransferenciasCaja")
	public BigDecimal getCalculaTotalEgreso() throws FileNotFoundException, IOException {
			return getCalculaTotalEgresoEfectivoCaja().add(getCalculaTotalEgresosChequesCaja()).add(getCalculaTotaEgresoTarjetasCaja()).add(getCalculaTotalEgresosGastos().add(getCalculaTotaEgresoTransferenciasCaja()));
	}
	BigDecimal totalEgresos;
	
	
	@ReadOnly
	@Money
	@LabelFormat(LabelFormatType.NO_LABEL)
	@LargeDisplay(icon="cash-plus")
	@Depends("calculaTotalingresoTransferenciasCaja, calculaTotalIngresoEfectivoCaja, calculaTotalIngresoChequesCaja, calculaTotalingresoTarjetasCaja")
	public BigDecimal getCalculaTotalIngresos() throws FileNotFoundException, IOException {
			return getCalculaTotalIngresoEfectivoCaja().add(getCalculaTotalIngresoChequesCaja()).add(getCalculaTotalingresoTarjetasCaja()).add(getCalculaTotalingresoTransferenciasCaja());
	}
	BigDecimal totalIngresos;
	
	
	@ReadOnly
	@Money
	@LabelFormat(LabelFormatType.NO_LABEL)
	@LargeDisplay(icon="cash-multiple")
	@Depends("calculaTotalIngresos, calculaTotalEgresosGastos")
	public BigDecimal getCalculaTotalCaja() throws FileNotFoundException, IOException {
		return getCalculaTotalIngresos().subtract(getCalculaTotalEgreso());
	}
	BigDecimal totalCaja;
	
///////////////////////////////////////////////////////////////////////////////////// Ingreso Efectivo	
	
	@ReadOnly
	@Transient
	@Money 
	@DefaultValueCalculator(CalculadorTotalIngresoEfectivoHoy.class)
	@LabelFormat(LabelFormatType.SMALL)
	public BigDecimal getCalculaTotalIngresoEfectivoCaja() throws FileNotFoundException, IOException {
		Properties properties= new Properties();
	      properties.load(this.getClass().getResourceAsStream("/neucentral.properties"));
	    BigDecimal valorDolar = new BigDecimal(properties.getProperty("valorDolar")); 
	    
///////////////////////////////////////////////////////////////////////////////////////////////////////
		
	    Query pesos = XPersistence.getManager() 
		.createQuery("select sum(p.monto) from MovimientoCaja m inner join m.efectivo p where"
				+ " m.tipo = :tipo and"
				+ " p.fechaEfectivo = :fecha"); 
		pesos.setParameter("fecha", LocalDate.now());
		pesos.setParameter("tipo", "Registro_de_Cobro");
		
		BigDecimal totalPesos = ((BigDecimal) pesos.getSingleResult());
		
		if ( totalPesos == null) {
			totalPesos = BigDecimal.ZERO ;
			}	
	  

	    
		Query dolar = XPersistence.getManager() 
		.createQuery("select sum(p.monto) from MovimientoCaja m inner join m.dolar p where"
				+ " m.tipo = :tipo and"
				+ " p.fechaEfectivo = :fecha"); 
		dolar.setParameter("fecha", LocalDate.now());
		dolar.setParameter("tipo", "Registro_de_Cobro");
		
		BigDecimal totalDolar = ((BigDecimal) dolar.getSingleResult());
		if (totalDolar == null)
			totalDolar = BigDecimal.ZERO;
   
		return totalPesos.add(totalDolar.multiply(valorDolar)) ;
		}    
	
	BigDecimal totalIngresoEfectivo;
	
/////////////////////////////////////////////// Ingreso Tarjetas	
	
	@ReadOnly
	@Money 
	@LabelFormat(LabelFormatType.SMALL)
	@DefaultValueCalculator(CalculadorTotalingresoTarjetasHoy.class)
	public BigDecimal getCalculaTotalingresoTarjetasCaja() {
		Query query = XPersistence.getManager() 
		        .createQuery("select sum(t.monto) from MovimientoCaja mc inner join mc.tarjetas t where"
		        		+ " t.fechaTarjeta = :fecha AND"
		        		+ " mc.tipo = :tipo"); 
				query.setParameter("fecha", LocalDate.now());
		        query.setParameter("tipo", "Registro_de_Cobro");
		        
		        BigDecimal totalIngresoTarjetas = (BigDecimal) query.getSingleResult();
		        return totalIngresoTarjetas == null ? BigDecimal.ZERO : totalIngresoTarjetas;
		}
	BigDecimal totalIngresoTarjetas;
	
/////////////////////////////////////////////// Ingreso Tarjetas	
	
@ReadOnly
@Money 
@LabelFormat(LabelFormatType.SMALL)
@DefaultValueCalculator(CalculadorTotalingresoTransferenciasHoy.class)
public BigDecimal getCalculaTotalingresoTransferenciasCaja() {
	Query query = XPersistence.getManager() 
			.createQuery("select sum(t.monto) from MovimientoCaja mc inner join mc.transferencias t where"
			+ " t.fecha = :fecha AND"
			+ " mc.tipo = :tipo"); 
			query.setParameter("fecha", LocalDate.now());
			query.setParameter("tipo", "Registro_de_Cobro");

			BigDecimal totalIngresoTransferencias = (BigDecimal) query.getSingleResult();
			return totalIngresoTransferencias == null ? BigDecimal.ZERO : totalIngresoTransferencias;}
BigDecimal totalIngresoTransferencias;
	
/////////////////////////////////////////////////// Ingreso Cheques	
	
	@ReadOnly
	@Money 
	@LabelFormat(LabelFormatType.SMALL)
	@DefaultValueCalculator(CalculadorTotalIngresosChequesHoy.class)
	public BigDecimal getCalculaTotalIngresoChequesCaja() {
		Query query = XPersistence.getManager() 
		.createQuery("select sum(ch.monto) from MovimientoCaja mc inner join mc.chequesCobros ch where "
		        		+ "mc.fecha = :fecha and"
		        		+ " ch.condicion IN ('CARTERA', 'DEPOSITADO', 'ENTREGADO') and"
		        	//	+ " ch.condicion IN :condicionList and"
		        		+ " mc.tipo = :tipoc"); 
		query.setParameter("fecha", LocalDate.now());
		//query.setParameter("condicionList", EnumSet.of( Condicion.valueOf("CARTERA"), Condicion.valueOf("DEPOSITADO"), Condicion.valueOf("ENTREGADO")));
		query.setParameter("tipoc", "Registro_de_Cobro" );
		        
		BigDecimal totalIngresosCheques = (BigDecimal) query.getSingleResult();
		return totalIngresosCheques == null ? BigDecimal.ZERO : totalIngresosCheques;        
	}
	BigDecimal totalIngresosCheques;
	
//////////////////////////////////////// EGRESOS GASTOS ////////////////////
	
	@ReadOnly
	@Money 
	@LabelFormat(LabelFormatType.SMALL)
	@DefaultValueCalculator(CalculadorTotalGastosHoy.class)
	public BigDecimal getCalculaTotalEgresosGastos() {
	Query query = XPersistence.getManager() 
			.createQuery("select sum(g.importe) from Gastos g where"
					+ " g.fecha = :fecha"); 
			query.setParameter("fecha", LocalDate.now());
			
	BigDecimal totalGastos = ((BigDecimal) query.getSingleResult());
	return totalGastos == null ? BigDecimal.ZERO : totalGastos;
	}
	BigDecimal totalGastos;
	
/////////////////////////////////////////////// Egresos Tarjetas		
	@ReadOnly
	@Money 
	@LabelFormat(LabelFormatType.SMALL)
	@DefaultValueCalculator(CalculadorTotalEgresoTarjetasHoy.class)
	public BigDecimal getCalculaTotaEgresoTarjetasCaja() {
		Query query = XPersistence.getManager() 
		        .createQuery("select sum(t.monto) from MovimientoCaja mc inner join mc.tarjetas t where"
		        		+ " t.fechaTarjeta = :fecha AND"
		        		+ " mc.tipo = :tipo"); 
				query.setParameter("fecha", LocalDate.now());
		        query.setParameter("tipo", "Registro_de_Pago");
		        
		        BigDecimal totalIngresoTarjetas = (BigDecimal) query.getSingleResult();
		        return totalIngresoTarjetas == null ? BigDecimal.ZERO : totalIngresoTarjetas;
		}
	BigDecimal totalEgresoTarjetas;
	
/////////////////////////////////////////////// Egresos Transferencias		
@ReadOnly
@Money 
@LabelFormat(LabelFormatType.SMALL)
@DefaultValueCalculator(CalculadorTotalEgresoTransferenciasHoy.class)
public BigDecimal getCalculaTotaEgresoTransferenciasCaja() {
Query query = XPersistence.getManager() 
.createQuery("select sum(t.monto) from MovimientoCaja mc inner join mc.transferencias t where"
+ " t.fecha = :fecha AND"
+ " mc.tipo = :tipo"); 
query.setParameter("fecha", LocalDate.now());
query.setParameter("tipo", "Registro_de_Pago");

BigDecimal totalEgresoTransferencias = (BigDecimal) query.getSingleResult();
return totalEgresoTransferencias == null ? BigDecimal.ZERO : totalEgresoTransferencias;
}

BigDecimal totalEgresoTransferencias;
	
/////////////////////////////////////////////////// Egreso Cheques	
	
@ReadOnly
@Money 
@LabelFormat(LabelFormatType.SMALL)
@DefaultValueCalculator(CalculadorTotalEgresosChequesHoy.class)
public BigDecimal getCalculaTotalEgresosChequesCaja() {
Query query = XPersistence.getManager() 
.createQuery("select sum(ch.monto) from MovimientoCaja mc inner join mc.chequesPagos ch where "
+ "mc.fecha = :fecha and"
//+ " ch.condicion IN :condicionList and"
+ " ch.condicion = :condicion and"
+ " mc.tipo = :tipoc"); 
query.setParameter("fecha", LocalDate.now());
query.setParameter("condicion", "ENTREGADO");
query.setParameter("tipoc", "Registro_de_Pago" );


BigDecimal totalEgresosCheques = (BigDecimal) query.getSingleResult();
return totalEgresosCheques == null ? BigDecimal.ZERO : totalEgresosCheques;        
}
BigDecimal totalEgresosCheques;

///////////////////////////////////////////////////////////////////////////////////// Ingreso Efectivo	

@ReadOnly
@Money 
@LabelFormat(LabelFormatType.SMALL)
@DefaultValueCalculator(CalculadorTotalEgresoEfectivoHoy.class)

public BigDecimal getCalculaTotalEgresoEfectivoCaja() throws FileNotFoundException, IOException {
Properties properties= new Properties();
properties.load(this.getClass().getResourceAsStream("/neucentral.properties"));
BigDecimal valorDolar = new BigDecimal(properties.getProperty("valorDolar"));


///////////////////////////////////////////////////////////////////////////////////////////////////////

Query pesos = XPersistence.getManager() 
.createQuery("select sum(p.monto) from MovimientoCaja m inner join m.efectivo p where"
+ " m.tipo = :tipo and"
+ " p.fechaEfectivo = :fecha"); 
pesos.setParameter("fecha", LocalDate.now());
pesos.setParameter("tipo", "Registro_de_Pago");

BigDecimal totalPesos = ((BigDecimal) pesos.getSingleResult());

if ( totalPesos == null) {
totalPesos = BigDecimal.ZERO ;
}	



Query dolar = XPersistence.getManager() 
.createQuery("select sum(p.monto) from MovimientoCaja m inner join m.dolar p where"
+ " m.tipo = :tipo and"
+ " p.fechaEfectivo = :fecha"); 
dolar.setParameter("fecha", LocalDate.now());
dolar.setParameter("tipo", "Registro_de_Pago");

BigDecimal totalDolar = ((BigDecimal) dolar.getSingleResult());

if (totalDolar == null)
totalDolar = BigDecimal.ZERO;

return totalPesos.add(totalDolar.multiply(valorDolar)) ;
}    

BigDecimal totalEgresoEfectivo;
	
	
	
	
	
	
	
	//////////////////////////// CIERRE DE CAJA de L. a V. a las 23:59////////////////
	@Override
	public void execute(JobExecutionContext context) throws JobExecutionException {	
		
		try {
			 EntityManagerFactory f =  // Necesitas un EntityManagerFactory para crear un  manager
				    Persistence.createEntityManagerFactory("default");
				EntityManager manager = f.createEntityManager();  // Creas el manager
				manager.getTransaction().begin();  // Has de empezar una transacción 
				CajaDiaria cajaDiaria = new CajaDiaria();  // Ahora creas tu entidad
				setFechaHora(new java.util.Date());
				setTotalIngresos(getCalculaTotalIngresos());
			    setTotalCaja(getCalculaTotalCaja());
			    setTotalIngresoEfectivo(getCalculaTotalIngresoEfectivoCaja());
			    setTotalIngresoTarjetas(getCalculaTotalingresoTarjetasCaja());
			    setTotalIngresosCheques(getCalculaTotalIngresoChequesCaja());
			    setTotalGastos(getCalculaTotalEgresosGastos());
			    setTotalEgresos(getCalculaTotalEgreso());
			    setTotalEgresoTarjetas(getCalculaTotaEgresoTarjetasCaja());
			    setTotalEgresosCheques(getCalculaTotalEgresosChequesCaja());
			    setTotalEgresoEfectivo(getCalculaTotalEgresoEfectivoCaja());
			    setTotalEgresoTransferencias(getCalculaTotaEgresoTransferenciasCaja());
			    
				manager.persist(cajaDiaria);  // persist marca el objeto como persistente
				manager.getTransaction().commit();      // Al confirmar la transacción los cambios se
				                                                // efectúan en la base de datos
				manager.close();  // Has de cerrar el manager
	
			
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
		
	@PrePersist
	@PreUpdate
	
	public void sincronizarPersistencia () throws Exception {
		setFechaHora(new java.util.Date());
		setTotalIngresos(getCalculaTotalIngresos());
		setTotalEgresos(getCalculaTotalEgreso());
	    setTotalCaja(getCalculaTotalCaja());
	///////Ingresos
	    setTotalIngresoEfectivo(getCalculaTotalIngresoEfectivoCaja());
	    setTotalIngresoTarjetas(getCalculaTotalingresoTarjetasCaja());
	    setTotalIngresosCheques(getCalculaTotalIngresoChequesCaja());
	///////Egresos
	    setTotalGastos(getCalculaTotalEgresosGastos());
	    setTotalEgresoTarjetas(getCalculaTotaEgresoTarjetasCaja());
	    setTotalEgresosCheques(getCalculaTotalEgresosChequesCaja());
	    setTotalEgresoEfectivo(getCalculaTotalEgresoEfectivoCaja());
	    setTotalEgresoTransferencias(getCalculaTotaEgresoTransferenciasCaja());
	    
	}
		
}
