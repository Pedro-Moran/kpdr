package com.bbva.kpdr.lib.r001.impl;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import com.bbva.apx.exception.db.NoResultException;
import com.bbva.kpdr.dto.cards.relatedcontracts.RelatedContract;
import com.bbva.kpdr.lib.r001.constants.Enums;

import com.bbva.ksan.dto.ce01.Contract;
import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.CollectionUtils;
import org.springframework.web.client.RestClientException;

import com.bbva.apx.exception.business.BusinessException;
import com.bbva.apx.exception.io.network.TimeoutException;
import com.bbva.kcmc.dto.cardconditions.ItemizeFeeRate;
import com.bbva.kcog.dto.c006.EntityDTO;
import com.bbva.kcog.dto.c007.BranchDTO;
import com.bbva.kpdr.dto.cards.Amount;
import com.bbva.kpdr.dto.cards.AvailableBalance;
import com.bbva.kpdr.dto.cards.BalanceAmount;
import com.bbva.kpdr.dto.cards.Bank;
import com.bbva.kpdr.dto.cards.Branch;
import com.bbva.kpdr.dto.cards.BrandAssociation;
import com.bbva.kpdr.dto.cards.Card;
import com.bbva.kpdr.dto.cards.CardType;
import com.bbva.kpdr.dto.cards.CreditCard;
import com.bbva.kpdr.dto.cards.Currency;
import com.bbva.kpdr.dto.cards.DebitCard;
import com.bbva.kpdr.dto.cards.DisposedBalance;
import com.bbva.kpdr.dto.cards.Fee;
import com.bbva.kpdr.dto.cards.FeeType;
import com.bbva.kpdr.dto.cards.Format;
import com.bbva.kpdr.dto.cards.GrantedCredit;
import com.bbva.kpdr.dto.cards.Image;
import com.bbva.kpdr.dto.cards.ItemizeFee;
import com.bbva.kpdr.dto.cards.ItemizeFeeUnit;
import com.bbva.kpdr.dto.cards.ItemizeFeeUnitAmount;
import com.bbva.kpdr.dto.cards.ItemizeFeeUnitPercentage;
import com.bbva.kpdr.dto.cards.ItemizeRate;
import com.bbva.kpdr.dto.cards.ItemizeRateAmount;
import com.bbva.kpdr.dto.cards.ItemizeRatePercentage;
import com.bbva.kpdr.dto.cards.ItemizeRateUnit;
import com.bbva.kpdr.dto.cards.LocalCurrencyEquivalent;
import com.bbva.kpdr.dto.cards.NextFinancialStatement;
import com.bbva.kpdr.dto.cards.NumberType;
import com.bbva.kpdr.dto.cards.PaymentType;
import com.bbva.kpdr.dto.cards.PendingBalance;
import com.bbva.kpdr.dto.cards.PhysicalSupport;
import com.bbva.kpdr.dto.cards.PostedBalance;
import com.bbva.kpdr.dto.cards.PrepaidCard;
import com.bbva.kpdr.dto.cards.VirtualCard;
import com.bbva.kpdr.dto.cards.Product;
import com.bbva.kpdr.dto.cards.Rate;
import com.bbva.kpdr.dto.cards.RealTimeCard;
import com.bbva.kpdr.dto.cards.Reason;
import com.bbva.kpdr.dto.cards.Status;
import com.bbva.kpdr.dto.cards.SubProduct;
import com.bbva.kpdr.lib.r001.constants.CBalances;
import com.bbva.kpdr.lib.r001.constants.CCards;
import com.bbva.kpdr.lib.r001.constants.Constants;
import com.bbva.kpdr.lib.r001.impl.utils.Utils;
import com.bbva.ksan.dto.c008.out.ContractRelationship;
import com.bbva.ksan.dto.c008.out.ContractRelationshipDetail;
import com.bbva.ksan.dto.c800.pagination.PaginationIn;
import com.bbva.ksan.dto.ce01.ContractOut;
import com.bbva.ksan.dto.ce01.RepresentationDetail;
import com.bbva.ksan.dto.ce02.ContractParticipant;
import com.bbva.ksan.dto.ce02.ParticipantRelationship;

/**
 * The KPDRR001Impl class...
 */
public class KPDRR001Impl extends KPDRR001Abstract {

	private static final Logger LOGGER = LoggerFactory.getLogger(KPDRR001Impl.class);

	/**
	 * The execute method...
	 */
	@Override
	public Card executeGetCardDetail(String cardId, String expands, String customerId) {
		LOGGER.info("KPDRR001 CardId -> {}, expands -> {}", cardId, expands);
		LOGGER.info("KPDRR001 CustomerId -> {}", customerId);

		if (StringUtils.isBlank(cardId) || StringUtils.isBlank(customerId)) {
			LOGGER.info("KPDRR001 -- No tenemos datos de entrada obligatorios");
			this.addAdvice(Constants.INPUT_PARAMETERS_ERROR);
			return null;
		}
		String cardIdGlobal = obtieneGlobal(cardId);
		Card card = new Card();

		String totals = applicationConfigurationService.getProperty(Constants.TOTALS_INFO);
		LOGGER.info("TotalsInfo: {}", totals);

		if (applicationConfigurationService.getDefaultProperty(Constants.TOTALS_INFO, "FALSE").equalsIgnoreCase("TRUE")) {
			return executeTotals(cardIdGlobal, customerId, expands, cardId);
		}

		card.setId(cardIdGlobal);
		infoCardIdLocal(card,cardId);
		//Llama a las KSAN

		String cardIdGlobalToken = obtieneGlobalTokenizado(cardId);

		ContractOut ksanOut = this.callKSANRE01(cardIdGlobalToken, customerId);
		LOGGER.info("ksanRE01 salida KSAN -> {}", ksanOut);

		// Llama a KCMC
		com.bbva.kcmc.dto.cardconditions.Card kcmcOut = kcmcR001.executeGetCard(cardIdGlobal);
		LOGGER.info("KPDRR001 salida KCMC -> {}", kcmcOut);

		String holderName = obtencionHolderName(cardIdGlobalToken);

		if (!compruebaKSANKCMC(ksanOut, kcmcOut)) {
			LOGGER.info("KPDRR001 -- Errores en la obtención de datos de libs -> {}", this.getAdviceList());
			this.getAdviceList().clear();

			return executeTotals(cardIdGlobal, customerId, expands, cardId);
		}

		// Llama a BBDD
		Map<String, Object> mapCardIn = new HashMap<>();
		mapCardIn.put("cardId", cardIdGlobal);

		Map<String, Object> mapCardOut ;
		try {
			LOGGER.info(Constants.QUERY_CARDS+"   jdbcUtils in: {}", mapCardIn);
			mapCardOut = this.jdbcUtils.queryForMap(Constants.QUERY_CARDS, mapCardIn);
			LOGGER.info("jdbcUtils mapCardOut: {}", mapCardOut);
		} catch (NoResultException e) {
			LOGGER.info("KPDRR001 -- No tenemos datos en bbdd para el cardId");
			//VARIABLE PARA CONTINUAR EL FLUJO O IR A TOTALES SI LA TABLA T_KPDR_CARDS NO TIENE INFORMACION
			String noCardsTotals = this.applicationConfigurationService.getDefaultProperty(Constants.CARDS_TOTALS,
					Constants.YES);
			LOGGER.info("noCardsTotals: {}", noCardsTotals);
			if (StringUtils.equalsIgnoreCase(noCardsTotals,Constants.YES)){
				return executeTotals(cardIdGlobalToken, customerId, expands, cardId);
			}
			mapCardOut = new HashMap<>();
		}

		LOGGER.info("KPDRR001 salida BBDD cards -> {}", mapCardOut);

		LOGGER.info(Constants.QUERY_BALANCES+"   jdbcUtils in: {}", mapCardIn);
		List<Map<String, Object>> mapBalancesOut = this.jdbcUtils.queryForList(Constants.QUERY_BALANCES, mapCardIn);
		LOGGER.info("KPDRR001 salida BBDD balances -> {}", mapBalancesOut);

		RealTimeCard realTime = this.kpdrRX01.executeGetRealTimeCard(cardIdGlobal, customerId, expands);
		LOGGER.info("KPDRR001 salida multipais realTime -> {}", realTime);

		if (!this.getAdviceList().isEmpty()) {
			LOGGER.info("KPDRR001 -- Errores en la obtencion de datos calientes -> {}", this.getAdvice().getCode());
			return null;
		}

		if (realTime == null)
			realTime = new RealTimeCard();
		mapCardAgreement(cardIdGlobal, card);

		mapeoCard(card, ksanOut, kcmcOut, mapCardOut, mapBalancesOut, realTime, holderName);

		// Llamada a los expands Indicators, Activations, PaymentMethods y RelatedContracts
		card.setIndicators(realTime.getIndicators());
		card.setActivations(realTime.getActivations());
		card.setPaymentMethods(realTime.getPaymentMethods());
		card.setRelatedContracts(setRelatedContracts(realTime.getRelatedContracts()));

		LOGGER.info("KPDR Salida card -> {}", card);
		return card;

	}


