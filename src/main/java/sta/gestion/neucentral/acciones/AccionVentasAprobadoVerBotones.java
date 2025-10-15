package sta.gestion.neucentral.acciones;

import org.openxava.actions.*;

public class AccionVentasAprobadoVerBotones extends OnChangePropertyBaseAction {
	
	@Override
	public void execute() throws Exception {
		
		

		if (estaPresupuestoCreado() && estaAprobado() && esPresupuesto()) { // (2)
				addActions("Ventas.Registro_de_Cobros");
				addActions("Ventas.ImprimirPresupuesto");
				removeActions("Ventas.ImprimirComprobante");
				executeAction("Ventas.save");
				getView().refresh();
		}else {
				removeActions("Ventas.Registro_de_Cobros");
	        	removeActions("Ventas.ImprimirComprobante");
	            executeAction("Ventas.save");
        }
    }
	
    private boolean estaPresupuestoCreado() {
        return getView().getValue("id") != null; // Leemos el valor de la vista
    }
	
    private boolean estaAprobado() {
        Boolean aprobado = (Boolean)
        getView().getValue("aprobado"); // Leemos el valor de la vista
        return aprobado == null?false:aprobado;
    }

    
    private boolean esPresupuesto() {
    	return "PRESUPUESTO".equalsIgnoreCase(getView().getValueString("tipoDoc"));
    } 	

    		
		


}
