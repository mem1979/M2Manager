package sta.gestion.neucentral.formateadores;

import javax.servlet.http.*;

import org.apache.commons.lang3.text.*;
import org.openxava.formatters.*;

public class Capitalizar implements IFormatter {

	   @SuppressWarnings("deprecation")
	@Override
	    public String format(HttpServletRequest request, Object string) {
	        if (string == null) return "";
	        return WordUtils.capitalizeFully(string.toString());
	    }

	    @SuppressWarnings("deprecation")
		@Override
	    public Object parse(HttpServletRequest request, String string) {
	        return string == null ? "" : WordUtils.capitalizeFully(string);
	    }
	}