	private List<RelatedContract> setRelatedContracts(List<RelatedContract> relatedContracts) {
		LOGGER.info("KPDRR001 -- setRelatedContracts -> {}", relatedContracts);
		if(relatedContracts != null && !relatedContracts.isEmpty()) {
			// bugfix/GLOBALRH-7947 - -se agrega validación para encriptar los contratos relacionados de salida
			String tokenizeResponse = this.applicationConfigurationService.getDefaultProperty(Constants.TOKENIZE_RESPONSE, "false");
			LOGGER.info("KPDRR001 tokenizeResponse -> {}", tokenizeResponse);
			if (tokenizeResponse != null && tokenizeResponse.equalsIgnoreCase("true")) {
				LOGGER.info("KPDRR001 se tokenizaran los contratos relacionados en la salida");
				setRelatedContractsEncrypted(relatedContracts);
			}
		}

		return relatedContracts;
	}

	private void setRelatedContractsEncrypted(List<RelatedContract> relatedContracts) {
		String appName = applicationConfigurationService.getProperty(Constants.TOKENIZED_APP_NAME);
		String[] context = new String[] { Constants.OPERATION_DO,Constants.TYPE_DO,
				this.applicationConfigurationService.getProperty(Constants.TOKENIZED_TYPE), Constants.ORIGIN,
				this.applicationConfigurationService.getProperty(Constants.TOKENIZED_ORIGIN), Constants.ENDPOINT,
				this.applicationConfigurationService.getProperty(Constants.TOKENIZED_ENDPOINT), Constants.SECURITY_LEVEL };
		for (RelatedContract relatedContract : relatedContracts) {
			relatedContract.setId(new Utils().encryptionUtility(relatedContract.getId(), appName, StringUtils.join(context), ksmkR002, 1));
			relatedContract.getContractDetails().getInternalContract().setContractId(new Utils().encryptionUtility(relatedContract.getContractDetails().getInternalContract().getContractId(), appName, StringUtils.join(context), ksmkR002, 2));
			LOGGER.info("KPDRR001 -- contrato relacionado encriptado -> {}", relatedContract.getId());
			LOGGER.info("KPDRR001 -- contrato interno encriptado -> {}", relatedContract.getContractDetails().getInternalContract().getContractId());
		}
	}


	private ContractOut callKSANRE01(String globalContractId, String profileId) {
		LOGGER.info("START: callKSANRE01 executeGetContractCoexistence");
		ContractOut contractOut = null;
		if (Constants.YES.equals(this.applicationConfigurationService.getDefaultProperty(Constants.COEXISTENCE, Constants.NO))) {
			Contract contract = new Contract();
			contract.setGlobalContractId(globalContractId);
			contract.setProfileId(profileId);
			contractOut = ksanRE01.executeGetContractCoexistence(contract);
		} else {
			contractOut = ksanRE01.executeGetContract(globalContractId, profileId, null, null);
		}
		LOGGER.info("contractOut: {}", contractOut);
		LOGGER.info("EXIT: callKSANRE01 executeGetContractCoexistence");
		return contractOut;
	}

	private Card executeTotals(String cardIdGlobal, String customerId, String expands, String cardId) {
		Card card = this.kpdrRX01.executeGetCard(cardIdGlobal, customerId, expands);
		LOGGER.info("executeTotals resultados -> {}", card);
		if (card == null)
			return card;

        if(this.applicationConfigurationService.getDefaultProperty(Constants.APPLY_HOLDER_NAME_MASK, Constants.NO).equals(Constants.YES)) {
            infoHolderNameMasked(card);
        }
		infoCardIdLocal(card,cardId);

		card.setImages(mapeoImage(CollectionUtils.isEmpty(card.getImages()) ? null : card.getImages().get(0).getUrl()));
		card.setRelatedContracts(setRelatedContracts(card.getRelatedContracts()));
		return card;
	}

	private void infoHolderNameMasked(Card card) {
        if(card.getCardType() != null){
            if(card.getCardType().getCreditCard() != null && StringUtils.isNotBlank(card.getCardType().getCreditCard().getHolderName())){
                card.getCardType().getCreditCard().setHolderName(Constants.HOLDER_NAME_MASK);
            }
            if(card.getCardType().getDebitCard() != null && StringUtils.isNotBlank(card.getCardType().getDebitCard().getHolderName())){
                card.getCardType().getDebitCard().setHolderName(Constants.HOLDER_NAME_MASK);
            }
            if(card.getCardType().getPrepaidCard() != null && StringUtils.isNotBlank(card.getCardType().getPrepaidCard().getHolderName())){
                card.getCardType().getPrepaidCard().setHolderName(Constants.HOLDER_NAME_MASK);
            }
            if(card.getCardType().getVirtualCard() != null && StringUtils.isNotBlank(card.getCardType().getVirtualCard().getHolderName())){
                card.getCardType().getVirtualCard().setHolderName(Constants.HOLDER_NAME_MASK);
            }
        }
	}

