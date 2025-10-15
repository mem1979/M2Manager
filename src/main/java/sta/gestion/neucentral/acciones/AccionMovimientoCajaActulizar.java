 package sta.gestion.neucentral.acciones;

import java.math.*;

import org.openxava.actions.*;
import org.openxava.jpa.*;
import org.openxava.view.*;

import sta.gestion.neucentral.modelo.*;

public class AccionMovimientoCajaActulizar extends SaveAction {
	   
	@Override
	public void execute() throws Exception {
		
		
	if ("REGISTRO DE COBROS".equalsIgnoreCase(getView().getTitle().toString())) {
		Ventas ventas = XPersistence.getManager().find(Ventas.class, getView().getValue("id"));
		View vistaVentas = getPreviousView();
		 
		BigDecimal importe = (BigDecimal) vistaVentas.getValue("importeTotal"); System.out.println(" importe " +vistaVentas.getValue("importeTotal"));
		BigDecimal cobro = (BigDecimal) getView().getValue("calculaCobroTotal"); System.out.println(" cobro " +getView().getValue("calculaCobroTotal"));
		BigDecimal saldo = (BigDecimal) getView().getValue("calculaSaldo"); System.out.println(" saldo " +getView().getValue("calculaSaldo"));
		System.out.println("CTACTE".equalsIgnoreCase(ventas.getClientes().getTipov().toString()));
		
		 // no tiene cobros y se pulsa registrar ->
			if (cobro.compareTo(BigDecimal.ZERO) == 0 )  {
			   	addError("¡No se registran Cobros!");
			   	closeDialog();
			   	System.out.println("> no tiene cobros y se pulsa registrar ->");
			    }
	 
			
		//cobro es menor que el importe y el cliente no es Cta. Cte. ->			
			else if (cobro.compareTo(importe)  == -1 && !"CTACTE".equalsIgnoreCase(ventas.getClientes().getTipov().toString())) {
				addError("caja_saldo_menor");
				System.out.println("> cobro es menor que el importe y el cliente no es Cta. Cte. ->	");
			}
			
			   else if (saldo.compareTo(BigDecimal.ZERO) > 0 && "CTACTE".equalsIgnoreCase(ventas.getClientes().getTipov().toString()) ) {
				   showDialog();                                                     // 2
			        getView().setTitleId("ATENCION SALDO POSITIVO");
			        getView().setModelName("TransitoriaAtencionSaldoPositivo"); // 3
			        getView().setValue("vuelto", saldo);
			        setControllers("Dialog"); 
			   }
			
		// el saldo es  igual a "0"  ->
		   else if (saldo.compareTo(BigDecimal.ZERO) == 0 ) {
		   System.out.println("el saldo es igual a 0  ->"); 
		   				vistaVentas.setViewName("cobrada");
						vistaVentas.setValue("id", ventas.getId());
						vistaVentas.setKeyEditable(false);
						vistaVentas.setEditable(false);
						ventas.setTipoDoc("PR/COBRADO");
						vistaVentas.setValue("tipoDoc", "PR/COBRADO");
						super.execute();
						vistaVentas.refresh();
						closeDialog();
						removeActions("Ventas.delete", "Ventas.save", "Ventas.Registro_de_Cobros", "Ventas.ImprimirPresupuesto" );
					    addActions("Ventas.ImprimirComprobante");
					    addMessage("Se registro correctamente el pago TOTAL del Documento Comercial");
				     
			}
			else {
					vistaVentas.setViewName("conCobros");
					vistaVentas.setValue("id", ventas.getId()); 
					vistaVentas.setKeyEditable(false);
					ventas.setTipoDoc("PR/ADELANTO");
					vistaVentas.setValue("tipoDoc", "PR/ADELANTO");
					super.execute();
					vistaVentas.refresh();
					closeDialog();
					removeActions("Ventas.delete");
					addWarning("Se registro correctamente el Cobro PARCIAL del Documento Comercial");
					
				}
    }
	else {
		Compras compra = XPersistence.getManager().find(Compras.class, getPreviousView().getValue("id"));
		
		View vistaCompra = getPreviousView();
		 
		BigDecimal importe = (BigDecimal) vistaCompra.getValue("importeTotal"); System.out.println(" importe " +vistaCompra.getValue("importeTotal"));
		BigDecimal cobro = (BigDecimal) getView().getValue("calculaCobroTotal"); System.out.println(" cobro " +getView().getValue("calculaCobroTotal"));
		BigDecimal saldo = (BigDecimal) getView().getValue("calculaSaldo"); System.out.println(" saldo " +getView().getValue("calculaSaldo"));
		System.out.println("CTACTE".equalsIgnoreCase(compra.getProveedores().getTipov().toString()));
		
		 // no tiene cobros y se pulsa registrar ->
			if (cobro.compareTo(BigDecimal.ZERO) == 0 )  {
			   	addError("¡No se registran Cobros!");
			   	closeDialog();
			   	System.out.println("> no tiene cobros y se pulsa registrar ->");
			    }
			
		//cobro es menor que el importe y el cliente no es Cta. Cte. ->			
			else if (cobro.compareTo(importe)  == -1 && !"CTACTE".equalsIgnoreCase(compra.getProveedores().getTipov().toString())) {
				addError("caja_saldo_menor");
				System.out.println("> cobro es menor que el importe y el cliente no es Cta. Cte. ->	");
			}
			
		// el saldo es  mayor o igual a "0"  ->
		   else if (saldo.compareTo(BigDecimal.ZERO) >= 0 ) {
		   System.out.println("el saldo es  mayor o igual a 0  ->"); 
			   
		   vistaCompra.setViewName("Pagada");
		   vistaCompra.setValue("id", compra.getId());
		   vistaCompra.setKeyEditable(false);
		   vistaCompra.setEditable(false);
		   compra.setTipoDoc("ODC/PAGADA");
						 vistaCompra.setValue("tipoDoc", "ODC/PAGADA");
						 super.execute();
						 vistaCompra.refresh();
						 closeDialog();
						 removeActions("Ventas.delete", "Ventas.save", "Ventas.Registro_de_Cobros", "Ventas.ImprimirPresupuesto" );
					     addActions("Ventas.ImprimirComprobante");
					     addMessage("Se registro correctamente el pago TOTAL del Documento Comercial");
					     
			}
			else {
				vistaCompra.setViewName("conPagos");
				vistaCompra.setValue("id", compra.getId()); 
				vistaCompra.setKeyEditable(false);
				compra.setTipoDoc("ODC/ADELANTO");
					vistaCompra.setValue("tipoDoc", "ODC/ADELANTO");
					super.execute();
					vistaCompra.refresh();
					closeDialog();
				//	removeActions("Compras.delete");
					addWarning("Se registro correctamente el Pago PARCIAL del Documento Comercial");
					
				}
    	}
	}
			
}
	
		
	

