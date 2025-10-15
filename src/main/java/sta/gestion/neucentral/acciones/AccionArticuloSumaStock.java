package sta.gestion.neucentral.acciones;

import java.math.*;

import org.openxava.actions.*;
import org.openxava.jpa.*;

import sta.gestion.neucentral.modelo.*;

public class AccionArticuloSumaStock extends OnChangePropertyBaseAction {

@Override
	public void execute() throws Exception {
	
if(getView().getSubview("articulos").getValueInt("numero") == 0)return;
	if(estaEntregado()) {
		Articulos articulo = XPersistence.getManager().find(Articulos.class, getView().getSubview("articulos").getValueInt("numero"));
		articulo.setStk(articulo.getStk().add((BigDecimal) getView().getValue("cantidadStock")));}
	else {
		Articulos articulo = XPersistence.getManager().find(Articulos.class, getView().getSubview("articulos").getValueInt("numero"));
		articulo.setStk(articulo.getStk().subtract((BigDecimal) getView().getValue("cantidadStock")));}
}
	
	 private boolean estaEntregado() {
	        Boolean entregado = (Boolean)
	            getView().getValue("compraRecibida"); // Leemos el valor de la vista
	        return entregado == null?false:entregado;
	    }
	

	
}