	private void mapCardAgreement(String cardIdGlobal, Card card) {
		ContractRelationshipDetail contractRelationshipDetail = callKSANR008(cardIdGlobal);
		if (contractRelationshipDetail != null && contractRelationshipDetail.getContractRelationships() != null
				&& !contractRelationshipDetail.getContractRelationships().isEmpty()) {
			String contract = contractRelationshipDetail.getContractRelationships().get(0).getContractId();

			LOGGER.info("contractGlobal -> {}", contract);

			if(Boolean.TRUE.equals(Boolean.valueOf(this.applicationConfigurationService.getProperty(Constants.APPLY_MASK)))){

				String country = this.applicationConfigurationService.getProperty(Constants.APPLY_COUNTRY);
				String localMask = this.applicationConfigurationService.getProperty(Constants.LOCAL_MASK);

				String contractNonCountry = contract.substring(country.length(), contract.length());
				contract = new Utils().applyMask(contractNonCountry, localMask);
				LOGGER.info("contractLocal -> {}", contract);
			}

			if (Boolean.parseBoolean(this.applicationConfigurationService.getProperty(Constants.APPLY_ENCRYPTED))) {
				String appName = applicationConfigurationService.getProperty(Constants.TOKENIZED_APP_NAME);
				String[] context = new String[] { Constants.OPERATION_DO,Constants.TYPE_DO,
						this.applicationConfigurationService.getProperty(Constants.TOKENIZED_TYPE), Constants.ORIGIN,
						this.applicationConfigurationService.getProperty(Constants.TOKENIZED_ORIGIN), Constants.ENDPOINT,
						this.applicationConfigurationService.getProperty(Constants.TOKENIZED_ENDPOINT), Constants.SECURITY_LEVEL };

				contract = new Utils().encryptionUtility(contract, appName, StringUtils.join(context), ksmkR002, 1);
				LOGGER.info("**contractLocal - despues de encriptar: {} ", contract);
			}
			card.setCardAgreement(contract);
		}
	}

	private ContractRelationshipDetail callKSANR008(String cardId) {
		ContractRelationship request = new ContractRelationship();
		request.setRelatedId(cardId);
		LOGGER.info("KSANR008 request -> {}", request);

		PaginationIn paginationIn = new PaginationIn();
		paginationIn.setPageSize(50L);
		paginationIn.setPaginationKey("1");

		ContractRelationshipDetail response = ksanR008.executeGetMainRelatedContractList(request, paginationIn);
		this.getAdviceList().clear();
		LOGGER.info("KSANR008 response -> {}", response);

		return response;
	}

	private boolean compruebaKSANKCMC(ContractOut ksanOut, com.bbva.kcmc.dto.cardconditions.Card kcmcOut) {
		if (ksanOut == null || kcmcOut == null) {
			return false;
		}

		if (StringUtils.isBlank(ksanOut.getMainRepresentationId()) || ksanOut.getRepresentationDetailList() == null
				|| ksanOut.getRepresentationDetailList().isEmpty() || ksanOut.getProductDetail() == null) {
			LOGGER.info("KPDRR001 -- Errores en la obtencion de datos obligatorios en alpha");
			return false;
		}
		this.getAdviceList().clear();

		return true;
	}

	private void mapeoCard(Card card, ContractOut ksanOut, com.bbva.kcmc.dto.cardconditions.Card kcmcOut,
			Map<String, Object> mapCardOut, List<Map<String, Object>> mapBalancesOut, RealTimeCard realTime,
			String holderName) {
		LOGGER.info("mapeoCard");
		String countryCode = this.applicationConfigurationService.getProperty(Constants.COUNTRYCODE);

		mapeoCardNumberTypeFormat(ksanOut,realTime,countryCode,card);
		mapeoCardProduct(ksanOut,card);

		if (!compruebaKCMCRealtime(kcmcOut, realTime, mapBalancesOut)) {
			addAdvice(Constants.INPUT_PARAMETERS_ERROR);
			return;
		}

		mapeoCardType(card, kcmcOut, mapBalancesOut, realTime, holderName);
		mapeoCardBrandAssociation(kcmcOut, countryCode, card);
		mapeoCardCurrencies(ksanOut, mapCardOut, card);
		mapeoStatus(card, kcmcOut, realTime);
		mapeoBank(card, ksanOut);

		card.setAlias((String) this.chooseFieldRealTime(ksanOut.getContractAliasName(), realTime.getAlias()));
		card.setExpirationDate((Date) this.chooseFieldRealTime(kcmcOut.getExpirationDate(),realTime.getExpirationDate()));
		card.setCutOffDate((Date) this.chooseFieldRealTime(kcmcOut.getCutOffDate(), realTime.getCutOffDate()));
		card.setCutOffDay(kcmcOut.getCutOffDay());
		if (StringUtils.isNotBlank(ksanOut.getEntryIntoForceDate())) {
			card.setOpeningDate(Timestamp.valueOf(ksanOut.getEntryIntoForceDate()));
		}

		card.setActivationDate(kcmcOut.getActivationDate());
		card.setIssueDate(kcmcOut.getIssueDate());
		card.setImages(mapeoImage((String) this.chooseFieldRealTime(mapCardOut.get(CCards.IMAGE.getDescription()),
				(CollectionUtils.isEmpty(realTime.getImages()) ? null : realTime.getImages().get(0).getUrl()))));
		mapeoRatesFees(card, kcmcOut.getItemizeFeesRates(), realTime);

		card.setIsBusiness(kcmcOut.getIsBusiness());
		mapeoFinancialStatment(card, kcmcOut);

		card.setActivationMethod(kcmcOut.getActivationMethod());
	}

	private void mapeoCardNumberTypeFormat(ContractOut ksanOut, RealTimeCard realTime, String countryCode, Card card) {
		LOGGER.info("mapeoCardNumberTypeFormat");
		NumberType numberType = new NumberType();
		List<Format> formats = new ArrayList<>();
		for (RepresentationDetail contract : ksanOut.getRepresentationDetailList()) {
			LOGGER.info("CustView: {}", contract.getCustView());
			LOGGER.info("MainRepresentationId: {}", ksanOut.getMainRepresentationId());
			if (contract.getCustView().equalsIgnoreCase(ksanOut.getMainRepresentationId())) {
				LOGGER.info("mapeoCardNumberTypeFormat IF: {}", contract);
				card.setNumber(contract.getCustView());
				numberType.setId(contract.getContractType());
				numberType.setDescription(Utils.validEnum(numberType.getId(), numberType.getId().concat(Constants.UNDERSCORE).concat(countryCode)));
			} else {
				Format format = new Format();
				NumberType secnumberType = new NumberType();
				secnumberType.setId(contract.getContractType());
				secnumberType.setDescription(Utils.validEnum(secnumberType.getId(),
						secnumberType.getId().concat(Constants.UNDERSCORE).concat(countryCode)));

				format.setNumber(contract.getCustView());
				format.setNumberType(secnumberType);
				formats.add(format);
				LOGGER.info("formats: {}", formats);
			}
		}

		card.setNumberType(numberType);
		LOGGER.info("mapeoCardNumberTypeFormat card: {}", card);
		if (!formats.isEmpty()){
			LOGGER.info("formats: {}", formats);
			LOGGER.info("realTime.getFormats(): {}", realTime.getFormats());
			card.setFormats((List<Format>) this.chooseFieldRealTime(formats, realTime.getFormats()));
		}else{
			LOGGER.info("realTime.getFormats(): {}", realTime.getFormats());
			card.setFormats(realTime.getFormats());
		}
		LOGGER.info("mapeoCardNumberTypeFormat card out: {}", card);
	}

	private void mapeoCardProduct(ContractOut ksanOut, Card card) {
		LOGGER.info("mapeoCardProduct ksanOut: {}", ksanOut);
		Product prod = new Product();
		prod.setId(ksanOut.getProductDetail().getCommercialProduct());
		prod.setName(ksanOut.getProductDetail().getProductName());
		if (StringUtils.isNotBlank(ksanOut.getProductDetail().getProductId())) {
			SubProduct subProd = new SubProduct();
			subProd.setId(ksanOut.getProductDetail().getProductId());
			subProd.setName(ksanOut.getProductDetail().getProductDesc());
			prod.setSubProduct(subProd);
		}
		card.setProduct(prod);
		LOGGER.info("mapeoCardProduct out: {}", card);
	}

