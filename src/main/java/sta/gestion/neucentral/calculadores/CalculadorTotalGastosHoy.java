package sta.gestion.neucentral.calculadores;

import java.math.*;
import java.time.*;

import javax.persistence.*;

import org.openxava.calculators.*;
import org.openxava.jpa.*;

public class CalculadorTotalGastosHoy  implements ICalculator {

	
	private static final long serialVersionUID = 1L;
		
@Override

public Object calculate() throws Exception { 
	Query query = XPersistence.getManager() 
			.createQuery("select sum(g.importe) from Gastos g where"
					+ " g.fecha = :fecha"); 
			query.setParameter("fecha", LocalDate.now());
			BigDecimal totalGastos = ((BigDecimal) query.getSingleResult());
	return totalGastos == null ? BigDecimal.ZERO : totalGastos;
}
}
