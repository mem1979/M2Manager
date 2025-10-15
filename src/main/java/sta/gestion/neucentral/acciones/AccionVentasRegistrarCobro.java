package sta.gestion.neucentral.acciones;

import java.time.*;

import org.openxava.actions.*;
import org.openxava.jpa.*;

import sta.gestion.neucentral.modelo.*;

public class AccionVentasRegistrarCobro extends ViewBaseAction {

	  @Override
	  public void execute() throws Exception {
		  
	  executeAction("Ventas.save");
	  
		
	  ////busca la entidad  VENTAS segun la clave de la vista
		  
	  Ventas ventas = XPersistence.getManager().find(Ventas.class, getView().getValue("id"));
	 
	  String tipo = ventas.getTipoDoc(); 
	  String tipoV = ventas.getClientes().getTipov().toString();
	  Boolean aprobado = (Boolean)ventas.getAprobado();
	  
	  System.out.println(" es presupuesto aprobado "+esPresupuestoAprobado(aprobado, tipo));
	  System.out.println("es null " +esIdCajaNull(ventas));
	  System.out.println("es Cta Cte " +esCtaCte(tipoV));
	  
	  if (esPresupuestoAprobado(aprobado, tipo) && esIdCajaNull(ventas)) 
		  
		    getView().setViewName("conCobros");
			getView().setValue("id", ventas.getId()); 
			getView().setKeyEditable(false); 
			ventas.registrarCobro();
			getView().refresh(); 
						
		 if (esCtaCte(tipoV)) {
			    MovimientoCaja caja = XPersistence.getManager().find(MovimientoCaja.class, ventas.getId());
				showDialog();
				getView().setTitle("REGISTRO DE COBROS");
				getView().setModel(caja);
				getView().setViewName("cobroCtaCte");
				getView().setValue("id", ventas.getId()); 
				getView().setHidden("tipoCtaCte", true);
				getView().setKeyEditable(false);			
				getView().refresh();
				caja.setFecha(LocalDate.now());
			    getView().setValue("fecha", LocalDate.now());
		        caja.setTotalCompraVenta(ventas.getImporteTotal());
		        caja.setDiasVto(ventas.getClientes().getPlazoCtaCte());
			 	getView().setValue("totalCompraVenta", ventas.getImporteTotal());
			    getView().setValue("tipoDePago", tipoV);
			    getView().setValue("limiteCtaCte", ventas.getClientes().getLmtctacte());
				setControllers("ActualizarCaja");
				}
				else {
						MovimientoCaja caja = XPersistence.getManager().find(MovimientoCaja.class, ventas.getId());		
						showDialog();
						getView().setTitle("REGISTRO DE COBROS");
						getView().setModel(caja);
						getView().setViewName("sinCtaCte");
						getView().setValue("id", ventas.getId()); 
						getView().setKeyEditable(false);			
						getView().refresh();
						caja.setFecha(LocalDate.now());
					    getView().setValue("fecha", LocalDate.now());
					    caja.setTotalCompraVenta(ventas.getImporteTotal());
					 	getView().setValue("totalCompraVenta", ventas.getImporteTotal());
					 	getView().setValue("tipoDePago", tipoV);
						setControllers("ActualizarCaja");
						}
	  }


	private boolean esPresupuestoAprobado(Boolean aprobado, String tipo) {
	return "PRESUPUESTO".equals(tipo) && aprobado == true;  
	} 

	private boolean esCtaCte(String tipoV) {
	return "CTACTE".equals(tipoV) ;
	}

	private boolean esIdCajaNull(Ventas ventas) {
	return ventas.getMovimientoCaja() == null;
	}

	}