	private void mapeoCardBrandAssociation(com.bbva.kcmc.dto.cardconditions.Card kcmcOut, String countryCode, Card card) {

		if (StringUtils.isNotBlank(kcmcOut.getBrandAssociationId())) {
			BrandAssociation brand = new BrandAssociation();
			String brandId = kcmcOut.getBrandAssociationId();
			if (kcmcOut.getBrandAssociationId().length() < 2) {
				brandId = "0".concat(brandId);
			}
			switch (brandId) {
				case "01":
					brandId = "VISA";
					break;
				case "02":
					brandId = "MASTER_CARD";
					break;
				case "03":
					brandId = "AMERICAN_EXPRESS";
					break;
				case "00":
					// No informar el valor "00"
					brandId = "";
					break;
				default:
					if (brandId.length() < 2) {
						brandId = "0".concat(brandId);
					}
					break;
			}
			if (StringUtils.isNotBlank(brandId)) {
				brand.setId(brandId);
				brand.setDescription(Utils.validEnum(brand.getId(),
						brand.getId().concat(Constants.UNDERSCORE).concat(countryCode)));
				card.setBrandAssociation(brand);
			}
		}
	}

	private void mapeoCardCurrencies(ContractOut ksanOut, Map<String, Object> mapCardOut, Card card) {

		List<Currency> currencies = new ArrayList<>();
		Currency primaryCurrency = new Currency();
		primaryCurrency.setCurrency(ksanOut.getCurrencyId());
		primaryCurrency.setIsMajor(true);
		currencies.add(primaryCurrency);

		String secondCurr = (String) mapCardOut.get(CCards.CARD_SECOND_CURRECY.getDescription());

		if (StringUtils.isNotBlank(secondCurr)) {
			Currency secondCurrency = new Currency();
			secondCurrency.setCurrency(secondCurr);
			secondCurrency.setIsMajor(false);
			currencies.add(secondCurrency);
		}

		card.setCurrencies(currencies);
	}

	private boolean compruebaKCMCRealtime(com.bbva.kcmc.dto.cardconditions.Card kcmcOut, RealTimeCard realTime,
			List<Map<String, Object>> mapBalancesOut) {

		if (StringUtils.isBlank(kcmcOut.getCardType().getPhysicalSupport())
				|| (StringUtils.isBlank(kcmcOut.getCardType().getId()))) {
			LOGGER.info("KPDRR001 -- ERROR No tenemos datos de card kcmc");
			return false;
		}
		if (realTime.getCardType() == null && mapBalancesOut.isEmpty()) {
			LOGGER.info("KPDRR001 -- ERROR No tenemos datos de realtime y balances");
			return false;
		}

		return true;
	}

	private void mapeoCardType(Card card, com.bbva.kcmc.dto.cardconditions.Card kcmcOut,
							   List<Map<String, Object>> mapBalancesOut, RealTimeCard realTime, String holderName) {
		LOGGER.info("mapeoCardType");
		CardType cardType = new CardType();
		Map<String, List<?>> balan = obtieneBalances(mapBalancesOut);
		LOGGER.info("mapeoCardType balan: {}", balan);
		AvailableBalance available = new AvailableBalance();
		available.setCurrentBalances((List<BalanceAmount>) balan.get(Constants.AVAILABLE_CURRENT));
		LOGGER.info("mapeoCardType available: {}", available);
		realTime = validRealTime(realTime);
		if(realTime==null){
			card.setAvailableBalance((AvailableBalance) this.chooseFieldRealTime(available, null));
		}else{
			card.setAvailableBalance((AvailableBalance) this.chooseFieldRealTime(available, realTime.getAvailableBalance()));
		}

		LOGGER.info("mapeoCardType card: {}", card);


		LOGGER.info("kcmcOut: {}", kcmcOut);
		LOGGER.info("realTime: {}", realTime);
		LOGGER.info("balan: {}", balan);
		LOGGER.info("holderName: {}", holderName);
		LOGGER.info("cardType: {}", cardType);

		mapeoCardDebit(kcmcOut, realTime, balan, holderName, cardType);
		mapeoCardCredit(kcmcOut, realTime, balan, holderName, cardType);
		mapeoCardPrepaid(kcmcOut, holderName, cardType);
		mapeoCardVirtual(kcmcOut, realTime, balan, holderName, cardType);

		LOGGER.info("KPDRR001 -- Fin seteo cardType -> {}", cardType);

		card.setCardType(cardType);

	}

	private RealTimeCard validRealTime(RealTimeCard realTime) {
		if(realTime!=null && realTime.getAvailableBalance()!=null && realTime.getAvailableBalance().getCurrentBalances()!=null && !realTime.getAvailableBalance().getCurrentBalances().isEmpty()
				&& realTime.getAvailableBalance().getPostedBalances()!=null && !realTime.getAvailableBalance().getPostedBalances().isEmpty()
		        && realTime.getAvailableBalance().getPendingBalances()!=null && !realTime.getAvailableBalance().getPendingBalances().isEmpty()){
			LOGGER.info("validRealTime not null");
			return realTime;
		}else{
			LOGGER.info("validRealTime null");
			return null;
		}
	}

	private Map<String, List<?>> obtieneBalances(List<Map<String, Object>> mapBalancesOut) {
		LOGGER.info("obtieneBalances mapBalancesOut: {}", mapBalancesOut);
		List<BalanceAmount> availableCurrent = new ArrayList<>();
		List<PostedBalance> availablePosted = new ArrayList<>();
		List<PendingBalance> availablePending = new ArrayList<>();
		List<BalanceAmount> disposedCurrent = new ArrayList<>();
		List<PostedBalance> disposedPosted = new ArrayList<>();
		List<PendingBalance> disposedPending = new ArrayList<>();

		for (Map<String, Object> balance : mapBalancesOut) {

			String balanceType = (String) balance.get(CBalances.BALANCE_TYPE.getDescription());


			if (balanceType.equalsIgnoreCase(Constants.BALANCE_AVAILABLE)) {
				LOGGER.info(Constants.BALANCE_AVAILABLE);
				seteaBalance(balance, availableCurrent, availablePosted, availablePending);

			} else if (balanceType.equalsIgnoreCase(Constants.BALANCE_DISPOSED)) {
				LOGGER.info(Constants.BALANCE_AVAILABLE);
				seteaBalance(balance, disposedCurrent, disposedPosted, disposedPending);
			}
		}

		Map<String, List<?>> out = new HashMap<>();
		LOGGER.info("availableCurrent: {}", availableCurrent);
		LOGGER.info("availablePosted: {}", availablePosted);
		LOGGER.info("availablePending: {}", availablePending);
		LOGGER.info("disposedCurrent: {}", disposedCurrent);
		LOGGER.info("disposedPosted: {}", disposedPosted);
		LOGGER.info("disposedPending: {}", disposedPending);
		//availableCurrent: [BalanceAmount [amount=Amount [amount=0.0, currency=VES], localCurrencyEquivalent=LocalCurrencyEquivalent [amount=0.0, currency=VES]]]"
		if (!availableCurrent.isEmpty())
			out.put(Constants.AVAILABLE_CURRENT, availableCurrent);
		if (!availablePosted.isEmpty())
			out.put(Constants.AVAILABLE_POSTED, availablePosted);
		if (!availablePending.isEmpty())
			out.put(Constants.AVAILABLE_PENDING, availablePending);
		if (!disposedCurrent.isEmpty())
			out.put(Constants.DISPOSED_CURRENT, disposedCurrent);
		if (!disposedPosted.isEmpty())
			out.put(Constants.DISPOSED_POSTED, disposedPosted);
		if (!disposedPending.isEmpty())
			out.put(Constants.DISPOSED_PENDING, disposedPending);

		LOGGER.info("KPDRR001 -- Fin seteo balances -> {}", out);
		return out;
	}

