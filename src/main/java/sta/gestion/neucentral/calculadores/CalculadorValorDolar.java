package sta.gestion.neucentral.calculadores;

import java.io.*;
import java.math.*;
import java.util.*;

import org.openxava.calculators.*;

public class CalculadorValorDolar implements ICalculator {
 
	private static final long serialVersionUID = 1L;

	public Object calculate() throws Exception {
		
		Properties properties= new Properties();
		
		    try {
			      properties.load(this.getClass().getResourceAsStream("/neucentral.properties"));
		  
		    } catch (FileNotFoundException e) {
		      // TODO Auto-generated catch block
		      e.printStackTrace();
		    } catch (IOException e) {
		      // TODO Auto-generated catch block
		      e.printStackTrace();
		    }
		   
			return new BigDecimal(properties.getProperty("valorDolar")); 
		    }
}
