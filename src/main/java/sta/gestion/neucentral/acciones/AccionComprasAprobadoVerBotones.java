package sta.gestion.neucentral.acciones;

import org.openxava.actions.*;

public class AccionComprasAprobadoVerBotones extends OnChangePropertyBaseAction {
	
	@Override
	public void execute() throws Exception {
		

		if (estaOrdenCreada() && estaAprobada() && esOrdenCompra()) { // (2)
			executeAction("Compras.save");
			addActions("Compras.Registro_de_Pagos");
			
		}else {
			executeAction("Compras.save");
        	removeActions("Compras.INGRESAR STOCK");
             }
    }
	
    private boolean estaOrdenCreada() {
        return getView().getValue("id") != null; // Leemos el valor de la vista
    }
	
    private boolean estaAprobada() {
        Boolean aprobada = (Boolean)
        getView().getValue("aprobado"); // Leemos el valor de la vista
        return aprobada == null?false:aprobada;
    }

    
    private boolean esOrdenCompra() {
    	return "PEDIDO DE COMPRA".equals(getView().getValueString("tipoDoc"));
    } 	

}   		
		