	private void seteaBalance(Map<String, Object> balance, List<BalanceAmount> current, List<PostedBalance> posted,
			List<PendingBalance> pending) {
		//seteaBalance balance: {GF_BALANCE_TYPE=AVAILABLE, GF_BALANCE_IND_TYPE=CURR, G_CURRENCY_ID=VES, GF_AVAILABLE_AMOUNT=0, GF_ORIGIN_CURRENCY_ID=VES, GF_LOCAL_AMOUNT=0, GF_CUTOFF_DATE=2018-07-14T00:00:00.000-0400}"
		LOGGER.info("seteaBalance balance: {}", balance);
		LOGGER.info("seteaBalance current: {}", current);//VACIO
		LOGGER.info("seteaBalance posted: {}", posted);//VACIO
		LOGGER.info("seteaBalance pending: {}", pending);//VACIO
		String balanceInd = (String) balance.get(CBalances.BALANCE_IND_TYPE.getDescription());
		LOGGER.info("balanceInd: {}", balanceInd);//CURR
		BigDecimal amount = (BigDecimal) balance.get(CBalances.AMOUNT.getDescription());
		LOGGER.info("amount: {}", amount);//0
		String currency = (String) balance.get(CBalances.CURRENCY.getDescription());
		LOGGER.info("currency: {}", currency);//VES
		BigDecimal secAmount = (BigDecimal) balance.get(CBalances.SECOND_AMOUNT.getDescription());
		LOGGER.info("secAmount: {}", secAmount);//0
		String secCurrency = (String) balance.get(CBalances.SECOND_CURRENCY.getDescription());
		LOGGER.info("secCurrency: {}", secCurrency);//VES

		if (balanceInd.equalsIgnoreCase(Constants.BALANCE_CURRENT)) {
			LOGGER.info("IF 1");
			BalanceAmount bal = new BalanceAmount();
			Amount classAmount = new Amount();

			classAmount.setAmount(amount.doubleValue());
			classAmount.setCurrency(currency);
			bal.setAmount(classAmount);
			if (secAmount != null && secCurrency != null) {
				LOGGER.info("IF 2");
				LocalCurrencyEquivalent localAmount = new LocalCurrencyEquivalent();
				localAmount.setAmount(secAmount.doubleValue());
				localAmount.setCurrency(secCurrency);
				bal.setLocalCurrencyEquivalent(localAmount);
			}
			current.add(bal);
			//current: [BalanceAmount [amount=Amount [amount=0.0, currency=VES], localCurrencyEquivalent=LocalCurrencyEquivalent [amount=0.0, currency=VES]]]"
			LOGGER.info("current: {}", current);
		} else if (balanceInd.equalsIgnoreCase(Constants.BALANCE_POSTED)) {
			LOGGER.info("ELSE IF 1");
			PostedBalance pod = new PostedBalance();
			pod.setAmount(amount.doubleValue());
			pod.setCurrency(currency);
			posted.add(pod);
			LOGGER.info("posted: {}", posted);
		} else if (balanceInd.equalsIgnoreCase(Constants.BALANCE_PENDING)) {
			LOGGER.info("ELSE IF 2");
			PendingBalance pen = new PendingBalance();
			pen.setAmount(amount.doubleValue());
			pen.setCurrency(currency);

			pending.add(pen);
			LOGGER.info("pending: {}", pending);
		}else{
			LOGGER.info("ELSE");
		}
	}

	private void mapeoCardDebit(com.bbva.kcmc.dto.cardconditions.Card kcmcOut, RealTimeCard realTime,
			Map<String, List<?>> balan, String holderName, CardType cardType) {
		LOGGER.info("mapeoCardDebit kcmcOut: {}", kcmcOut);
		LOGGER.info("mapeoCardDebit balan: {}", balan);
		if (kcmcOut.getCardType().getId().equalsIgnoreCase(Constants.DEBIT)) {
			DebitCard debit = new DebitCard();
			LOGGER.info("realTime: {}", realTime);
			if (realTime!=null && (realTime.getCardType() == null || realTime.getCardType().getDebitCard() == null)) {
				LOGGER.info("realTime if");
				CardType cardTypeRT = new CardType();
				cardTypeRT.setDebitCard(new DebitCard());
				realTime.setCardType(cardTypeRT);
				LOGGER.info("realTime if: {}", realTime);
			}
			debit.setId(Constants.DEBIT_CARD);
			String countryCode = this.applicationConfigurationService.getProperty(Constants.COUNTRYCODE);

			debit.setDescription(Utils.validEnum(debit.getId(), debit.getId().concat(Constants.UNDERSCORE).concat(countryCode)));
			LOGGER.info("debit middle: {}", debit);
			PhysicalSupport physical = new PhysicalSupport();
			physical.setId(kcmcOut.getCardType().getPhysicalSupport());

			physical.setDescription(Utils.validEnum(physical.getId(), physical.getId().concat(Constants.UNDERSCORE).concat(countryCode)));
			LOGGER.info("debit physical: {}", physical);
			debit.setPhysicalSupport(physical);
			debit.setHolderName(holderName);
			AvailableBalance availableBalance = new AvailableBalance();
			List<PostedBalance> posted = (List<PostedBalance>) balan.get(Constants.AVAILABLE_POSTED);
			LOGGER.info("PostedBalances: {}", posted);
			availableBalance.setPostedBalances(posted);

			List<PendingBalance> pending = (List<PendingBalance>) balan.get(Constants.AVAILABLE_PENDING);
			LOGGER.info("PendingBalances: {}", pending);
			availableBalance.setPendingBalances(pending);

			LOGGER.info("availableBalance one: {}", availableBalance);

			realTime = validRealTime(realTime);
			if(realTime==null){
				debit.setAvailableBalance((AvailableBalance) this.chooseFieldRealTime(availableBalance, null));
			}else{
				debit.setAvailableBalance((AvailableBalance) this.chooseFieldRealTime(availableBalance, realTime.getCardType().getDebitCard().getAvailableBalance()));
			}

			cardType.setDebitCard(debit);
		}
		LOGGER.info("mapeoCardDebit out: {}", cardType);
	}

