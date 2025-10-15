package sta.gestion.neucentral.calculadores;

import java.math.*;
import java.time.*;

import javax.persistence.*;

import org.openxava.calculators.*;
import org.openxava.jpa.*;

public class CalculadorTotalIngresosChequesHoy implements ICalculator {
	
	
	private static final long serialVersionUID = 1L;
		

@Override
public Object calculate() throws Exception { 

	Query query = XPersistence.getManager() 
			.createQuery("select sum(ch.monto) from MovimientoCaja mc inner join mc.chequesCobros ch where "
			        		+ "mc.fecha = :fecha and"
			        		+ " ch.condicion IN ('CARTERA', 'DEPOSITADO', 'ENTREGADO') and"
			        		+ " mc.tipo = :tipoc"); 
			        query.setParameter("fecha", LocalDate.now());
			   //    	query.setParameter("condicionList", "CARTERA","DEPOSITADO","ENTREGADO");
			        query.setParameter("tipoc", "Registro_de_Cobro" );
			        
			        BigDecimal totalIngresosCheques = (BigDecimal) query.getSingleResult();
			        return totalIngresosCheques == null ? BigDecimal.ZERO : totalIngresosCheques;        
		}

}
