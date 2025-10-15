package sta.gestion.neucentral.calculadores;

import javax.persistence.*;

import org.openxava.calculators.*;
import org.openxava.jpa.*;

public class CalculadorTotalPedidos implements ICalculator {
	private static final long serialVersionUID = 1L;
		
Integer numeroArticulo;
	
@Override
public Object calculate() throws Exception { 
	Query query = XPersistence.getManager() 
			.createQuery("select sum(d.cantidadStock) from Compras c inner join c.detalle d inner join d.articulos a where "
			        		+ "a.numero = :numero"); 
					query.setParameter("numero", numeroArticulo);
						       		        
			 query.getSingleResult();
			 return query.getSingleResult();}
}