	private void mapeoCardCredit(com.bbva.kcmc.dto.cardconditions.Card kcmcOut, RealTimeCard realTime,
			Map<String, List<?>> balan, String holderName, CardType cardType) {
		LOGGER.info("mapeoCardCredit kcmcOut: {}", kcmcOut);
		if (kcmcOut.getCardType().getId().equalsIgnoreCase(Constants.CREDIT)) {
			CreditCard credit = new CreditCard();
			LOGGER.info("mapeoCardCredit realTime: {}", realTime);
			if (realTime!=null && (realTime.getCardType() == null || realTime.getCardType().getCreditCard() == null)) {
				CardType cardTypeRT = new CardType();
				cardTypeRT.setCreditCard(new CreditCard());
				realTime.setCardType(cardTypeRT);
			}

			credit.setId(Constants.CREDIT_CARD);
			String countryCode = this.applicationConfigurationService.getProperty(Constants.COUNTRYCODE);

			credit.setDescription(Utils.validEnum(credit.getId(), credit.getId().concat(Constants.UNDERSCORE).concat(countryCode)));

			PhysicalSupport physical = new PhysicalSupport();
			physical.setId(kcmcOut.getCardType().getPhysicalSupport());

			physical.setDescription(Utils.validEnum(physical.getId(), physical.getId().concat(Constants.UNDERSCORE).concat(countryCode)));

			credit.setPhysicalSupport(physical);
			credit.setHolderName(holderName);
			List<GrantedCredit> granted = new ArrayList<>();
			GrantedCredit grantedCredit = new GrantedCredit();
			grantedCredit.setAmount(kcmcOut.getCardType().getGrantedCredit().getAmount());
			grantedCredit.setCurrency(kcmcOut.getCurrency());
			granted.add(grantedCredit);

			reduceComplex(realTime, granted, credit);

			credit.setOperationNumber(kcmcOut.getCardType().getOperationNumber());
			if (kcmcOut.getCardType().getPaymentType() != null && kcmcOut.getCardType().getPaymentType().getId() != null
					&& !kcmcOut.getCardType().getPaymentType().getId().isEmpty()) {
				PaymentType pay = new PaymentType();
				pay.setId(kcmcOut.getCardType().getPaymentType().getId());
				pay.setName(Enums.valueOf(pay.getId()).getDescription());
				credit.setPaymentType(pay);
			} else {
				credit.setPaymentType(null);
			}
			AvailableBalance availableBalance = new AvailableBalance();
			availableBalance.setPostedBalances((List<PostedBalance>) balan.get(Constants.AVAILABLE_POSTED));
			availableBalance.setPendingBalances((List<PendingBalance>) balan.get(Constants.AVAILABLE_PENDING));

			realTime = validRealTime(realTime);
			if(realTime==null){
				credit.setAvailableBalance((AvailableBalance) this.chooseFieldRealTime(availableBalance, null));
			}else{
				credit.setAvailableBalance((AvailableBalance) this.chooseFieldRealTime(availableBalance, realTime.getCardType().getCreditCard().getAvailableBalance()));
			}

			DisposedBalance disposedBalance = new DisposedBalance();
			disposedBalance.setCurrentBalances((List<BalanceAmount>) balan.get(Constants.DISPOSED_CURRENT));
			disposedBalance.setPostedBalances((List<PostedBalance>) balan.get(Constants.DISPOSED_POSTED));
			disposedBalance.setPendingBalances((List<PendingBalance>) balan.get(Constants.DISPOSED_PENDING));

			realTime = validRealTime(realTime);
			if(realTime==null){
				credit.setDisposedBalance((DisposedBalance) this.chooseFieldRealTime(disposedBalance, null));
			}else{
				credit.setDisposedBalance((DisposedBalance) this.chooseFieldRealTime(disposedBalance, realTime.getCardType().getCreditCard().getDisposedBalance()));
			}


			cardType.setCreditCard(credit);
		}
		LOGGER.info("mapeoCardCredit out: {}", cardType);
	}

	private void reduceComplex(RealTimeCard realTime, List<GrantedCredit> granted, CreditCard credit) {
		realTime = validRealTime(realTime);
		if(realTime==null){
			credit.setGrantedCredits((List<GrantedCredit>) this.chooseFieldRealTime(granted, null));
		}else{
			credit.setGrantedCredits((List<GrantedCredit>) this.chooseFieldRealTime(granted, realTime.getCardType().getCreditCard().getGrantedCredits()));
		}
	}

	private void mapeoCardPrepaid(com.bbva.kcmc.dto.cardconditions.Card kcmcOut, String holderName, CardType cardType) {
		if (kcmcOut.getCardType().getId().equalsIgnoreCase(Constants.PREPAID)) {
			PrepaidCard prepaid = new PrepaidCard();
			prepaid.setId(Constants.PREPAID_CARD);
			prepaid.setDescription(Enums.PREPAID_CARD.getDescription());
			String countryCode = this.applicationConfigurationService.getProperty(Constants.COUNTRYCODE);
			PhysicalSupport physical = new PhysicalSupport();
			physical.setId(kcmcOut.getCardType().getPhysicalSupport());

			physical.setDescription(Utils.validEnum(physical.getId(), physical.getId().concat(Constants.UNDERSCORE).concat(countryCode)));

			prepaid.setPhysicalSupport(physical);
			prepaid.setHolderName(holderName);

			cardType.setPrepaidCard(prepaid);
		}

		

	}

	private void mapeoCardVirtual(com.bbva.kcmc.dto.cardconditions.Card kcmcOut, RealTimeCard realTime,
								  Map<String, List<?>> balan, String holderName,CardType cardType) {
		if (kcmcOut.getCardType().getId().equalsIgnoreCase(Constants.VIRTUAL)) {
			VirtualCard virtual = new VirtualCard();

			if (realTime!=null && (realTime.getCardType() == null || realTime.getCardType().getCreditCard() == null)) {
				CardType cardTypeRT = new CardType();
				cardTypeRT.setVirtualCard(new VirtualCard());
				realTime.setCardType(cardTypeRT);
			}
			virtual.setHolderName(holderName);
			virtual.setId(Constants.VIRTUAL_CARD);
			String countryCode = this.applicationConfigurationService.getProperty(Constants.COUNTRYCODE);

			virtual.setDescription(Utils.validEnum(virtual.getId(), virtual.getId().concat(Constants.UNDERSCORE).concat(countryCode)));

			AvailableBalance availableBalance = new AvailableBalance();
			availableBalance.setPostedBalances((List<PostedBalance>) balan.get(Constants.AVAILABLE_POSTED));
			availableBalance.setPendingBalances((List<PendingBalance>) balan.get(Constants.AVAILABLE_PENDING));

			realTime = validRealTime(realTime);
			if(realTime==null){
				virtual.setAvailableBalance((AvailableBalance) this.chooseFieldRealTime(availableBalance, null));
			}else{
				virtual.setAvailableBalance((AvailableBalance) this.chooseFieldRealTime(availableBalance, realTime.getCardType().getVirtualCard().getAvailableBalance()));
			}

			cardType.setVirtualCard(virtual);
		}
	}

	private void mapeoStatus(Card card, com.bbva.kcmc.dto.cardconditions.Card kcmcOut, RealTimeCard realTime) {
		if (kcmcOut.getStatus() != null) {
			Status status = new Status();
			status.setId(kcmcOut.getStatus().getId());
			String countryCode = this.applicationConfigurationService.getProperty(Constants.COUNTRYCODE);
			LOGGER.info("KPDRR002Impl Setea descripcion para el countryCode -> {}", countryCode);
			status.setDescription(Utils.validEnum(status.getId(), status.getId().concat(Constants.UNDERSCORE).concat(countryCode)));
			if (kcmcOut.getStatus().getReason() != null) {
				Reason reason = new Reason();
				reason.setId(kcmcOut.getStatus().getReason().getId());

				reason.setDescription(Utils.validEnum(reason.getId(), reason.getId().concat(Constants.UNDERSCORE).concat(countryCode)));

				status.setReason(reason);
			}
			status.setLastUpdateDate(kcmcOut.getStatus().getLastUpdateDate());
			card.setStatus((Status) this.chooseFieldRealTime(status, realTime.getStatus()));
			LOGGER.info("KPDRR001 -- Fin seteo status -> {}", status);
		} else {
			card.setStatus(realTime.getStatus());
		}
	}

