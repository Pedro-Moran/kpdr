package com.bbva.kpdr.lib.r001.impl.utils;

import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

import com.bbva.kpdr.lib.r001.constants.Enums;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.bbva.kpdr.lib.r001.constants.Constants;
import com.bbva.ksmk.dto.caas.CredentialsDTO;
import com.bbva.ksmk.dto.caas.InputDTO;
import com.bbva.ksmk.dto.caas.OutputDTO;
import com.bbva.ksmk.lib.r002.KSMKR002;

public class Utils {
	
	private static final Logger LOGGER = LoggerFactory.getLogger(Utils.class);
	
	public String encryptionUtility(String param, String appName, String operation, KSMKR002 ksmkR002, int option) {
		String response = null;
		LOGGER.info("ONE TO ONE - Param: {} and operation: {}", param, operation);
		
		// En KSMK se coge password generico al enviar null
		List<InputDTO> listEncode = new ArrayList<>();
		CredentialsDTO credentials = new CredentialsDTO(appName, null, "");
		if(option==1) {
			listEncode.add(new InputDTO(Base64.getUrlEncoder().encodeToString(param.getBytes()), Constants.BASE_CODE));
		}else {
			listEncode.add(new InputDTO(param, Constants.BASE_CODE));
		}
		
		List<OutputDTO> tokens = ksmkR002.executeKSMKR002(listEncode, "", operation, credentials);
		
		if (tokens != null && !tokens.isEmpty()) {
			LOGGER.info("Tokens size: {} and Params size: {}, debe ser igual", tokens.size(), 1);
			for(OutputDTO token : tokens) {
				if(option==1) {
					response = token.getData();
				}else {
					response = new String(Base64.getUrlDecoder().decode(token.getData()));
				}
			}
		}
		
		LOGGER.info("Response encryptionUtility: {}", response);
		return response;
	}
	
	public String applyMask(String id, String localMask) {
	    LOGGER.info("** Aplica mascara {}", localMask);
	    
	    StringBuilder sb = new StringBuilder();
	    for (int i = 0; localMask != null && i < localMask.length() && i < id.length(); i++) {
	      if (localMask.charAt(i) == 'X') {
	        sb.append(id.charAt(i));
	      }else if (localMask.charAt(i) == 'D') {
	    	  sb.append(id.charAt(i)+"00");
	      }
	    }
	    return sb.toString();
	 }

	public static String validEnum (String key, String countryKey) {
		LOGGER.info("Llave valor enum: {}", key);
		LOGGER.info("Llave país valor enum: {}", countryKey);

		String support = null;
		for(Enums enumx : Enums.values()){
			if(enumx.name().equals(key) || enumx.name().equals(countryKey)){
				support = enumx.getDescription();
				break;
			}
		}
		return support;
	}

}
