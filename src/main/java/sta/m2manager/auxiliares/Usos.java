package sta.m2manager.auxiliares;

import javax.persistence.*;

import org.openxava.annotations.*;
import org.openxava.model.*;

import lombok.*;
import sta.m2manager.anotaciones.*;

@Entity
@Getter @Setter
public class Usos extends Identifiable {

	  @Mayuscula
	  @Required
	  @Column(length=60, nullable=false)
	  private String nombre;

}
