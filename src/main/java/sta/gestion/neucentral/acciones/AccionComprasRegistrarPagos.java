package sta.gestion.neucentral.acciones;

import java.time.*;

import org.openxava.actions.*;
import org.openxava.jpa.*;

import sta.gestion.neucentral.modelo.*;

public class AccionComprasRegistrarPagos extends ViewBaseAction {

	 @Override
	  public void execute() throws Exception {
		  
	  executeAction("Compras.save");
		
	  Compras compras = XPersistence.getManager().find(Compras.class, getView().getValue("id"));
	 
	  String tipo = compras.getTipoDoc(); 
	  String tipoV = compras.getProveedores().getTipov().toString();
	  Boolean aprobado = (Boolean)compras.getAprobado();
	  
	  System.out.print("id de compras " +compras.getId());
	  System.out.println("es Orden de Compra aprobada "+esOrdenAprobada(aprobado, tipo));
	  System.out.println("es null " +esIdCajaNull(compras));
	  System.out.println("es Cta Cte " +esCtaCte(tipoV));
	  
	  if (esOrdenAprobada(aprobado, tipo) && esIdCajaNull(compras)) 
		  
		    getView().setViewName("conPagos");
			getView().setValue("id", compras.getId()); 
			getView().setKeyEditable(false); 
			compras.registrarPagos();
			addActions("Compras.INGRESAR STOCK");
			getView().refresh(); 
						
		 if (esCtaCte(tipoV)) {
			    MovimientoCaja cajaPagos = XPersistence.getManager().find(MovimientoCaja.class, getView().getValue("id"));
				showDialog();
				getView().setTitle("REGISTRO DE PAGOS");
				getView().setModel(cajaPagos);
				getView().setValue("id", getView().getValue("id")); 
				getView().setKeyEditable(false);			
				getView().refresh();
				cajaPagos.setFecha(LocalDate.now());
			    getView().setValue("fecha", LocalDate.now());
			    cajaPagos.setTotalCompraVenta(compras.getImporteTotal());
			 	getView().setValue("totalCompraVenta", compras.getImporteTotal());
			 	getView().setValue("calculaSaldo", compras.getCalculaSaldo());
			    getView().setValue("tipoDePago", tipoV);
			    getView().setValue("limiteCtaCte", compras.getProveedores().getLmtctacte());
				setControllers("ActualizarCaja");
				}
				else {
						MovimientoCaja cajaPagos = XPersistence.getManager().find(MovimientoCaja.class, getView().getValue("id"));		
						showDialog();
						getView().setTitle("REGISTRO DE PAGOS");
						getView().setModel(cajaPagos);
						getView().setViewName("sinCtaCte");
						getView().setValue("id", getView().getValue("id")); 
						getView().setKeyEditable(false);			
						getView().refresh();
						cajaPagos.setFecha(LocalDate.now());
					    getView().setValue("fecha", LocalDate.now());
					    cajaPagos.setTotalCompraVenta(compras.getImporteTotal());
					 	getView().setValue("totalCompraVenta", compras.getImporteTotal());
					 	getView().setValue("calculaSaldo", compras.getCalculaSaldo());
					 	getView().setValue("tipoDePago", tipoV);
						setControllers("ActualizarCaja");
						}
	  }


	private boolean esOrdenAprobada(Boolean aprobado, String tipo) {
	return "PEDIDO DE COMPRA".equals(tipo) && aprobado == true;  
	} 

	private boolean esCtaCte(String tipoV) {
	return "CTACTE".equals(tipoV) ;
	}

	private boolean esIdCajaNull(Compras compras) {
	return compras.getMovimientoCaja() == null;
	}

	}
