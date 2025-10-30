package sta.m2manager.modelo;

import javax.persistence.*;

import org.openxava.annotations.*;
import org.openxava.model.*;

import lombok.*;
import sta.m2manager.anotaciones.*;
import sta.m2manager.embebidas.*;


@View(name= "VerMapa",
members = "direccion"
)

@Entity
@Getter @Setter
public class Clientes extends Identifiable{
	
	    @Capitalizar
	    @Required
	    @DisplaySize(40)
	    private String nombres;

	    @Capitalizar
	    @Required
	    @DisplaySize(40)
	    @Column(length = 30)
	    private String apellido;

	 
	    @DisplaySize(40)   
	    @MiLabel(medida = "extra", negrita = true, recuadro = true, icon = "account-box")
	    @Depends("nombres, apellido")
	    	public String getApellidoNombre() {
	    	    return apellido + ", " + nombres;
	    	}

	    
	    @Mask("00-00000000-0")
		private String cuil; // Código Único de Identificación Laboral

	    @Embedded
	    @ReferenceView(forViews="VerMapa", value="VerMapa")
	    private Direccion direccion;


	    @Embedded
	    private DatosContacto contacto;

}
