package sta.gestion.neucentral.acciones;

import org.openxava.actions.*;

public class AccionComprasFiltrarArticulosDeProveedor extends ReferenceSearchAction { // Lógica estándar para buscar una referencia

    public void execute() throws Exception {
    	

   
   if( "PEDIDO DE COMPRA".equals(getView().getValueString("tipoDoc"))) {
	   int numeroProveedor = getView().getValueInt("proveedores.numero");	
	   super.execute();
    	if (numeroProveedor > 0) { // Si hay cliente los usamos para filtrar
        		getTab().setBaseCondition("${proveedores.numero} = " + numeroProveedor);}
         }
	   
   else {
	   
	   super.execute();
    	}
    }
}
