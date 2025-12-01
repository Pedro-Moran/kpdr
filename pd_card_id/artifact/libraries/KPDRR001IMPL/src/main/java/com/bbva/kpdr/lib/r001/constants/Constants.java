package com.bbva.kpdr.lib.r001.constants;

public class Constants {

	private Constants() {
		// Ocultar error Major
	}

	//ERRORES
	public static final String INPUT_PARAMETERS_ERROR = "KPDR00000001";
	
	//QUERYS
	public static final String QUERY_BALANCES = "kpdr001.query_select_balances";
	public static final String QUERY_CARDS = "kpdr001.query_select_cards";
	
	public static final String COMA = ",";
	
	public static final String FEES = "FEE";
	public static final String RATES = "RATE";
	
	public static final String AMOUNT = "AMOUNT";
	public static final String PERCENTAGE = "PERCENTAGE";
	public static final String DEBIT_CARD = "DEBIT_CARD";
	public static final String DEBIT = "DEBIT";
	public static final String CREDIT_CARD = "CREDIT_CARD";
	public static final String CREDIT = "CREDIT";
	public static final String PREPAID_CARD = "PREPAID_CARD";
	public static final String PREPAID = "PREPAID";
	public static final String VIRTUAL_CARD = "VIRTUAL_CARD";
	public static final String VIRTUAL = "VIRTUAL";

	public static final String AVAILABLE_CURRENT = "AVAILABLE_CURRENT";
	public static final String AVAILABLE_POSTED = "AVAILABLE_POSTED";
	public static final String AVAILABLE_PENDING = "AVAILABLE_PENDING";
	public static final String DISPOSED_CURRENT = "DISPOSED_CURRENT";
	public static final String DISPOSED_POSTED = "DISPOSED_POSTED";
	public static final String DISPOSED_PENDING = "DISPOSED_PENDING";

	public static final String BALANCE_AVAILABLE = "available";
	public static final String BALANCE_DISPOSED = "disposed";
	
	public static final String BALANCE_PENDING = "pend";
	public static final String BALANCE_POSTED = "post";
	public static final String BALANCE_CURRENT = "curr";
	
	public static final String CHANGE_GLOBAL = "kpdr.changeGlobal";
	public static final String NO = "N";
	public static final String COUNTRYCODE = "kpdr.country";
	public static final String ENTITYCODE = "kpdr.entity";
	public static final String BASE_CODE = "B64URL";
	public static final String TOKENIZED_APP_NAME = "criptografia.credential.appName";
	public static final String TOKENIZED_TYPE = "criptografia.credential.type";
	public static final String TOKENIZED_ORIGIN = "criptografia.credential.origin";
	public static final String TOKENIZED_ENDPOINT = "criptografia.credential.endpoint";
	
	public static final String CONS_HEAD_ACCEPT = "application/json";
	
	public static final String HAVE_TOKENIZE = "mustTokenized";
	public static final String TOKENIZE_RESPONSE = "kpdr.mustTokenizeResponse";
	public static final String APPLY_ENCRYPTED = "kpdr.applyEncrypted";
	
	public static final String IMAGE_ID_BACK = "BACK_CARD";
	public static final String IMAGE_NAME_BACK = "BACK FACE CARD";
	public static final String IMAGE_ID_FRONT = "FRONT_CARD";
	public static final String IMAGE_NAME_FRONT = "FRONT FACE OF THE CARD";
	
	public static final String BIN = "bin";
	public static final String COUNTRY = "country";
	public static final String CODPROD = "codProd";
	public static final String ISBACK = "isBackImage";
	public static final String PG = "pg";
	public static final String CARDS = "cards";	
	public static final String URL = "url";
	public static final String ID = "id";
	public static final String DATA = "data";
	public static final String VALUE = "value";
	public static final String KEY = "key";
	public static final String TYPE = "type";
	public static final String TOTALS_INFO = "totalsInfo";
	public static final String X_API_KEY= "kpdr.x-api-key";
	public static final String TYPES_PARTICIPANTS = "kpdr.participantsRelationship";
	public static final String CARD_ID_LOCAL = "kpdr.cardIdLocal";
	public static final String APPLY_MASK = "kpdr.applyMask";
	public static final String APPLY_COUNTRY = "kpdr.country";
	public static final String LOCAL_MASK = "kpdr.localMask";
	public static final String UNDERSCORE = "_";
	public static final String CARDS_TOTALS = "kpdr.cardsTotals";
	public static final String YES = "Y";
	public static final String COEXISTENCE = "kpdr.coexistenceMethodInKSANRE01";
	public static final String CONTRACTTYPE= "*";

	public static final String OPERATION_DO = "operation=DO";
	public static final String ORIGIN = ";origin=";
	public static final String ENDPOINT = ";endpoint=";
	public static final String SECURITY_LEVEL = ";securityLevel=5";
	public static final String TYPE_DO = ";type=";

    public static final String APPLY_HOLDER_NAME_MASK = "kpdr.applyHolderNameMask";
    public static final String HOLDER_NAME_MASK = "********";
}
