package sta.gestion.neucentral.calculadores;

import static org.openxava.jpa.XPersistence.getManager;

import java.io.*;
import java.math.*;
import java.util.*;

import org.openxava.calculators.*;

import sta.gestion.neucentral.modelo.*;

public class calculadorDetalleArticulo implements ICalculator {

	private static final long serialVersionUID = 1L;
	
	
///////////////////// Busca Articulo segun numeroProducto //////////////////////////
		
	@Override
	  public Object calculate() throws Exception {
		if(numeroProducto == null) return "";
		
		  Articulos articulo = getManager() // getManager() de XPersistence
	          .find(Articulos.class, numeroProducto); // Busca el producto
	
///////////////////// optiene el valor del dolar actual //////////////////////////		  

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
		   
		      valor = new BigDecimal(properties.getProperty("valorDolar")); 

/////////////////// condicionales para asignar el detalle //////////////////////////	  
				 			 
		 if (articulo.getDolar()==true)
			 return articulo.getDescripcion() + "x "+articulo.getUnd() + "- u$s" +articulo.getCosto()+"/ TC=$" + valor  ;
			 return articulo.getDescripcion();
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

