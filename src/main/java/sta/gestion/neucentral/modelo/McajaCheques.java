package sta.gestion.neucentral.modelo;

import static java.time.temporal.ChronoUnit.DAYS;

import java.math.*;
import java.time.*;

import javax.persistence.*;

import org.openxava.annotations.*;
import org.openxava.calculators.*;
import org.openxava.model.*;

import lombok.*;
import sta.gestion.neucentral.acciones.*;

@Entity

@Getter @Setter

@View(members=
        "condicion;" +
		"fecha, fechaVencimientoCalculada, alertaVencimiento;" +
		"bancoNombre, numeroCheque;"+
		"monto;" +
		"fechaDeposito, bancoNombreDeposito, numeroCuenta;" +
		"movimientoCajaCobro;"+
		"movimientoCajaPago;"+	
		"notas")

@View(name="Cheques",
	  members=
		"condicion;" +
		"fechaIngresoCheque;"+
		"bancoNombre;"+
		"numeroCheque;"+
		"fecha, fechaVencimientoCalculada, alertaVencimiento;" +
		"monto;" +
		"notas")



@Tab (editors ="List",
properties="condicion, entregado, bancoNombre, numeroCheque, fecha, fechaVencimiento, monto+, alertaVencimiento",
defaultOrder="${fecha} desc",
rowStyles={   @RowStyle(style="negritarojo", property="alertaVencimiento", value="ATENCION PROXIMO A VENCER"),
			  @RowStyle(style="fondorojo", property="alertaVencimiento", value="VENCIDO"),
			  @RowStyle(style="depositado", property="condicion", value="DEPOSITADO"),
			  @RowStyle(style="entregado", property="condicion", value="ENTREGADO"),
			  @RowStyle(style="anulado", property="condicion", value="ANULADO"),
			  @RowStyle(style="cartera", property="condicion", value="CARTERA"),
			  @RowStyle(style="propio", property="condicion", value="PROPIO")
			}
	)


public class McajaCheques extends Identifiable {
	

	@Money
	@Required
	@DefaultValueCalculator(ZeroBigDecimalCalculator.class)
	BigDecimal monto;
	
	@Column(length=20)
	int numeroCuenta;
	
	@TextArea
	String notas;
	
	@ReadOnly
	@DefaultValueCalculator(CurrentLocalDateCalculator.class)
	@OnChange(AccionChequesVto.class)
	LocalDate fechaIngresoCheque;
	
	@ReadOnly
	//@DefaultValueCalculator(CurrentLocalDateCalculator.class)
	LocalDate fechaEgresoCheque;
	
	@DefaultValueCalculator(CurrentLocalDateCalculator.class)
	LocalDate fechaDeposito;
	
	@DefaultValueCalculator(CurrentLocalDateCalculator.class)
	@OnChange(AccionChequesVto.class)
	LocalDate fecha;
	
	@ReadOnly
	LocalDate fechaVencimiento;
	
	@ReadOnly
	@Label
	@Depends("fechaIngresoCheque, fecha")
	public LocalDate getFechaVencimientoCalculada() {
		  return  fecha.plusDays(30);
		}
	
	//Dias entrel la Fecha Actual y la Fecha de Vto del Cheque
	;
	
	@ReadOnly
	@Label
	public String getAlertaVencimiento() {
		//Dias entrel la Fecha Actual y la Fecha de Vto del Cheque
		long dias = DAYS.between(LocalDate.now(),getFechaVencimientoCalculada());
		if (!"CARTERA".equalsIgnoreCase(this.condicion.toString())) return "";
		else
			//Evalua si el Cheque no esta vencido y si no esta dentro de los proximo 5 dias a vencer
			if(Math.signum(dias) >= 0 && dias <=5)	return "ATENCION PROXIMO A VENCER";
			//el cheque esta vencido
			 if (Math.signum(dias) == -1 )  return "VENCIDO";
			 
		return "Vence en " +dias+" días";	
			}
	
	@ReadOnly
	@Label
	@Depends("movimientoCajaCobro")
	public String getEntregadoPor() {
		if(movimientoCajaCobro != null)
		  return "Recibido de " +movimientoCajaCobro.getVentas().getClientes().getDescripcion() ;
		else
			return "Entregado a " + movimientoCajaPago.getCompras().getProveedores().getDescripcion();
		}
	String entregado;
			
	

	@Required
	@Column(length=20)
	int numeroCheque;

	enum BancoNombre { COMAFI, NACION, CIUDAD, CENCOSUD , CREDICOOP, GALICIA, BCOPROVINCIA, HIPOTECARIO, ITAU, MACRO, PATAGONIA, PIANO, SANTANDER_RIO, SUPERVIELLE, CITIBANK, BBVA, FRANCES, DEUTSCHEBANCK, HSBC, STANDARDBANCK,   };
	@Column(length=16, nullable=false)
	@Enumerated(EnumType.STRING)
	BancoNombre bancoNombre;

	enum BancoNombreDeposito { COMAFI, NACION, CIUDAD, CENCOSUD , CREDICOOP, GALICIA, BCOPROVINCIA, HIPOTECARIO, ITAU, MACRO, PATAGONIA, PIANO, SANTANDER_RIO, SUPERVIELLE, CITIBANK, BBVA, FRANCES, DEUTSCHEBANCK, HSBC, STANDARDBANCK,   };
	@Column(length=16, nullable=true)
	@Enumerated(EnumType.STRING)
	BancoNombreDeposito bancoNombreDeposito;
	
	@Label
	@LabelStyle("bold-label")
	@Column(length=16, nullable=false)
	@DefaultValueCalculator(
			 value=org.openxava.calculators.StringCalculator.class,
			 properties={ @PropertyValue(name="string", value="CARTERA") }
				)
	String condicion;
		
	@NoFrame
	@ReadOnly
	@ManyToOne(cascade={CascadeType.PERSIST,CascadeType.MERGE, CascadeType.REFRESH}, fetch=FetchType.LAZY)
	@JoinColumn(name = "MCCOBROS_ID")//, updatable = false, insertable = false)
	@ReferenceView("chequesCobros")
	private MovimientoCaja movimientoCajaCobro;
		
	@NoFrame
	@ReadOnly
	@ManyToOne(cascade={CascadeType.PERSIST,CascadeType.MERGE, CascadeType.REFRESH},  fetch=FetchType.LAZY)
	@JoinColumn(name = "MCPAGOS_ID")//, updatable = false, insertable = false)
	@ReferenceView("chequesPagos")
	private MovimientoCaja movimientoCajaPago;
	
   	
	//////////////////// Validaciones //////////////
	
	@PrePersist @PreUpdate
	private void registrarYvalidar() throws Exception {
		setFechaVencimiento(getFechaVencimientoCalculada());
		setEntregado(getEntregadoPor());
		}
	
}
