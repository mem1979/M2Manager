package sta.gestion.neucentral.calculadores;

import java.math.*;
import java.time.*;

import javax.persistence.*;

import org.openxava.calculators.*;
import org.openxava.jpa.*;

public class CalculadorTotalEgresosChequesHoy implements ICalculator {
	
	
	private static final long serialVersionUID = 1L;
		

@Override
public Object calculate() throws Exception { 

	Query query = XPersistence.getManager() 
			.createQuery("select sum(ch.monto) from MovimientoCaja mc inner join mc.chequesPagos ch where "
			        		+ "mc.fecha = :fecha and"
			        		+ " ch.condicion = :condicion and"
			        		+ " mc.tipo = :tipoc"); 
			        query.setParameter("fecha", LocalDate.now());
			       	query.setParameter("condicion", "ENTREGADO");
			        query.setParameter("tipoc", "Registro_de_Pago" );
			        
			        BigDecimal totalEgresosCheques = (BigDecimal) query.getSingleResult();
			        return totalEgresosCheques == null ? BigDecimal.ZERO : totalEgresosCheques;        
		}

}
