package sta.gestion.neucentral.acciones;

import java.time.format.*;
import java.util.*;

import org.openxava.actions.*;
import org.openxava.model.*;
import org.openxava.util.*;
import org.openxava.validators.*;

import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.*;
import sta.gestion.neucentral.modelo.*;

public class AccionVentasImprimirPresupuesto extends JasperReportBaseAction  {
	
	private Ventas ventas;
	
	String strLogo = "/informes/LogoPircasindetalle.png";
	
	//		"/home/mmosquer/jvm/apache-tomcat-9.0.60/domains/sta-gestion.com/neucentral/WEB-INF/classes/informes/neulogo.png";
	
	

	@Override
	public void execute() throws Exception {
		System.out.println(strLogo);
		
		super.execute();
		addMessage("El Presupuesto se a generado Correctamente.printOK");
	}
	
	public Map<String, Object> getParameters() throws Exception  {
		Messages errors = MapFacade.validate("Ventas", getView().getValues());
		if (errors.contains()) throw new ValidationException();
		Map<String, Object> parameters = new HashMap<String, Object>();				
		parameters.put("logo",this.getClass().getResourceAsStream(strLogo));
		parameters.put("numero", String.format("%08d", getVentas().getNumero()));
		parameters.put("date", getVentas().getFecha().format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)));
		parameters.put("cliente", getVentas().getClientes().getNombre());
		parameters.put("direccion", getVentas().getClientes().getDirecionFactura());
		parameters.put("razonsocial", getVentas().getClientes().getRsocial());
		parameters.put("cp", getVentas().getClientes().getCodigoPostal());
		parameters.put("iva", getVentas().getClientes().getIva());
		parameters.put("cuit", getVentas().getClientes().getCuit()); 
		
		

		return parameters;
	}

	protected JRDataSource getDataSource() throws Exception {
		return   new JRBeanCollectionDataSource(getVentas().getDetalle());
}
	
	protected String getJRXML() {
		return "presupuestoNew.jrxml";
		//	return "../informes/presupuestoNew.jrxml";
			//	"/home/mmosquer/jvm/apache-tomcat-9.0.60/domains/sta-gestion.com/neucentral/WEB-INF/classes/informes/presupuestoNew.jrxml"; // In this way it's readed from classpath
	}
	
	private Ventas getVentas() throws Exception {
		if (ventas == null) {
			int numero = (int) getView().getValue("numero");
			ventas = Ventas.findByNumber(numero);
		}
		return ventas;
	}

	
}