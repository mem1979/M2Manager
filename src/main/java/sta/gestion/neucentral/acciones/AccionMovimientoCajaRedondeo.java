package sta.gestion.neucentral.acciones;

import java.math.*;

import org.openxava.actions.*;
import org.openxava.jpa.*;

import lombok.*;
import sta.gestion.neucentral.modelo.*;

@Getter @Setter

public class AccionMovimientoCajaRedondeo  extends ViewBaseAction {

	@Override 
	 public void execute() throws Exception {
		
		String tipo = getView().getValueString("tipoDePago");
		BigDecimal saldo = (BigDecimal) (getView().getValue("calculaSaldo"));
		BigDecimal saldoPositivo = (BigDecimal) (getView().getValue("saldoCtaCte"));
						
		if (saldo.signum() == 1) {
			if("CTACTE".equals(tipo))
				addMessage("caja_saldo_positivo");
			return;}	
		
		else if (saldo.signum() == -1 && saldo.abs().compareTo(new BigDecimal(500)) == 1) {
			addError("caja_saldo_mayor_500");}	
		else {
			getView().getRoot().setValue("totalCompraVenta", getView().getValue("calculaCobroTotal"));
			
			if ("REGISTRO DE COBROS".equalsIgnoreCase(getView().getTitle().toString())) {
			
				Ventas venta = XPersistence.getManager().find(Ventas.class, getView().getValue("id"));
				venta.setAjuste(saldo.abs());
				venta.setImporteTotal((BigDecimal) getView().getValue("calculaCobroTotal"));
				venta.setTipoDoc("PR/COBRADO");
				venta.getMovimientoCaja().setSaldoCtaCte(saldoPositivo.add(saldo));
				venta.getMovimientoCaja().setTipoCtaCte("INGRESO");
				getPreviousView().setValue("tipoDoc", "PR/COBRADO");
				executeAction("CRUD.save");
				closeDialog(); // Cierra la Ventan de cobros
				getView().setViewName("cobrada"); 
	        	getView().setValue("id", venta.getId()); 
	        	getView().setKeyEditable(false);
	            getView().setEditable(false);
				getView().refresh();
				removeActions("Ventas.delete");
	        	removeActions("Ventas.save");
	        	removeActions("Ventas.Registro_de_Cobros");
	        	removeActions("Ventas.ImprimirPresupuesto");
	        	addActions("Ventas.ImprimirComprobante");
				addMessage("...el ajuste de Caja se a realizado correctamente.");
				}
		else {
				Compras compra = XPersistence.getManager().find(Compras.class, getView().getValue("id"));
			
				compra.setAjuste(saldo.abs());
				compra.setImporteTotal((BigDecimal) getView().getValue("calculaCobroTotal"));
				compra.setTipoDoc("ODC/PAGO");
				getPreviousView().setValue("tipoDoc", "ODC/PAGO");
				executeAction("CRUD.save");
				closeDialog(); // Cierra la Ventan de cobros
				getView().setViewName("Pagada"); 
				getView().setValue("id", compra.getId()); 
				getView().setKeyEditable(false);
				getView().setEditable(false);
				getView().refresh();
				removeActions("Compras.delete");
				removeActions("Compras.save");
				removeActions("Compras.Registro_de_Pagos");
				addActions("Compras.ImprimirComprobante");
				addMessage("...el ajuste de Caja se a realizado correctamente.");
				}
		}
	 }
		
}
