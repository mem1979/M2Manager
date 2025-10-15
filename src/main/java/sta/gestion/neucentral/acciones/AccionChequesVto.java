package sta.gestion.neucentral.acciones;

import static java.time.temporal.ChronoUnit.DAYS;

import java.time.*;

import org.openxava.actions.*;

public class AccionChequesVto extends OnChangePropertyBaseAction {

@Override
	public void execute() throws Exception {
	
	//Fecha de Vto del Cheque Calculada
	LocalDate fechaVto = (LocalDate) getView().getValue("fechaVencimientoCalculada");

	//Dias entrel la Fecha Actual y la Fecha de Vto del Cheque
	long dias = DAYS.between(LocalDate.now(), fechaVto);
	
	//Evalua si el Cheque esta en cartera 
		if ("CARTERA".equalsIgnoreCase(getView().getValueString("condicion")))  
			if(Math.signum(dias) >= 0 && dias <=5) //Evalua si el Cheque no esta vencido y si no esta dentro de los proximo 5 dias a vencer
				addError("El Cheque esta Proximo a Vencer, dias restantes " +dias);
			else if (Math.signum(dias) == -1 ) //el cheque esta vencido
				addError("El Cheque esta VENCIDO");
		return;
	}

}
