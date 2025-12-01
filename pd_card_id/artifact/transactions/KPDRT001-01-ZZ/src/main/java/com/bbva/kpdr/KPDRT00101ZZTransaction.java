package com.bbva.kpdr;

import com.bbva.elara.domain.transaction.Advice;
import com.bbva.elara.domain.transaction.Severity;
import com.bbva.kpdr.lib.r001.KPDRR001;

/**
 * Retrieves the data of a client's card
 *
 */
public class KPDRT00101ZZTransaction extends AbstractKPDRT00101ZZTransaction {

	/**
	 * The execute method...
	 */
	@Override
	public void execute() {
		KPDRR001 kpdrR001 = this.getServiceLibrary(KPDRR001.class);
		
		this.setCard(kpdrR001.executeGetCardDetail(getCardid(), this.getExpand(), this.getCustomerid()));
		
		setSeverity(this.getAdvice());
	}

	private void setSeverity(Advice advice) {
		if(advice != null) {
			setSeverity(Severity.ENR);
		}
	}
}