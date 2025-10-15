package sta.gestion.neucentral.calculadores;

import java.math.*;
import java.time.*;

import javax.persistence.*;

import org.openxava.calculators.*;
import org.openxava.jpa.*;

public class CalculadorTotalEgresoTransferenciasHoy implements ICalculator {
	
	
		private static final long serialVersionUID = 1L;
			
	
	@Override
	public Object calculate() throws Exception { 
		Query query = XPersistence.getManager() 
				.createQuery("select sum(t.monto) from MovimientoCaja mc inner join mc.transferencias t where"
				+ " t.fecha = :fecha AND"
				+ " mc.tipo = :tipo"); 
				query.setParameter("fecha", LocalDate.now());
				query.setParameter("tipo", "Registro_de_Pago");

				BigDecimal totalEgresoTransferencias = (BigDecimal) query.getSingleResult();
				return totalEgresoTransferencias == null ? BigDecimal.ZERO : totalEgresoTransferencias;
	}
}