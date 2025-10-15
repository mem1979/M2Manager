package sta.gestion.neucentral.calculadores;

import static org.openxava.jpa.XPersistence.getManager;

import java.io.*;
import java.math.*;
import java.util.*;

import org.openxava.calculators.*;

import sta.gestion.neucentral.modelo.*;

public class CalculadorCostoPorUnidad  implements ICalculator {

	private static final long serialVersionUID = 1L;
	
	
	
///////////////////// Busca Articulo segun numeroProducto //////////////////////////
	
		
	@Override
	  public Object calculate() throws Exception {
		
		if(numeroProducto == null )return BigDecimal.ZERO;
		
		  Articulos articulo = getManager() // getManager() de XPersistence
	          .find(Articulos.class, numeroProducto); // Busca el producto
	
		  Properties properties= new Properties();
		    try {
			      properties.load(this.getClass().getResourceAsStream("/neucentral.properties"));
			  //    valor = new BigDecimal(properties.getProperty("valorDolar")); 
			    } catch (FileNotFoundException e) {
			      // TODO Auto-generated catch block
			      e.printStackTrace();
			    } catch (IOException e) {
			      // TODO Auto-generated catch block
			      e.printStackTrace();
			    }
		   
		      valor = new BigDecimal(properties.getProperty("valorDolar")); 
			  

				  /////////////////// condicionales para asignar el precio por unidad //////////////////////////	
		      
		      if (articulo.getDolar()==true ) {   
			 		return articulo.getCosto().multiply(valor);
			}
		      else   
			 		return articulo.getCosto();
			}
						      
	

/////////////////// get y set - declarados  //////////////////////////	 

  	    
	    private Integer numeroProducto;
	    	public Integer getNumeroProducto() {
	        return numeroProducto;
	    }
	    
	    public void setNumeroProducto(Integer numeroProducto) {
	         this.numeroProducto = numeroProducto;
	    }
	    
	    BigDecimal valor;
		public BigDecimal getValor() {
			return valor;
		}

		public void setValor(BigDecimal valor) {
			this.valor = valor;
		}
		
	
}


