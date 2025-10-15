package sta.gestion.neucentral.calculadores;


import static org.openxava.jpa.XPersistence.getManager;

import java.io.*;
import java.math.*;
import java.util.*;

import org.openxava.calculators.*;

import lombok.*;
import sta.gestion.neucentral.modelo.*;

@Getter @Setter

public class CalculadorPrecioPorUnidad implements ICalculator {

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
			  
			 
		 if (articulo.getDolar()==true && lista == 1) {   
			 		return articulo.getLista1().multiply(valor);
			}
		 else if (articulo.getDolar()==true && lista == 2) {   
			 		return articulo.getLista2().multiply(valor);
			}
		 else if (lista == 1 && articulo.getDolar()==false) {
			    	return articulo.getLista1();
		 	}
		 else if (lista == 2 && articulo.getDolar()==false) {
		      		return articulo.getLista2();
		    }	   		  
		 else  return BigDecimal.ZERO;
			}

/////////////////// get y set - declarados  //////////////////////////	 

        private int lista; 
	        public int getLista() {
	        return lista;
	    }
	    
	    public void setLista(int lista) {
	        this.lista = lista;
	    }

	    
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