	private void mapeoBank(Card card, ContractOut ksanOut) {

		if (StringUtils.isNotBlank(ksanOut.getBankId())) {
			Bank bank = new Bank();
			bank.setId(validateBankId(ksanOut.getBankId()));
			EntityDTO outKCOG014 = this.kcogR014.executeDetailEntity(ksanOut.getBankId(), null, null);
			bank.setName((outKCOG014 != null ? outKCOG014.getName() : null));
			if (StringUtils.isNotBlank(ksanOut.getBranchId())) {
				Branch branch = new Branch();
				branch.setId(validateBranchId(ksanOut.getBranchId()));
				BranchDTO outKCOG015 = this.kcogR015.executeDetailBranch(ksanOut.getBranchId(), null, null);
				branch.setName(outKCOG015 != null ? outKCOG015.getName() : null);
				bank.setBranch(branch);
			}
			this.getAdviceList().clear();
			card.setBank(bank);
			LOGGER.info("KPDRR001 -- Fin seteo bank -> {}", bank);
		}
	}

	private String validateBranchId(String branchId) {
		if (branchId.length() == 10) {
			branchId = branchId.substring(6);
		}
		return branchId;
	}

	private String validateBankId(String bankId) {
		if (bankId.length() == 6) {
			bankId = bankId.substring(2);
		}
		return bankId;
	}

	private List<Image> mapeoImage(String urlImagen) {
		List<Image> response = null;
		if (StringUtils.isBlank(urlImagen)) {
			LOGGER.info("KPDRR001 -- Fin seteo image sin datos");
			return response;
		}

		Map<String, String> data = Arrays.stream((urlImagen).split("&")).map(arrayData -> arrayData.split("="))
				.collect(Collectors.toMap(d -> d[0].trim(), d -> (d.length <= 1 ? "" : (String) d[1])));

		JSONObject doc = new JSONObject();
		JSONObject country = new JSONObject();
		JSONArray cards = new JSONArray();
		JSONObject cardJSON2 = new JSONObject();
		JSONObject cardJSON1 = new JSONObject();
		JSONObject type = new JSONObject();

		country.put(Constants.ID, data.get(Constants.COUNTRY));
		type.put(Constants.ID, data.get(Constants.TYPE));

		cardJSON1.put(Constants.BIN, data.get(Constants.BIN));
		cardJSON1.put(Constants.CODPROD, data.get(Constants.PG));
		cardJSON1.put(Constants.ISBACK, Boolean.TRUE);
		cardJSON1.put(Constants.TYPE, type);

		cardJSON2.put(Constants.BIN, data.get(Constants.BIN));
		cardJSON2.put(Constants.CODPROD, data.get(Constants.PG));
		cardJSON2.put(Constants.ISBACK, Boolean.FALSE);
		cardJSON2.put(Constants.TYPE, type);

		cards.put(cardJSON1);
		cards.put(cardJSON2);
		doc.put(Constants.COUNTRY, country);
		doc.put(Constants.CARDS, cards);

		String json = doc.toString();

		HttpHeaders headers = new HttpHeaders();

		List<MediaType> acceptableMediaTypes = new ArrayList<>();

		MediaType mediaType = MediaType.APPLICATION_JSON;
		acceptableMediaTypes.add(mediaType);
		headers.setAccept(acceptableMediaTypes);

		MediaType mediaTypeCT = new MediaType("application", "json", StandardCharsets.UTF_8);
		headers.setContentType(mediaTypeCT);

		headers.add("x-api-key", applicationConfigurationService.getProperty(Constants.X_API_KEY));

		LOGGER.info("Cabeceras: {}", headers);
		LOGGER.info("Doc: {}", json);

		HttpEntity<String> request = new HttpEntity<>(json, headers);

		try {
			ResponseEntity<String> responseApi = internalApiConnector.exchange("covers", HttpMethod.POST, request, String.class);

			if (responseApi.hasBody()) {
				String body = responseApi.getBody();
				LOGGER.info("Tenemos respuesta de Covers: {}", body);
				JSONObject jsonBody = new JSONObject(body);
				JSONArray outCovers = jsonBody.getJSONArray(Constants.DATA);

				List<Map<String, String>> listImagen = new ArrayList<>();

				for (int i = 0; i < outCovers.length(); i++) {
					Map<String, String> mapImagen = new HashMap<>();
					JSONArray innerArray = outCovers.getJSONArray(i);
					for (int j = 0; j < innerArray.length(); j++) {
						JSONObject ele = innerArray.getJSONObject(j);
						mapImagen.put(ele.getString(Constants.KEY), ele.getString(Constants.VALUE));
					}
					listImagen.add(mapImagen);
				}

				LOGGER.info("KPDRR001 -- Fin seteo image -> {}", listImagen);
				response = seteaImagenes(listImagen);
			}
		} catch (RestClientException excp) {
			LOGGER.info("KPDRR001 - catch Rest Covers: {0}", excp);
		} catch (BusinessException excp) {
			LOGGER.info("KPDRR001 - catch Bussines Covers: {0}", excp);
		} catch (TimeoutException excp) {
			LOGGER.info("KPDRR001 - catch Timeout Covers: {0}", excp);
		}
		return response;
	}

	private List<Image> seteaImagenes(List<Map<String, String>> listImagen) {
		List<Image> out = null;
		if (!listImagen.isEmpty()) {
			out = new ArrayList<>();
			for (Map<String, String> imagenes : listImagen) {
				Image ima = new Image();
				if (imagenes.get("isBackImage").equalsIgnoreCase("true")) {
					ima.setId(Constants.IMAGE_ID_BACK);
					ima.setName(Constants.IMAGE_NAME_BACK);
				} else {
					ima.setId(Constants.IMAGE_ID_FRONT);
					ima.setName(Constants.IMAGE_NAME_FRONT);
				}
				ima.setUrl(imagenes.get(Constants.URL));
				LOGGER.info("Tenemos el Imagen de Covers: {}", ima);
				out.add(ima);
			}
		}
		return out;
	}

	private void mapeoRatesFees(Card card, List<ItemizeFeeRate> itemizeFeesRates, RealTimeCard realTime) {

		List<ItemizeFee> itemfees = new ArrayList<>();
		List<ItemizeRate> itemrates = new ArrayList<>();

		if (itemizeFeesRates != null) {
			for (ItemizeFeeRate item : itemizeFeesRates) {
				if (item.getTypeId().equalsIgnoreCase(Constants.RATES)) {
					ItemizeRate itemRate = new ItemizeRate();
					itemRate.setRateType(item.getId());
					itemRate.setDescription(item.getDescription());
					itemRate.setCalculationDate(item.getCalculationDate());
					itemRate.setItemizeRatesUnit(mapeaItemRateUnit(item));
					itemrates.add(itemRate);
				} else if (item.getTypeId().equalsIgnoreCase(Constants.FEES)) {
					ItemizeFee itemFees = new ItemizeFee();
					FeeType feeType = new FeeType();
					feeType.setId(item.getId());
					feeType.setName(item.getDescription());
					itemFees.setFeeType(feeType);
					itemFees.setItemizeFeesUnit(mapeaItemFeesUnit(item));
					itemfees.add(itemFees);
				}
			}
		}

		if (!itemfees.isEmpty()) {
			Fee fee = new Fee();
			fee.setItemizeFees(itemfees);
			card.setFees((Fee) this.chooseFieldRealTime(fee, realTime.getFees()));
			LOGGER.info("KPDRR001 -- Fin seteo fees -> {}", fee);
		} else {
			card.setFees(realTime.getFees());
		}

		if (!itemrates.isEmpty()) {
			Rate rate = new Rate();
			rate.setItemizeRates(itemrates);
			card.setRates((Rate) this.chooseFieldRealTime(rate, realTime.getRates()));
			LOGGER.info("KPDRR001 -- Fin seteo rates -> {}", rate);
		} else {
			card.setRates(realTime.getRates());
		}
	}


