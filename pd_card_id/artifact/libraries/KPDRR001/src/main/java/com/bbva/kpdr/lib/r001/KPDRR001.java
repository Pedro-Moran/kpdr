package com.bbva.kpdr.lib.r001;

import com.bbva.kpdr.dto.cards.Card;


/**
 * The  interface KPDRR001 class...
 */
public interface KPDRR001 {

	/**
	 * The execute method...
	 */
	Card executeGetCardDetail(String cardId, String expands, String customerId);


}
