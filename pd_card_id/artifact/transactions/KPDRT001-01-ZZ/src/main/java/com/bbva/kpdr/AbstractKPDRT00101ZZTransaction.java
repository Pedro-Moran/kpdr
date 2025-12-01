package com.bbva.kpdr;

import com.bbva.elara.transaction.AbstractTransaction;
import com.bbva.kpdr.dto.cards.Card;

/**
 * In this class, the input and output data is defined automatically through the setters and getters.
 */
public abstract class AbstractKPDRT00101ZZTransaction extends AbstractTransaction {

	public AbstractKPDRT00101ZZTransaction(){
	}


	/**
	 * Return value for input parameter cardId
	 */
	protected String getCardid(){
		return (String)this.getParameter("cardId");
	}

	/**
	 * Return value for input parameter customerId
	 */
	protected String getCustomerid(){
		return (String)this.getParameter("customerId");
	}

	/**
	 * Return value for input parameter expand
	 */
	protected String getExpand(){
		return (String)this.getParameter("expand");
	}

	/**
	 * Set value for Card output parameter card
	 */
	protected void setCard(final Card field){
		this.addParameter("card", field);
	}
}