	private ItemizeFeeUnit mapeaItemFeesUnit(ItemizeFeeRate item) {
		ItemizeFeeUnit itemUnitFee = new ItemizeFeeUnit();
		if (item.getItemizeUnit().getId().equalsIgnoreCase(Constants.AMOUNT)) {
			ItemizeFeeUnitAmount itemUnitFeeAmount = new ItemizeFeeUnitAmount();
			itemUnitFeeAmount.setUnitFeeType(item.getItemizeUnit().getId());
			itemUnitFeeAmount.setAmount(item.getItemizeUnit().getAmount());
			itemUnitFeeAmount.setCurrency(item.getItemizeUnit().getCurrency());
			itemUnitFee.setItemizeFeeUnitAmount(itemUnitFeeAmount);
		} else if (item.getItemizeUnit().getId().equalsIgnoreCase(Constants.PERCENTAGE)) {
			ItemizeFeeUnitPercentage itemUnitFeePer = new ItemizeFeeUnitPercentage();
			itemUnitFeePer.setUnitFeeType(item.getItemizeUnit().getId());
			itemUnitFeePer.setPercentage(item.getItemizeUnit().getPercentage());
			itemUnitFee.setItemizeFeeUnitPercentage(itemUnitFeePer);
		}
		return itemUnitFee;
	}

	private ItemizeRateUnit mapeaItemRateUnit(ItemizeFeeRate item) {
		ItemizeRateUnit itemRateUnit = new ItemizeRateUnit();
		if (item.getItemizeUnit().getId().equalsIgnoreCase(Constants.AMOUNT)) {
			ItemizeRateAmount itemRateAmount = new ItemizeRateAmount();
			itemRateAmount.setUnitRateType(item.getItemizeUnit().getId());
			itemRateAmount.setAmount(item.getItemizeUnit().getAmount());
			itemRateAmount.setCurrency(item.getItemizeUnit().getCurrency());
			itemRateUnit.setItemizeRateAmount(itemRateAmount);
		} else if (item.getItemizeUnit().getId().equalsIgnoreCase(Constants.PERCENTAGE)) {
			ItemizeRatePercentage itemRatePer = new ItemizeRatePercentage();
			itemRatePer.setUnitRateType(item.getItemizeUnit().getId());
			itemRatePer.setPercentage(item.getItemizeUnit().getPercentage());
			itemRateUnit.setItemizeRatePercentage(itemRatePer);
		}
		return itemRateUnit;
	}

	private void mapeoFinancialStatment(Card card, com.bbva.kcmc.dto.cardconditions.Card kcmcOut) {

		if (kcmcOut.getNextFinancialStatement() != null) {
			NextFinancialStatement nextFS = new NextFinancialStatement();

			nextFS.setEndDate(kcmcOut.getNextFinancialStatement().getEndDate());
			// nextFS.setNextPaymentDate(ksan o kcmc)

			card.setNextFinancialStatement(nextFS);
		}

	}

	private String obtieneGlobalTokenizado(String cardId) {
		String out = cardId;

		if (Boolean.parseBoolean(this.applicationConfigurationService.getProperty(Constants.HAVE_TOKENIZE))) {
			String appName = applicationConfigurationService.getProperty(Constants.TOKENIZED_APP_NAME);
			String[] context = new String[] { Constants.OPERATION_DO,Constants.TYPE_DO,
					this.applicationConfigurationService.getProperty(Constants.TOKENIZED_TYPE), Constants.ORIGIN,
					this.applicationConfigurationService.getProperty(Constants.TOKENIZED_ORIGIN), Constants.ENDPOINT,
					this.applicationConfigurationService.getProperty(Constants.TOKENIZED_ENDPOINT),
					Constants.SECURITY_LEVEL };

			out = new Utils().encryptionUtility(cardId, appName, StringUtils.join(context), ksmkR002, 2);

			LOGGER.info("**KPDRR001IMPL - despues de tokenizar: {} ", out);
		}

		return obtieneGlobal(out);
	}

	private String obtieneGlobal(String cardId) {

		String out = cardId;

		String flagPasarGlobal = this.applicationConfigurationService.getProperty(Constants.CHANGE_GLOBAL);
		LOGGER.info("**KPDRR001IMPL - genera contrato global INI: {}, flag: {}", cardId, flagPasarGlobal);

		if (flagPasarGlobal == null || flagPasarGlobal.equalsIgnoreCase(Constants.NO)) {
			return out;
		} else {
			String[] cadena = new String[] { this.applicationConfigurationService.getProperty(Constants.COUNTRYCODE),
					this.applicationConfigurationService.getProperty(Constants.ENTITYCODE), out};
			out = StringUtils.join(cadena);
		}

		LOGGER.info("**KPDRR001IMPL - genera contrato global FIN: {}", out);

		return out;
	}

	private String obtencionHolderName(String cardIdGlobalToken) {

		String jsonString = this.applicationConfigurationService.getDefaultProperty(Constants.TYPES_PARTICIPANTS, "");
		JSONArray jsonArray = new JSONArray(jsonString);
		List<ParticipantRelationship> listParticipantRelationship = new ArrayList<>();
		for (int i = 0; i < jsonArray.length(); i++) {
			JSONObject obj = jsonArray.getJSONObject(i);
			ParticipantRelationship pr = new ParticipantRelationship();
			pr.setTypeName(obj.optString("typeName", null));
			if (!obj.isNull("order")) {
				pr.setOrder(obj.getInt("order"));
			}
			pr.setStartDate(obj.optString("startDate", null));
			listParticipantRelationship.add(pr);
		}

		List<ContractParticipant> salidaKsan = ksanRE02.executeGetContractParticipants(cardIdGlobalToken,
				listParticipantRelationship);
		LOGGER.info("KPDRR001Impl salida KSANRE02 -> {}", salidaKsan);
		if(salidaKsan==null || salidaKsan.isEmpty()) {
			return ".";
		}

		List<String> fullName = Arrays.asList(salidaKsan.get(0).getFirstName(), salidaKsan.get(0).getMiddleName(), salidaKsan.get(0).getLastName(),
				salidaKsan.get(0).getSecondLastName());

		String holderName = fullName.stream().filter(Objects::nonNull).collect(Collectors.joining(" "));

		if (StringUtils.isBlank(holderName)) {
			LOGGER.info("KPDRR001Impl No se obtuvieron datos para holder");
			this.addAdvice(Constants.INPUT_PARAMETERS_ERROR);
		}

		LOGGER.info("KPDRR001Impl obtencion holderName: {}", holderName);

		return holderName;

	}

	private Object chooseFieldRealTime(Object field, Object realTime) {
		LOGGER.info("chooseFieldRealTime KPDR field: {}", field);
		LOGGER.info("chooseFieldRealTime HOST realTime: {}", realTime);
		return realTime != null ? realTime : field;
	}

	private void infoCardIdLocal(Card card, String cardIdLocal){
		if (applicationConfigurationService.getDefaultProperty(Constants.CARD_ID_LOCAL,"FALSE").equalsIgnoreCase("TRUE")){
			card.setId(cardIdLocal);
		}
	}

}