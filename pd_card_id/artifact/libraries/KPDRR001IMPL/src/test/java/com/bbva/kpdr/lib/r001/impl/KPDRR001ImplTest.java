package com.bbva.kpdr.lib.r001.impl;

import com.bbva.elara.domain.transaction.Advice;
import com.bbva.elara.domain.transaction.AdviceType;
import com.bbva.elara.domain.transaction.Context;
import com.bbva.elara.domain.transaction.RequestHeaderParamsName;
import com.bbva.elara.domain.transaction.ThreadContext;
import com.bbva.elara.configuration.manager.application.ApplicationConfigurationService;
import com.bbva.elara.domain.transaction.request.TransactionRequest;
import com.bbva.elara.domain.transaction.request.header.CommonRequestHeader;
import com.bbva.elara.utility.api.connector.APIConnector;
import com.bbva.elara.utility.jdbc.JdbcUtils;
import com.bbva.kcmc.lib.r001.KCMCR001;
import com.bbva.kcog.lib.r014.KCOGR014;
import com.bbva.kcog.lib.r015.KCOGR015;
import com.bbva.kpdr.dto.cards.*;
import com.bbva.kpdr.lib.rx01.KPDRRX01;
import com.bbva.ksan.lib.r008.KSANR008;
import com.bbva.ksan.lib.re01.KSANRE01;
import com.bbva.ksan.lib.re02.KSANRE02;
import com.bbva.ksmk.lib.r002.KSMKR002;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;

import static org.junit.Assert.assertNotNull;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyList;
import static org.mockito.Matchers.anyMap;
import static org.mockito.Matchers.anyObject;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.ArrayList;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;


import com.bbva.kpdr.dto.cards.relatedcontracts.ContractDetails;
import com.bbva.kpdr.dto.cards.relatedcontracts.InternalContract;
import com.bbva.kpdr.dto.cards.relatedcontracts.RelatedContract;

import com.bbva.kpdr.lib.r001.constants.CBalances;
import com.bbva.kpdr.lib.r001.constants.CCards;
import com.bbva.kpdr.lib.r001.constants.Enums;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

import com.bbva.apx.exception.business.BusinessException;
import com.bbva.apx.exception.io.network.TimeoutException;

import com.bbva.kcmc.dto.cardconditions.GrantedCredit;
import com.bbva.kcmc.dto.cardconditions.ItemizeFeeRate;
import com.bbva.kcmc.dto.cardconditions.ItemizeUnit;
import com.bbva.kcmc.dto.cardconditions.PaymentType;
import com.bbva.kcmc.dto.cardconditions.Reason;
import com.bbva.kcmc.dto.cardconditions.Status;
import com.bbva.kcmc.dto.cardconditions.activations.Activation;

import com.bbva.kcog.dto.c006.EntityDTO;
import com.bbva.kcog.dto.c007.BranchDTO;
import com.bbva.kpdr.dto.cards.AvailableBalance;
import com.bbva.kpdr.dto.cards.Card;
import com.bbva.kpdr.dto.cards.CardType;
import com.bbva.kpdr.dto.cards.CreditCard;
import com.bbva.kpdr.dto.cards.DebitCard;
import com.bbva.kpdr.dto.cards.DisposedBalance;
import com.bbva.kpdr.dto.cards.Image;
import com.bbva.kpdr.dto.cards.RealTimeCard;
import com.bbva.kpdr.dto.cards.VirtualCard;
import com.bbva.kpdr.lib.r001.constants.Constants;

import com.bbva.ksan.dto.c008.out.ContractRelationship;
import com.bbva.ksan.dto.c008.out.ContractRelationshipDetail;
import com.bbva.ksan.dto.ce01.ContractOut;
import com.bbva.ksan.dto.ce01.ProductDetail;
import com.bbva.ksan.dto.ce01.RepresentationDetail;
import com.bbva.ksan.dto.ce02.ContractParticipant;
import com.bbva.ksan.dto.ce02.ParticipantRelationship;

import com.bbva.ksmk.dto.caas.OutputDTO;



public class KPDRR001ImplTest {

	@Spy
	private Context context;

	@Spy
	private Context context2;


	@Mock
	private KCMCR001 kcmcR001;

	@Mock
	private KSANRE01 ksanRE01;

	@Mock
	private KSMKR002 ksmkR002;

	@Mock
	private KCOGR014 kcogR014;

	@Mock
	private KCOGR015 kcogR015;

	@Mock
	private KPDRRX01 kpdrRX01;

	@Mock
	private KSANRE02 ksanre02;

	@Mock
	private KSANR008 ksanR008;

	@Mock
	private ApplicationConfigurationService applicationConfigurationService;

	@Mock
	private JdbcUtils jdbcUtils;

	@Mock
	private APIConnector internalApiConnector;

 	@Mock
	private CommonRequestHeader commonRequestHeader;

	@InjectMocks
	private KPDRR001Impl kpdrR001 = new KPDRR001Impl()
	{
		@Override
	   	protected CommonRequestHeader getRequestHeader() {
			return commonRequestHeader;
	   	}
	};

	@Before
	public void setUp() throws Exception {

		MockitoAnnotations.initMocks(this);

		context = new Context();
		ThreadContext.set(context);
		TransactionRequest tRequest = new TransactionRequest();
		Map<RequestHeaderParamsName, Object> headerParamsMap = new HashMap<>();

		when(commonRequestHeader.getHeaderParameter(RequestHeaderParamsName.ENTITYCODE)).thenReturn("0182");
		when(commonRequestHeader.getHeaderParameter(RequestHeaderParamsName.COUNTRYCODE)).thenReturn("ES");
		when(commonRequestHeader.getHeaderParameter(RequestHeaderParamsName.USERCODE)).thenReturn("123456789");

		when(applicationConfigurationService.getDefaultProperty(eq(Constants.TOTALS_INFO), anyString())).thenReturn(properties());
		when(applicationConfigurationService.getDefaultProperty(eq(Constants.CARD_ID_LOCAL), anyString())).thenReturn("TRUE");
		when(applicationConfigurationService.getDefaultProperty(eq(Constants.TYPES_PARTICIPANTS), anyString())).thenReturn("[\n" +
				"  {\n" +
				"    \"typeName\": \"TITULAR\",\n" +
				"    \"order\": 1,\n" +
				"    \"startDate\": \"2022-01-01\"\n" +
				"  },\n" +
				"  {\n" +
				"    \"typeName\": \"AUTORIZADO\",\n" +
				"    \"order\": 2,\n" +
				"    \"startDate\": \"2023-01-01\"\n" +
				"  }\n" +
				"]");


	}

	public void setUp2() throws Exception {

		MockitoAnnotations.initMocks(this);

		context2 = new Context();
		ThreadContext.set(context2);
		Map<RequestHeaderParamsName, Object> headerParamsMap = new HashMap<>();

		when(commonRequestHeader.getHeaderParameter(RequestHeaderParamsName.ENTITYCODE)).thenReturn("0182");
		when(commonRequestHeader.getHeaderParameter(RequestHeaderParamsName.COUNTRYCODE)).thenReturn("ES");
		when(commonRequestHeader.getHeaderParameter(RequestHeaderParamsName.USERCODE)).thenReturn("123456789");

		when(applicationConfigurationService.getDefaultProperty(eq(Constants.TOTALS_INFO), anyString())).thenReturn("FALSE");
		when(applicationConfigurationService.getDefaultProperty(eq(Constants.CARD_ID_LOCAL), anyString())).thenReturn("TRUE");
		when(applicationConfigurationService.getDefaultProperty(eq(Constants.TYPES_PARTICIPANTS), anyString())).thenReturn("[\n" +
				"  {\n" +
				"    \"typeName\": \"TITULAR\",\n" +
				"    \"order\": 1,\n" +
				"    \"startDate\": \"2022-01-01\"\n" +
				"  },\n" +
				"  {\n" +
				"    \"typeName\": \"AUTORIZADO\",\n" +
				"    \"order\": 2,\n" +
				"    \"startDate\": \"2023-01-01\"\n" +
				"  }\n" +
				"]");


	}

	@Test
	public void executeTestDebit() throws Exception {
		setUp();
		kpdrR001.executeGetCardDetail(null, null, null);
		Assert.assertEquals(1, context.getAdviceList().size());

		context.getAdviceList().clear();

		kpdrR001.executeGetCardDetail("1234", null, null);
		Assert.assertEquals(1, context.getAdviceList().size());

		context.getAdviceList().clear();

		when(jdbcUtils.queryForMap(eq(Constants.QUERY_CARDS), anyMap())).thenReturn(tablaCards(true));
		when(jdbcUtils.queryForList(eq(Constants.QUERY_BALANCES), anyMap())).thenReturn(tablaBalances());
		when(kcmcR001.executeGetCard(anyString())).thenReturn(kcmcResponse("DEBIT", "NORMAL_PLASTIC", true));
		when(ksanRE01.executeGetContract(anyString(), anyString(), anyString(), anyString()))
				.thenReturn(ksanResponse());
		when(applicationConfigurationService.getProperty(anyString())).thenReturn(properties());
		when(ksmkR002.execute(anyList(), anyString(), anyString(), anyObject())).thenReturn(responseKSMk(true));
		EntityDTO outKCOG014 = new EntityDTO();
		outKCOG014.setName("BBVA");
		when(kcogR014.executeDetailEntity(anyString(), anyString(), anyString())).thenReturn(outKCOG014);
		BranchDTO outKCOG015 = new BranchDTO();
		outKCOG015.setName("banco bbva");
		when(kcogR015.executeDetailBranch(anyString(), anyString(), anyString())).thenReturn(outKCOG015);

		List<ContractParticipant> salidaBBDD = new ArrayList<>();
		ContractParticipant contractParticipant = new ContractParticipant();
		contractParticipant.setCustomerId("1235");
		salidaBBDD.add(contractParticipant);
		contractParticipant.setCounterpartId("123");
		contractParticipant.setTypePerson("F");
		contractParticipant.setFirstName("pepe");
		contractParticipant.setLastName("bolo");
		ParticipantRelationship participantRelationship = new ParticipantRelationship();
		participantRelationship.setTypeName("HOLDER");
		contractParticipant.setParticipantRelationship(participantRelationship);

		when(ksanre02.executeGetContractParticipants(anyString(), anyObject())).thenReturn(salidaBBDD);

		CardType cardType = new CardType();
		DebitCard debit = new DebitCard();

		AvailableBalance availableBalance = new AvailableBalance();
		debit.setAvailableBalance(availableBalance);
		cardType.setDebitCard(debit);
		when(kpdrRX01.executeGetRealTimeCard(anyString(), anyString(), anyString()))
				.thenReturn(this.responseMultiCountry(cardType));

		ResponseEntity<String> salidaMock = getStringResponseEntity();

		when(internalApiConnector.exchange(eq("covers"), any(), any(), (Class) anyObject()))
				.thenReturn(salidaMock);

		kpdrR001.executeGetCardDetail("1234", null, "1235");
		Assert.assertEquals(0, context.getAdviceList().size());

		CreditCard credit = new CreditCard();

		credit.setGrantedCredits(new ArrayList<>());
		credit.setAvailableBalance(new AvailableBalance());
		credit.setDisposedBalance(new DisposedBalance());
		cardType.setCreditCard(credit);
		cardType.setDebitCard(null);


		when(kcogR014.executeDetailEntity(anyString(), anyString(), anyString())).thenReturn(null);
		when(kcogR015.executeDetailBranch(anyString(), anyString(), anyString())).thenReturn(null);

		when(kpdrRX01.executeGetRealTimeCard(anyString(), anyString(), anyString()))
				.thenReturn(this.responseMultiCountry(cardType));

		kpdrR001.executeGetCardDetail("1234", null, "1235");
		Assert.assertEquals(0, context.getAdviceList().size());

		RealTimeCard responseLocal = this.responseMultiCountry(cardType);

		when(kpdrRX01.executeGetRealTimeCard(anyString(), anyString(), anyString()))
				.thenReturn(responseLocal);
		LinkedList<Advice> adviceList = new LinkedList<>();
		Advice advice = new Advice();
		advice.setCode("dcfecdc");
		advice.setDescription("cfcfcf");
		advice.setType(AdviceType.D);
		adviceList.add(advice);
		context.setAdviceList(adviceList);
		kpdrR001.executeGetCardDetail("1234", null, "1235");
		Assert.assertEquals(0, context.getAdviceList().size());
	}

	@Test
	public void testRX_null() throws Exception {
		setUp();
		kpdrR001.executeGetCardDetail(null, null, null);
		Assert.assertEquals(1, context.getAdviceList().size());

		context.getAdviceList().clear();

		kpdrR001.executeGetCardDetail("1234", null, null);
		Assert.assertEquals(1, context.getAdviceList().size());

		context.getAdviceList().clear();

		when(jdbcUtils.queryForMap(eq(Constants.QUERY_CARDS), anyMap())).thenReturn(tablaCards(true));
		when(jdbcUtils.queryForList(eq(Constants.QUERY_BALANCES), anyMap())).thenReturn(tablaBalances());
		when(kcmcR001.executeGetCard(anyString())).thenReturn(kcmcResponse("DEBIT", "NORMAL_PLASTIC", true));
		when(ksanRE01.executeGetContract(anyString(), anyString(), anyString(), anyString()))
				.thenReturn(ksanResponse());
		when(applicationConfigurationService.getProperty(anyString())).thenReturn(properties());
		when(ksmkR002.execute(anyList(), anyString(), anyString(), anyObject())).thenReturn(responseKSMk(true));
		EntityDTO outKCOG014 = new EntityDTO();
		outKCOG014.setName("BBVA");
		when(kcogR014.executeDetailEntity(anyString(), anyString(), anyString())).thenReturn(outKCOG014);
		BranchDTO outKCOG015 = new BranchDTO();
		outKCOG015.setName("banco bbva");
		when(kcogR015.executeDetailBranch(anyString(), anyString(), anyString())).thenReturn(outKCOG015);

		List<ContractParticipant> salidaBBDD = new ArrayList<>();
		ContractParticipant contractParticipant = new ContractParticipant();
		contractParticipant.setCustomerId("1235");
		salidaBBDD.add(contractParticipant);
		contractParticipant.setCounterpartId("123");
		contractParticipant.setTypePerson("F");
		contractParticipant.setFirstName("pepe");
		contractParticipant.setLastName("bolo");
		ParticipantRelationship participantRelationship = new ParticipantRelationship();
		participantRelationship.setTypeName("HOLDER");
		contractParticipant.setParticipantRelationship(participantRelationship);

		when(ksanre02.executeGetContractParticipants(anyString(), anyObject())).thenReturn(salidaBBDD);

		CardType cardType = new CardType();
		DebitCard debit = new DebitCard();

		AvailableBalance availableBalance = new AvailableBalance();
		debit.setAvailableBalance(availableBalance);
		cardType.setDebitCard(debit);
		when(kpdrRX01.executeGetRealTimeCard(anyString(), anyString(), anyString()))
				.thenReturn(null);

		ResponseEntity<String> salidaMock = getStringResponseEntity();

		when(internalApiConnector.exchange(eq("covers"), any(), any(), (Class) anyObject()))
				.thenReturn(salidaMock);

		kpdrR001.executeGetCardDetail("1234", null, "1235");
		Assert.assertEquals(0, context.getAdviceList().size());
	}

	@Test
	public void testKSANCoexistence() throws Exception {
		setUp();
		kpdrR001.executeGetCardDetail(null, null, null);
		Assert.assertEquals(1, context.getAdviceList().size());

		context.getAdviceList().clear();

		kpdrR001.executeGetCardDetail("1234", null, null);
		Assert.assertEquals(1, context.getAdviceList().size());

		context.getAdviceList().clear();

		when(jdbcUtils.queryForMap(eq(Constants.QUERY_CARDS), anyMap())).thenReturn(tablaCards(true));
		when(jdbcUtils.queryForList(eq(Constants.QUERY_BALANCES), anyMap())).thenReturn(tablaBalances());
		when(kcmcR001.executeGetCard(anyString())).thenReturn(kcmcResponse("DEBIT", "NORMAL_PLASTIC", true));

		when(applicationConfigurationService.getDefaultProperty(Constants.COEXISTENCE, Constants.NO)).thenReturn(Constants.YES);
		when(ksanRE01.executeGetContractCoexistence(anyObject())).thenReturn(ksanResponse());

		when(applicationConfigurationService.getProperty(anyString())).thenReturn(properties());

		when(ksmkR002.execute(anyList(), anyString(), anyString(), anyObject())).thenReturn(responseKSMk(true));
		EntityDTO outKCOG014 = new EntityDTO();
		outKCOG014.setName("BBVA");
		when(kcogR014.executeDetailEntity(anyString(), anyString(), anyString())).thenReturn(outKCOG014);
		BranchDTO outKCOG015 = new BranchDTO();
		outKCOG015.setName("banco bbva");
		when(kcogR015.executeDetailBranch(anyString(), anyString(), anyString())).thenReturn(outKCOG015);

		List<ContractParticipant> salidaBBDD = new ArrayList<>();
		ContractParticipant contractParticipant = new ContractParticipant();
		contractParticipant.setCustomerId("1235");
		salidaBBDD.add(contractParticipant);
		contractParticipant.setCounterpartId("123");
		contractParticipant.setTypePerson("F");
		contractParticipant.setFirstName("pepe");
		contractParticipant.setLastName("bolo");
		ParticipantRelationship participantRelationship = new ParticipantRelationship();
		participantRelationship.setTypeName("HOLDER");
		contractParticipant.setParticipantRelationship(participantRelationship);


		when(ksanre02.executeGetContractParticipants(anyString(), anyObject())).thenReturn(salidaBBDD);

		CardType cardType = new CardType();
		DebitCard debit = new DebitCard();

		AvailableBalance availableBalance = new AvailableBalance();
		debit.setAvailableBalance(availableBalance);
		cardType.setDebitCard(debit);
		when(kpdrRX01.executeGetRealTimeCard(anyString(), anyString(), anyString()))
				.thenReturn(this.responseMultiCountry(cardType));

		ResponseEntity<String> salidaMock = getStringResponseEntity();

		when(internalApiConnector.exchange(eq("covers"), any(), any(), (Class) anyObject()))
				.thenReturn(salidaMock);

		kpdrR001.executeGetCardDetail("1234", null, "1235");
		Assert.assertEquals(0, context.getAdviceList().size());
	}

	@Test
	public void testTotals1() throws Exception {
		setUp();
		kpdrR001.executeGetCardDetail(null, null, null);
		Assert.assertEquals(1, context.getAdviceList().size());

		context.getAdviceList().clear();

		kpdrR001.executeGetCardDetail("1234", null, null);
		Assert.assertEquals(1, context.getAdviceList().size());

		context.getAdviceList().clear();

		when(jdbcUtils.queryForMap(eq(Constants.QUERY_CARDS), anyMap())).thenReturn(tablaCards(true));
		when(jdbcUtils.queryForList(eq(Constants.QUERY_BALANCES), anyMap())).thenReturn(tablaBalances());
		when(kcmcR001.executeGetCard(anyString())).thenReturn(null);
		when(ksanRE01.executeGetContract(anyString(), anyString(), anyString(), anyString()))
				.thenReturn(ksanResponse());
		when(applicationConfigurationService.getProperty(anyString())).thenReturn(properties());
		when(ksmkR002.execute(anyList(), anyString(), anyString(), anyObject())).thenReturn(responseKSMk(true));
		EntityDTO outKCOG014 = new EntityDTO();
		outKCOG014.setName("BBVA");
		when(kcogR014.executeDetailEntity(anyString(), anyString(), anyString())).thenReturn(outKCOG014);
		BranchDTO outKCOG015 = new BranchDTO();
		outKCOG015.setName("banco bbva");
		when(kcogR015.executeDetailBranch(anyString(), anyString(), anyString())).thenReturn(outKCOG015);

		List<ContractParticipant> salidaBBDD = new ArrayList<>();
		ContractParticipant contractParticipant = new ContractParticipant();
		contractParticipant.setCustomerId("1235");
		salidaBBDD.add(contractParticipant);
		contractParticipant.setCounterpartId("123");
		contractParticipant.setTypePerson("F");
		contractParticipant.setFirstName("pepe");
		contractParticipant.setLastName("bolo");
		ParticipantRelationship participantRelationship = new ParticipantRelationship();
		participantRelationship.setTypeName("HOLDER");
		contractParticipant.setParticipantRelationship(participantRelationship);

		when(ksanre02.executeGetContractParticipants(anyString(), anyObject())).thenReturn(null);


		CardType cardType = new CardType();
		DebitCard debit = new DebitCard();

		AvailableBalance availableBalance = new AvailableBalance();
		debit.setAvailableBalance(availableBalance);
		cardType.setDebitCard(debit);
		when(kpdrRX01.executeGetRealTimeCard(anyString(), anyString(), anyString()))
				.thenReturn(this.responseMultiCountry(cardType));

		ResponseEntity<String> salidaMock = getStringResponseEntity();

		when(internalApiConnector.exchange(eq("covers"), any(), any(), (Class) anyObject()))
				.thenReturn(salidaMock);

		kpdrR001.executeGetCardDetail("1234", null, "1235");
		Assert.assertEquals(0, context.getAdviceList().size());
	}

	private static ResponseEntity<String> getStringResponseEntity() {
		String body = "{\"data\":[[{\"key\":\"metadata\",\"value\":\"{\\\"bin\\\": \\\"123412\\\", \\\"codProd\\\":\\\"3412341234\\\", \\\"issueDate\\\": \\\"2017-08-16\\\", \\\"short_description\\\": \\\"VISA\\\", \\\"long_description\\\": \\\"Tarjeta VISA Blue Joven\\\", \\\"type\\\":{\\\"id\\\":\\\"LigaBBVA\\\", \\\"name\\\":\\\"Liga BBVA\\\"}}\"},{\"key\":\"bin\",\"value\":\"481514\"},{\"key\":\"codProd\",\"value\":\"00000000DW\"},{\"key\":\"isBackImage\",\"value\":\"true\"},{\"key\":\"isDefaultImage\",\"value\":\"false\"},{\"key\":\"url\",\"value\":\"http:\\\\\\\\aem.bbva.com\\\\481514_00000000DW.png$1width=600&height=400\"},{\"key\":\"issueDate\",\"value\":\"2015-01-01\"},{\"key\":\"group\",\"value\":\"PS_123456\"},{\"key\":\"subgroup\",\"value\":\"OS_123456\"}],[{\"key\":\"metadata\",\"value\":\"{\\\"bin\\\": \\\"123412\\\", \\\"codProd\\\":\\\"3412341234\\\", \\\"issueDate\\\": \\\"2017-08-16\\\", \\\"short_description\\\": \\\"VISA\\\", \\\"long_description\\\": \\\"Tarjeta VISA Blue Joven\\\", \\\"type\\\":{\\\"id\\\":\\\"LigaBBVA\\\", \\\"name\\\":\\\"Liga BBVA\\\"}}\"},{\"key\":\"bin\",\"value\":\"481514\"},{\"key\":\"codProd\",\"value\":\"00000000DW\"},{\"key\":\"isBackImage\",\"value\":\"false\"},{\"key\":\"isDefaultImage\",\"value\":\"false\"},{\"key\":\"url\",\"value\":\"http:\\\\\\\\aem.bbva.com\\\\481514_00000000DW.png$2width=600&height=400\"},{\"key\":\"issueDate\",\"value\":\"2015-01-01\"},{\"key\":\"group\",\"value\":\"PS_123456\"},{\"key\":\"subgroup\",\"value\":\"OS_123456\"}]]}";

		return (ResponseEntity<String>) new ResponseEntity(body, HttpStatus.ACCEPTED);

	}


	@Test
	public void executeTestDebitPE() throws Exception {
		setUp();
		kpdrR001.executeGetCardDetail(null, null, null);
		Assert.assertEquals(1, context.getAdviceList().size());

		context.getAdviceList().clear();

		kpdrR001.executeGetCardDetail("1234", null, null);
		Assert.assertEquals(1, context.getAdviceList().size());

		context.getAdviceList().clear();
		when(jdbcUtils.queryForMap(eq(Constants.QUERY_CARDS), anyMap())).thenReturn(tablaCards(true));
		when(jdbcUtils.queryForList(eq(Constants.QUERY_BALANCES), anyMap())).thenReturn(tablaBalances());
		when(kcmcR001.executeGetCard(anyString())).thenReturn(kcmcResponse("DEBIT", "NORMAL_PLASTIC", true));
		when(ksanRE01.executeGetContract(anyString(), anyString(), anyString(), anyString()))
				.thenReturn(ksanResponse());
		when(applicationConfigurationService.getProperty(anyString())).thenReturn(properties());
		when(applicationConfigurationService.getProperty(Constants.COUNTRYCODE)).thenReturn("PE");
		when(ksmkR002.execute(anyList(), anyString(), anyString(), anyObject())).thenReturn(responseKSMk(true));
		EntityDTO outKCOG014 = new EntityDTO();
		outKCOG014.setName("BBVA");
		when(kcogR014.executeDetailEntity(anyString(), anyString(), anyString())).thenReturn(outKCOG014);
		BranchDTO outKCOG015 = new BranchDTO();
		outKCOG015.setName("banco bbva");
		when(kcogR015.executeDetailBranch(anyString(), anyString(), anyString())).thenReturn(outKCOG015);

		List<ContractParticipant> salidaBBDD = new ArrayList<>();
		ContractParticipant contractParticipant = new ContractParticipant();
		contractParticipant.setCustomerId("1235");
		salidaBBDD.add(contractParticipant);
		contractParticipant.setCounterpartId("123");
		contractParticipant.setTypePerson("F");
		contractParticipant.setFirstName("pepe");
		contractParticipant.setLastName("bolo");
		ParticipantRelationship participantRelationship = new ParticipantRelationship();
		participantRelationship.setTypeName("HOLDER");
		contractParticipant.setParticipantRelationship(participantRelationship);

		when(ksanre02.executeGetContractParticipants(anyString(), anyObject())).thenReturn(salidaBBDD);

		CardType cardType = new CardType();
		DebitCard debit = new DebitCard();

		AvailableBalance availableBalance = new AvailableBalance();
		debit.setAvailableBalance(availableBalance);
		cardType.setDebitCard(debit);
		when(kpdrRX01.executeGetRealTimeCard(anyString(), anyString(), anyString()))
				.thenReturn(this.responseMultiCountry(cardType));

		ResponseEntity<String> salidaMock = getStringResponseEntity();

		when(internalApiConnector.exchange(eq("covers"), any(), any(), (Class) anyObject()))
				.thenReturn(salidaMock);

		kpdrR001.executeGetCardDetail("1234", null, "1235");
		Assert.assertEquals(0, context.getAdviceList().size());

		CreditCard credit = new CreditCard();

		credit.setGrantedCredits(new ArrayList<>());
		credit.setAvailableBalance(new AvailableBalance());
		credit.setDisposedBalance(new DisposedBalance());
		cardType.setCreditCard(credit);
		cardType.setDebitCard(null);

		when(kpdrRX01.executeGetRealTimeCard(anyString(), anyString(), anyString()))
				.thenReturn(this.responseMultiCountry(cardType));

		kpdrR001.executeGetCardDetail("1234", null, "1235");
		Assert.assertEquals(0, context.getAdviceList().size());
	}

	@Test
	public void executeTestHolderNameNull() throws Exception {
		setUp();
		kpdrR001.executeGetCardDetail(null, null, null);
		Assert.assertEquals(1, context.getAdviceList().size());

		context.getAdviceList().clear();

		kpdrR001.executeGetCardDetail("1234", null, null);
		Assert.assertEquals(1, context.getAdviceList().size());

		context.getAdviceList().clear();

		when(jdbcUtils.queryForMap(eq(Constants.QUERY_CARDS), anyMap())).thenReturn(tablaCards(true));
		when(jdbcUtils.queryForList(eq(Constants.QUERY_BALANCES), anyMap())).thenReturn(tablaBalances());
		when(kcmcR001.executeGetCard(anyString())).thenReturn(kcmcResponse("DEBIT", "NORMAL_SUPPORT", true));
		when(ksanRE01.executeGetContract(anyString(), anyString(), anyString(), anyString()))
				.thenReturn(ksanResponse());
		when(applicationConfigurationService.getProperty(anyString())).thenReturn(properties());
		when(ksmkR002.execute(anyList(), anyString(), anyString(), anyObject())).thenReturn(responseKSMk(true));
		EntityDTO outKCOG014 = new EntityDTO();
		outKCOG014.setName("BBVA");
		when(kcogR014.executeDetailEntity(anyString(), anyString(), anyString())).thenReturn(outKCOG014);
		BranchDTO outKCOG015 = new BranchDTO();
		outKCOG015.setName("banco bbva");
		when(kcogR015.executeDetailBranch(anyString(), anyString(), anyString())).thenReturn(outKCOG015);

		List<ContractParticipant> salidaBBDD = new ArrayList<>();
		ContractParticipant contractParticipant = new ContractParticipant();
		contractParticipant.setCustomerId("1235");
		salidaBBDD.add(contractParticipant);
		contractParticipant.setCounterpartId("123");
		contractParticipant.setTypePerson("F");
		contractParticipant.setFirstName("pepe");
		contractParticipant.setLastName("bolo");
		ParticipantRelationship participantRelationship = new ParticipantRelationship();
		participantRelationship.setTypeName("HOLDER");
		contractParticipant.setParticipantRelationship(participantRelationship);

		when(ksanre02.executeGetContractParticipants(anyString(), anyObject())).thenReturn(null);

		CardType cardType = new CardType();
		DebitCard debit = new DebitCard();

		AvailableBalance availableBalance = new AvailableBalance();
		debit.setAvailableBalance(availableBalance);
		cardType.setDebitCard(debit);
		when(kpdrRX01.executeGetRealTimeCard(anyString(), anyString(), anyString()))
				.thenReturn(this.responseMultiCountry(cardType));

		ResponseEntity<String> salidaMock = getStringResponseEntity();

		when(internalApiConnector.exchange(eq("covers"), any(), any(), (Class) anyObject()))
				.thenReturn(salidaMock);

		kpdrR001.executeGetCardDetail("1234", null, "1235");
		Assert.assertEquals(0, context.getAdviceList().size());

		CreditCard credit = new CreditCard();

		credit.setGrantedCredits(new ArrayList<>());
		credit.setAvailableBalance(new AvailableBalance());
		credit.setDisposedBalance(new DisposedBalance());
		cardType.setCreditCard(credit);
		cardType.setDebitCard(null);


		when(kcogR014.executeDetailEntity(anyString(), anyString(), anyString())).thenReturn(null);
		when(kcogR015.executeDetailBranch(anyString(), anyString(), anyString())).thenReturn(null);

		when(kpdrRX01.executeGetRealTimeCard(anyString(), anyString(), anyString()))
				.thenReturn(this.responseMultiCountry(cardType));

		kpdrR001.executeGetCardDetail("1234", null, "1235");
		Assert.assertEquals(0, context.getAdviceList().size());
	}

	@Test
	public void executeTestHolderNameEmpty() throws Exception {
		setUp();
		kpdrR001.executeGetCardDetail(null, null, null);
		Assert.assertEquals(1, context.getAdviceList().size());

		context.getAdviceList().clear();

		kpdrR001.executeGetCardDetail("1234", null, null);
		Assert.assertEquals(1, context.getAdviceList().size());

		context.getAdviceList().clear();

		when(jdbcUtils.queryForMap(eq(Constants.QUERY_CARDS), anyMap())).thenReturn(tablaCards(true));
		when(jdbcUtils.queryForList(eq(Constants.QUERY_BALANCES), anyMap())).thenReturn(tablaBalances());
		when(kcmcR001.executeGetCard(anyString())).thenReturn(kcmcResponse("DEBIT", "NORMAL_SUPPORT", true));
		when(ksanRE01.executeGetContract(anyString(), anyString(), anyString(), anyString()))
				.thenReturn(ksanResponse());
		when(applicationConfigurationService.getProperty(anyString())).thenReturn(properties());
		when(ksmkR002.execute(anyList(), anyString(), anyString(), anyObject())).thenReturn(responseKSMk(true));
		EntityDTO outKCOG014 = new EntityDTO();
		outKCOG014.setName("BBVA");
		when(kcogR014.executeDetailEntity(anyString(), anyString(), anyString())).thenReturn(outKCOG014);
		BranchDTO outKCOG015 = new BranchDTO();
		outKCOG015.setName("banco bbva");
		when(kcogR015.executeDetailBranch(anyString(), anyString(), anyString())).thenReturn(outKCOG015);

		List<ContractParticipant> salidaBBDD = new ArrayList<>();
		ContractParticipant contractParticipant = new ContractParticipant();
		contractParticipant.setCustomerId("1235");

		contractParticipant.setCounterpartId("123");
		contractParticipant.setTypePerson("F");
		contractParticipant.setFirstName("pepe");
		contractParticipant.setLastName("bolo");
		ParticipantRelationship participantRelationship = new ParticipantRelationship();
		participantRelationship.setTypeName("HOLDER");
		contractParticipant.setParticipantRelationship(participantRelationship);

		when(ksanre02.executeGetContractParticipants(anyString(), anyObject())).thenReturn(salidaBBDD);


		CardType cardType = new CardType();
		DebitCard debit = new DebitCard();

		AvailableBalance availableBalance = new AvailableBalance();
		debit.setAvailableBalance(availableBalance);
		cardType.setDebitCard(debit);
		when(kpdrRX01.executeGetRealTimeCard(anyString(), anyString(), anyString()))
				.thenReturn(this.responseMultiCountry(cardType));

		ResponseEntity<String> salidaMock = getStringResponseEntity();

		when(internalApiConnector.exchange(eq("covers"), any(), any(), (Class) anyObject()))
				.thenReturn(salidaMock);

		kpdrR001.executeGetCardDetail("1234", null, "1235");
		Assert.assertEquals(0, context.getAdviceList().size());

		CreditCard credit = new CreditCard();

		credit.setGrantedCredits(new ArrayList<>());
		credit.setAvailableBalance(new AvailableBalance());
		credit.setDisposedBalance(new DisposedBalance());
		cardType.setCreditCard(credit);
		cardType.setDebitCard(null);


		when(kcogR014.executeDetailEntity(anyString(), anyString(), anyString())).thenReturn(null);
		when(kcogR015.executeDetailBranch(anyString(), anyString(), anyString())).thenReturn(null);

		when(kpdrRX01.executeGetRealTimeCard(anyString(), anyString(), anyString()))
				.thenReturn(this.responseMultiCountry(cardType));

		kpdrR001.executeGetCardDetail("1234", null, "1235");
		Assert.assertEquals(0, context.getAdviceList().size());
	}

	@Test
	public void executeTestCredit() throws Exception {

		setUp();
		when(jdbcUtils.queryForMap(eq(Constants.QUERY_CARDS), anyMap())).thenReturn(tablaCards(false));
		when(jdbcUtils.queryForList(eq(Constants.QUERY_BALANCES), anyMap())).thenReturn(tablaBalances());
		when(kcmcR001.executeGetCard(anyString())).thenReturn(kcmcResponse("CREDIT", "NORMAL_PLASTIC", false));
		when(ksmkR002.execute(anyList(), anyString(), anyString(), anyObject())).thenReturn(responseKSMk(true));
		when(applicationConfigurationService.getProperty(Constants.HAVE_TOKENIZE)).thenReturn("False");

		ResponseEntity<String> salidaMock = new ResponseEntity(null,  HttpStatus.ACCEPTED);
		when(internalApiConnector.exchange(eq("covers"), any(), any(), (Class) anyObject()))
				.thenReturn(salidaMock);
		EntityDTO outKCOG014 = new EntityDTO();
		outKCOG014.setName("BBVA");
		when(kcogR014.executeDetailEntity(anyString(), anyString(), anyString())).thenReturn(outKCOG014);
		BranchDTO outKCOG015 = new BranchDTO();
		outKCOG015.setName("banco bbva");
		when(kcogR015.executeDetailBranch(anyString(), anyString(), anyString())).thenReturn(outKCOG015);

		List<ContractParticipant> salidaBBDD = new ArrayList<>();
		ContractParticipant contractParticipant = new ContractParticipant();
		contractParticipant.setCustomerId("1235");
		salidaBBDD.add(contractParticipant);
		contractParticipant.setCounterpartId("123");
		contractParticipant.setTypePerson("F");
		contractParticipant.setFirstName("pepe");
		contractParticipant.setLastName("bolo");
		ParticipantRelationship participantRelationship = new ParticipantRelationship();
		participantRelationship.setTypeName("HOLDER");
		contractParticipant.setParticipantRelationship(participantRelationship);

		when(ksanre02.executeGetContractParticipants(anyString(), anyObject())).thenReturn(salidaBBDD);

		CardType cardType = new CardType();
		CreditCard credit = new CreditCard();

		credit.setGrantedCredits(new ArrayList<>());
		credit.setAvailableBalance(new AvailableBalance());
		credit.setDisposedBalance(new DisposedBalance());
		cardType.setCreditCard(credit);

		when(kpdrRX01.executeGetRealTimeCard(anyString(), anyString(), anyString()))
				.thenReturn(this.responseMultiCountry(cardType));

		List<Activation> act = new ArrayList<>();
		Activation acti = new Activation();

		act.add(acti);

		when(kcmcR001.executeGetActivations(anyString())).thenReturn(act);
		when(ksanRE01.executeGetContract(anyString(), anyString(), anyString(), anyString()))
				.thenReturn(ksanResponse());
		when(applicationConfigurationService.getProperty(anyString())).thenReturn(properties());
		when(applicationConfigurationService.getProperty(Constants.COUNTRYCODE)).thenReturn("PE");

		kpdrR001.executeGetCardDetail("1234", "activations", "1235");
		Assert.assertEquals(0, context.getAdviceList().size());

		DebitCard debit = new DebitCard();

		AvailableBalance availableBalance = new AvailableBalance();
		debit.setAvailableBalance(availableBalance);
		cardType.setDebitCard(debit);
		cardType.setCreditCard(null);
		when(kpdrRX01.executeGetRealTimeCard(anyString(), anyString(), anyString()))
			.thenReturn(this.responseMultiCountry(cardType));

		kpdrR001.executeGetCardDetail("1234", "activations", "1235");
		Assert.assertEquals(0, context.getAdviceList().size());
}

	@Test
	public void executeTestCreditPE() throws Exception {

		setUp();
		when(jdbcUtils.queryForMap(eq(Constants.QUERY_CARDS), anyMap())).thenReturn(tablaCards(false));
		when(jdbcUtils.queryForList(eq(Constants.QUERY_BALANCES), anyMap())).thenReturn(tablaBalances());
		when(kcmcR001.executeGetCard(anyString())).thenReturn(kcmcResponse("CREDIT", "NORMAL_PLASTIC", false));
		when(ksmkR002.execute(anyList(), anyString(), anyString(), anyObject())).thenReturn(responseKSMk(true));
		when(applicationConfigurationService.getProperty(Constants.HAVE_TOKENIZE)).thenReturn("False");
		ResponseEntity<String> salidaMock = new ResponseEntity(null,  HttpStatus.ACCEPTED);
		when(internalApiConnector.exchange(eq("covers"), any(), any(), (Class) anyObject()))
				.thenReturn(salidaMock);
		EntityDTO outKCOG014 = new EntityDTO();
		outKCOG014.setName("BBVA");
		when(kcogR014.executeDetailEntity(anyString(), anyString(), anyString())).thenReturn(outKCOG014);
		BranchDTO outKCOG015 = new BranchDTO();
		outKCOG015.setName("banco bbva");
		when(kcogR015.executeDetailBranch(anyString(), anyString(), anyString())).thenReturn(outKCOG015);

		List<ContractParticipant> salidaBBDD = new ArrayList<>();
		ContractParticipant contractParticipant = new ContractParticipant();
		contractParticipant.setCustomerId("1235");
		salidaBBDD.add(contractParticipant);
		contractParticipant.setCounterpartId("123");
		contractParticipant.setTypePerson("F");
		contractParticipant.setFirstName("pepe");
		contractParticipant.setLastName("bolo");
		ParticipantRelationship participantRelationship = new ParticipantRelationship();
		participantRelationship.setTypeName("HOLDER");
		contractParticipant.setParticipantRelationship(participantRelationship);

		when(ksanre02.executeGetContractParticipants(anyString(), anyObject())).thenReturn(salidaBBDD);

		CardType cardType = new CardType();
		CreditCard credit = new CreditCard();

		credit.setGrantedCredits(new ArrayList<>());
		credit.setAvailableBalance(new AvailableBalance());
		credit.setDisposedBalance(new DisposedBalance());
		cardType.setCreditCard(credit);

		when(kpdrRX01.executeGetRealTimeCard(anyString(), anyString(), anyString()))
				.thenReturn(this.responseMultiCountry(cardType));

		List<Activation> act = new ArrayList<>();
		Activation acti = new Activation();

		act.add(acti);

		when(kcmcR001.executeGetActivations(anyString())).thenReturn(act);
		when(ksanRE01.executeGetContract(anyString(), anyString(), anyString(), anyString()))
				.thenReturn(ksanResponse());
		when(applicationConfigurationService.getProperty(anyString())).thenReturn(properties());

		kpdrR001.executeGetCardDetail("1234", "activations", "1235");
		Assert.assertEquals(0, context.getAdviceList().size());

		DebitCard debit = new DebitCard();

		AvailableBalance availableBalance = new AvailableBalance();
		debit.setAvailableBalance(availableBalance);
		cardType.setDebitCard(debit);
		cardType.setCreditCard(null);
		when(kpdrRX01.executeGetRealTimeCard(anyString(), anyString(), anyString()))
				.thenReturn(this.responseMultiCountry(cardType));

		kpdrR001.executeGetCardDetail("1234", "activations", "1235");
		Assert.assertEquals(0, context.getAdviceList().size());
	}

	@Test
	public void executeTestPrepaid() throws Exception {

		setUp();
		when(jdbcUtils.queryForMap(eq(Constants.QUERY_CARDS), anyMap())).thenReturn(tablaCards(true));
		when(jdbcUtils.queryForList(eq(Constants.QUERY_BALANCES), anyMap())).thenReturn(tablaBalances());
		when(kcmcR001.executeGetCard(anyString())).thenReturn(kcmcResponse("PREPAID", "NORMAL_PLASTIC", true));
		when(ksanRE01.executeGetContract(anyString(), anyString(), anyString(), anyString()))
				.thenReturn(ksanResponse());
		when(applicationConfigurationService.getProperty(anyString())).thenReturn(properties());
		when(ksmkR002.execute(anyList(), anyString(), anyString(), anyObject()))
				.thenReturn(responseKSMk(false));
		when(applicationConfigurationService.getProperty(Constants.HAVE_TOKENIZE)).thenReturn("False");
		EntityDTO outKCOG014 = new EntityDTO();
		outKCOG014.setName("BBVA");
		when(kcogR014.executeDetailEntity(anyString(), anyString(), anyString())).thenReturn(outKCOG014);
		BranchDTO outKCOG015 = new BranchDTO();
		outKCOG015.setName("banco bbva");
		when(kcogR015.executeDetailBranch(anyString(), anyString(), anyString())).thenReturn(outKCOG015);

		List<ContractParticipant> salidaBBDD = new ArrayList<>();
		ContractParticipant contractParticipant = new ContractParticipant();
		contractParticipant.setCustomerId("1235");
		salidaBBDD.add(contractParticipant);
		contractParticipant.setCounterpartId("123");
		contractParticipant.setTypePerson("F");
		contractParticipant.setFirstName("pepe");
		contractParticipant.setLastName("bolo");
		ParticipantRelationship participantRelationship = new ParticipantRelationship();
		participantRelationship.setTypeName("HOLDER");
		contractParticipant.setParticipantRelationship(participantRelationship);

		when(ksanre02.executeGetContractParticipants(anyString(), anyObject())).thenReturn(salidaBBDD);

		when(kpdrRX01.executeGetRealTimeCard(anyString(), anyString(), anyString()))
				.thenReturn(this.responseMultiCountry(null));

		ResponseEntity<String> salidaMock = new ResponseEntity(null,  HttpStatus.ACCEPTED);
		when(internalApiConnector.exchange(eq("covers"), any(), any(), (Class) anyObject()))
				.thenReturn(salidaMock);

		kpdrR001.executeGetCardDetail("1234", null, "1235");
		Assert.assertEquals(0, context.getAdviceList().size());
	}

	@Test
	public void executeTestVirtual() throws Exception {

		setUp();
		when(jdbcUtils.queryForMap(eq(Constants.QUERY_CARDS), anyMap())).thenReturn(tablaCards(true));
		when(jdbcUtils.queryForList(eq(Constants.QUERY_BALANCES), anyMap())).thenReturn(tablaBalances());
		when(kcmcR001.executeGetCard(anyString()))
				.thenReturn(kcmcResponse("VIRTUAL", Enums.VIRTUAL.getDescription(), false));
		when(ksanRE01.executeGetContract(anyString(), anyString(), anyString(), anyString()))
				.thenReturn(ksanResponse());
		when(applicationConfigurationService.getProperty(anyString())).thenReturn(properties());
		when(ksmkR002.execute(anyList(), anyString(), anyString(), anyObject()))
				.thenReturn(responseKSMk(false));
		when(applicationConfigurationService.getProperty(Constants.HAVE_TOKENIZE)).thenReturn("True");
		EntityDTO outKCOG014 = new EntityDTO();
		outKCOG014.setName("BBVA");
		when(kcogR014.executeDetailEntity(anyString(), anyString(), anyString())).thenReturn(outKCOG014);
		BranchDTO outKCOG015 = new BranchDTO();
		outKCOG015.setName("banco bbva");
		when(kcogR015.executeDetailBranch(anyString(), anyString(), anyString())).thenReturn(outKCOG015);

		List<ContractParticipant> salidaBBDD = new ArrayList<>();
		ContractParticipant contractParticipant = new ContractParticipant();
		contractParticipant.setCustomerId("1235");
		salidaBBDD.add(contractParticipant);
		contractParticipant.setCounterpartId("123");
		contractParticipant.setTypePerson("F");
		contractParticipant.setFirstName("pepe");
		contractParticipant.setLastName("bolo");
		ParticipantRelationship participantRelationship = new ParticipantRelationship();
		participantRelationship.setTypeName("HOLDER");
		contractParticipant.setParticipantRelationship(participantRelationship);

		when(ksanre02.executeGetContractParticipants(anyString(), anyObject())).thenReturn(salidaBBDD);

		CardType cardType = new CardType();
		VirtualCard virtual = new VirtualCard();

		virtual.setAvailableBalance(new AvailableBalance());
		cardType.setVirtualCard(virtual);

		when(kpdrRX01.executeGetRealTimeCard(anyString(), anyString(), anyString()))
				.thenReturn(this.responseMultiCountry(cardType));

		RestClientException exc = new HttpClientErrorException(HttpStatus.NOT_FOUND);
		when(internalApiConnector.exchange(eq("covers"), any(), any(), (Class) anyObject())).thenThrow(exc);

		kpdrR001.executeGetCardDetail("1234", null, "1235");
		Assert.assertEquals(0, context.getAdviceList().size());

		BusinessException bis = new BusinessException("", true);
		when(internalApiConnector.exchange(eq("covers"), any(), any(), (Class) anyObject())).thenThrow(bis);

		kpdrR001.executeGetCardDetail("1234", null, "1235");
		Assert.assertEquals(0, context.getAdviceList().size());

		TimeoutException tme = new TimeoutException("01");
		when(internalApiConnector.exchange(eq("covers"), any(), any(), (Class) anyObject())).thenThrow(tme);
		kpdrR001.executeGetCardDetail("1234", null, "1235");
		Assert.assertEquals(0, context.getAdviceList().size());

	}

	@Test
	public void executeTestExpands() throws Exception {

		setUp();
		when(jdbcUtils.queryForMap(eq(Constants.QUERY_CARDS), anyMap())).thenReturn(tablaCards(false));
		when(jdbcUtils.queryForList(eq(Constants.QUERY_BALANCES), anyMap())).thenReturn(tablaBalances());
		when(kcmcR001.executeGetCard(anyString())).thenReturn(kcmcResponse("PREPAID", "NORMAL_PLASTIC", true));
		when(ksanRE01.executeGetContract(anyString(), anyString(), anyString(), anyString()))
				.thenReturn(ksanResponse());
		when(applicationConfigurationService.getProperty(anyString())).thenReturn(properties());
		when(ksmkR002.execute(anyList(), anyString(), anyString(), anyObject())).thenReturn(responseKSMk(true));
		when(applicationConfigurationService.getProperty(Constants.CHANGE_GLOBAL)).thenReturn("N");
		when(applicationConfigurationService.getProperty(Constants.COUNTRYCODE)).thenReturn("PE");
		when(applicationConfigurationService.getProperty(Constants.ENTITYCODE)).thenReturn("0011");
		when(applicationConfigurationService.getProperty(Constants.HAVE_TOKENIZE)).thenReturn("True");
		when(kpdrRX01.executeGetRealTimeCard(anyString(), anyString(), anyString()))
				.thenReturn(this.responseMultiCountry(null));
		ResponseEntity<String> salidaMock = new ResponseEntity(null,  HttpStatus.ACCEPTED);
		when(internalApiConnector.exchange(eq("covers"), any(), any(), (Class) anyObject()))
				.thenReturn(salidaMock);
		EntityDTO outKCOG014 = new EntityDTO();
		outKCOG014.setName("BBVA");
		when(kcogR014.executeDetailEntity(anyString(), anyString(), anyString())).thenReturn(outKCOG014);
		BranchDTO outKCOG015 = new BranchDTO();
		outKCOG015.setName("banco bbva");
		when(kcogR015.executeDetailBranch(anyString(), anyString(), anyString())).thenReturn(outKCOG015);

		List<ContractParticipant> salidaBBDD = new ArrayList<>();
		ContractParticipant contractParticipant = new ContractParticipant();
		contractParticipant.setCustomerId("1235");
		salidaBBDD.add(contractParticipant);
		contractParticipant.setCounterpartId("123");
		contractParticipant.setTypePerson("F");
		contractParticipant.setFirstName("pepe");
		contractParticipant.setLastName("bolo");
		ParticipantRelationship participantRelationship = new ParticipantRelationship();
		participantRelationship.setTypeName("HOLDER");
		contractParticipant.setParticipantRelationship(participantRelationship);

		when(ksanre02.executeGetContractParticipants(anyString(), anyObject())).thenReturn(salidaBBDD);

		kpdrR001.executeGetCardDetail("1234", "indicators,activations,payment-methods,related-contracts", "1235");
		Assert.assertEquals(0, context.getAdviceList().size());
	}

	@Test
	public void executeTestVaiableHostMultiCountry() throws Exception {

		setUp();
		when(applicationConfigurationService.getDefaultProperty(eq(Constants.TOTALS_INFO), anyString()))
				.thenReturn("TRUE");

		when(kpdrRX01.executeGetCard(anyString(), anyString(), anyString())).thenReturn(new Card());
		EntityDTO outKCOG014 = new EntityDTO();
		outKCOG014.setName("BBVA");
		when(kcogR014.executeDetailEntity(anyString(), anyString(), anyString())).thenReturn(outKCOG014);
		BranchDTO outKCOG015 = new BranchDTO();
		outKCOG015.setName("banco bbva");
		when(kcogR015.executeDetailBranch(anyString(), anyString(), anyString())).thenReturn(outKCOG015);

        when(applicationConfigurationService.getDefaultProperty(Constants.APPLY_HOLDER_NAME_MASK, Constants.NO)).thenReturn(Constants.YES);
		kpdrR001.executeGetCardDetail("1234", "indicators,activations,payment-methods,related-contracts", "1235");
		Assert.assertEquals(0, context.getAdviceList().size());

		when(kpdrRX01.executeGetCard(anyString(), anyString(), anyString())).thenReturn(null);

		kpdrR001.executeGetCardDetail("1234", "indicators,activations,payment-methods,related-contracts", "1235");
		Assert.assertEquals(0, context.getAdviceList().size());
	}

	@Test
	public void executeTestSalidaKSAN() throws Exception {

		setUp();
		when(jdbcUtils.queryForMap(eq(Constants.QUERY_CARDS), anyMap())).thenReturn(tablaCards(true));
		when(jdbcUtils.queryForList(eq(Constants.QUERY_BALANCES), anyMap())).thenReturn(tablaBalances());
		when(kcmcR001.executeGetCard(anyString())).thenReturn(kcmcResponse("PREPAID", "NORMAL_PLASTIC", false));

		when(applicationConfigurationService.getProperty(anyString())).thenReturn(properties());
		when(ksmkR002.execute(anyList(), anyString(), anyString(), anyObject()))
				.thenReturn(responseKSMk(false));
		when(applicationConfigurationService.getProperty(Constants.HAVE_TOKENIZE)).thenReturn("False");

		List<ContractParticipant> listParticipants = new ArrayList<>();
		ContractParticipant contractParticipant = new ContractParticipant();
		contractParticipant.setFirstName("setFirstName");
		contractParticipant.setMiddleName("setMiddleName");
		contractParticipant.setLastName("setLastName");
		contractParticipant.setSecondLastName("setSecondLastName");
		listParticipants.add(contractParticipant);
		when(ksanre02.executeGetContractParticipants(anyString(), anyObject())).thenReturn(listParticipants);
		EntityDTO outKCOG014 = new EntityDTO();
		outKCOG014.setName("BBVA");
		when(kcogR014.executeDetailEntity(anyString(), anyString(), anyString())).thenReturn(outKCOG014);
		BranchDTO outKCOG015 = new BranchDTO();
		outKCOG015.setName("banco bbva");
		when(kcogR015.executeDetailBranch(anyString(), anyString(), anyString())).thenReturn(outKCOG015);

		when(kpdrRX01.executeGetCard(anyString(), anyString(), anyString())).thenReturn(null);

		kpdrR001.executeGetCardDetail("1234", null, "1235");
		Assert.assertEquals(0, context.getAdviceList().size());

		Card cardMulti = new Card();
		List<Image> images = new ArrayList<>();

		Image ima = new Image();
		ima.setUrl(
				"pg=0010&bin=491910&default_image=false&v=4&width=&height=&country=pe&app_id=com.bbva.wallet&issue_date=20130801&back=true&type=-001P");
		images.add(ima);
		cardMulti.setImages(images);
		when(kpdrRX01.executeGetCard(anyString(), anyString(), anyString())).thenReturn(cardMulti);

		ResponseEntity<String> salidaMock = new ResponseEntity(null,  HttpStatus.ACCEPTED);
		when(internalApiConnector.exchange(eq("covers"), any(), any(), (Class) anyObject()))
				.thenReturn(salidaMock);

		when(ksanRE01.executeGetContract(anyString(), anyString(), anyString(), anyString())).thenReturn(null);

        when(applicationConfigurationService.getDefaultProperty(Constants.APPLY_HOLDER_NAME_MASK, Constants.NO)).thenReturn(Constants.YES);
		kpdrR001.executeGetCardDetail("1234", null, "1235");
		Assert.assertEquals(0, context.getAdviceList().size());

		ContractOut ksanOut = new ContractOut();
		when(ksanRE01.executeGetContract(anyString(), anyString(), anyString(), anyString()))
				.thenReturn(ksanOut);

		kpdrR001.executeGetCardDetail("1234", null, "1235");
		Assert.assertEquals(0, context.getAdviceList().size());

		ksanOut.setMainRepresentationId("123");

		kpdrR001.executeGetCardDetail("1234", null, "1235");
		Assert.assertEquals(0, context.getAdviceList().size());

		List<RepresentationDetail> listDetail = new ArrayList<>();
		RepresentationDetail detail = new RepresentationDetail();
		detail.setCustView("1234");
		detail.setContractType("PAN");
		listDetail.add(detail);

		ksanOut.setRepresentationDetailList(listDetail);

		kpdrR001.executeGetCardDetail("1234", null, "1235");
		Assert.assertEquals(0, context.getAdviceList().size());

		kpdrR001.executeGetCardDetail("1234", null, "1235");
		Assert.assertEquals(0, context.getAdviceList().size());
	}

	@Test
	public void executeTestSalidaBalances() throws Exception{
		setUp();
		com.bbva.kcmc.dto.cardconditions.Card out = new com.bbva.kcmc.dto.cardconditions.Card();

		out.setId("0AeKFgbD0FXCsZzwJyzqIOUfWN");
		com.bbva.kcmc.dto.cardconditions.CardType cardType = new com.bbva.kcmc.dto.cardconditions.CardType();
		cardType.setId("");
		cardType.setPhysicalSupport("");
		GrantedCredit gran = new GrantedCredit();
		gran.setAmount(3.0);
		gran.setCurrency("EUR");
		cardType.setGrantedCredit(gran );
		PaymentType pay = new PaymentType();
		pay.setId("IMMEDIATE_PAYMENT");
		cardType.setPaymentType(pay );
		out.setCardType(cardType );

		when(jdbcUtils.queryForMap(eq(Constants.QUERY_CARDS), anyMap())).thenReturn(tablaCards(true));
		when(jdbcUtils.queryForList(eq(Constants.QUERY_BALANCES), anyMap())).thenReturn(new ArrayList<>());
		when(kcmcR001.executeGetCard(anyString())).thenReturn(out);
		when(ksanRE01.executeGetContract(anyString(),anyString(),anyString(),anyString())).thenReturn(ksanResponse());
		when(applicationConfigurationService.getProperty(anyString())).thenReturn(properties());
		when(ksmkR002.execute(anyList(), anyString(),anyString(),anyObject())).thenReturn(responseKSMk(false));
		when(applicationConfigurationService.getProperty(Constants.HAVE_TOKENIZE)).thenReturn("True");
		when(applicationConfigurationService.getProperty(Constants.APPLY_ENCRYPTED)).thenReturn("True");
		EntityDTO outKCOG014 = new EntityDTO();
		outKCOG014.setName("BBVA");
		when(kcogR014.executeDetailEntity(anyString(), anyString(),anyString())).thenReturn(outKCOG014);
		BranchDTO outKCOG015 = new BranchDTO();
		outKCOG015.setName("banco bbva");
		when(kcogR015.executeDetailBranch(anyString(), anyString(),anyString())).thenReturn(outKCOG015);

		when(ksanre02.executeGetContractParticipants(anyString(), anyObject())).thenReturn( new ArrayList<>());

		when(applicationConfigurationService.getProperty(Constants.APPLY_MASK)).thenReturn("True");
		when(applicationConfigurationService.getProperty(Constants.APPLY_COUNTRY)).thenReturn("PE");
		when(applicationConfigurationService.getProperty(Constants.LOCAL_MASK)).thenReturn("XDX");

		ContractRelationshipDetail responseKSANR8 = new ContractRelationshipDetail();
		List<ContractRelationship> contractRelationships =  new ArrayList<ContractRelationship>();
		ContractRelationship contractRelationship =  new ContractRelationship();
		contractRelationship.setContractId("Lude9o9WtIJe4vNxUVc2FOy/wl8c5J7S2qTueOOOHxX5pkv+mSMJcsE0Vg0B3KCrmjHth5EE26u4ApY=");
		contractRelationships.add(contractRelationship);
		responseKSANR8.setContractRelationships(contractRelationships);

		when(ksanR008.executeGetMainRelatedContractList(anyObject(), anyObject())).thenReturn(responseKSANR8);

		List<OutputDTO> responseKSMKR2 = new ArrayList<>();
		OutputDTO outputDTO = new OutputDTO();
		outputDTO.setData("dcdcdcdc");
		responseKSMKR2.add(outputDTO);
		when(ksmkR002.executeKSMKR002(anyObject(), anyString(), anyString(), anyObject())).thenReturn(responseKSMKR2);

		CardType cardTypeV = new CardType();
		VirtualCard virtual = new VirtualCard();

		virtual.setAvailableBalance(new AvailableBalance());
		cardTypeV.setVirtualCard(virtual);

		when(kpdrRX01.executeGetRealTimeCard(anyString(),anyString(),anyString())).thenReturn(null);

		RestClientException exc = new HttpClientErrorException(HttpStatus.NOT_FOUND);
		when(internalApiConnector.exchange(eq("covers"), any(), any(),(Class)anyObject())).thenThrow(exc);

		Assert.assertEquals(0, context.getAdviceList().size());

		context.getAdviceList().clear();

		out.getCardType().setPhysicalSupport("VIRTUAL");
		when(kcmcR001.executeGetCard(anyString())).thenReturn(out);
	}

	@Test
	public void executeTestUtilsEncry() throws Exception {
		setUp2();

		String cardId = "4551030044159715";

		ContractRelationshipDetail responseKSANR8 = new ContractRelationshipDetail();
		List<ContractRelationship> contractRelationships =  new ArrayList<>();
		ContractRelationship contractRelationship =  new ContractRelationship();
		contractRelationship.setContractId("Lude9o9WtIJe4vNxUVc2FOy/wl8c5J7S2qTueOOOHxX5pkv+mSMJcsE0Vg0B3KCrmjHth5EE26u4ApY=");
		contractRelationships.add(contractRelationship);
		responseKSANR8.setContractRelationships(contractRelationships);

		when(ksanR008.executeGetMainRelatedContractList(anyObject(), anyObject())).thenReturn(responseKSANR8);

		when(applicationConfigurationService.getProperty(Constants.HAVE_TOKENIZE)).thenReturn("True");
		when(applicationConfigurationService.getProperty(Constants.TOKENIZED_APP_NAME)).thenReturn("appName");
		when(applicationConfigurationService.getProperty(Constants.TOKENIZED_TYPE)).thenReturn("aes");
		when(applicationConfigurationService.getProperty(Constants.TOKENIZED_ORIGIN)).thenReturn("APX");
		when(applicationConfigurationService.getProperty(Constants.TOKENIZED_ENDPOINT)).thenReturn("APX");
		when(applicationConfigurationService.getProperty(Constants.APPLY_ENCRYPTED)).thenReturn("True");

		List<OutputDTO> responseKSMKR2 = new ArrayList<>();
		OutputDTO outputDTO = new OutputDTO();
		outputDTO.setData(cardId);
		responseKSMKR2.add(outputDTO);
		when(ksmkR002.executeKSMKR002(anyObject(), anyString(), anyString(), anyObject())).thenReturn(responseKSMKR2);


		when(ksanRE01.executeGetContract(anyString(), anyString(), anyString(), anyString())).thenReturn(ksanResponse());

		CreditCard credit = new CreditCard();
		CardType cardType = new CardType();
		credit.setGrantedCredits(new ArrayList<>());
		credit.setAvailableBalance(new AvailableBalance());
		credit.setDisposedBalance(new DisposedBalance());
		cardType.setCreditCard(credit);
		cardType.setDebitCard(null);
		when(kpdrRX01.executeGetRealTimeCard(anyString(), anyString(), anyString())).thenReturn(this.responseMultiCountry(cardType));
		when(kcmcR001.executeGetCard(anyString())).thenReturn(kcmcResponse("DEBIT", "NORMAL_SUPPORT", true));
		String body = "{\"data\":[[{\"key\":\"metadata\",\"value\":\"{\\\"bin\\\": \\\"123412\\\", \\\"codProd\\\":\\\"3412341234\\\", \\\"issueDate\\\": \\\"2017-08-16\\\", \\\"short_description\\\": \\\"VISA\\\", \\\"long_description\\\": \\\"Tarjeta VISA Blue Joven\\\", \\\"type\\\":{\\\"id\\\":\\\"LigaBBVA\\\", \\\"name\\\":\\\"Liga BBVA\\\"}}\"},{\"key\":\"bin\",\"value\":\"481514\"},{\"key\":\"codProd\",\"value\":\"00000000DW\"},{\"key\":\"isBackImage\",\"value\":\"true\"},{\"key\":\"isDefaultImage\",\"value\":\"false\"},{\"key\":\"url\",\"value\":\"http:\\\\\\\\aem.bbva.com\\\\481514_00000000DW.png$1width=600&height=400\"},{\"key\":\"issueDate\",\"value\":\"2015-01-01\"},{\"key\":\"group\",\"value\":\"PS_123456\"},{\"key\":\"subgroup\",\"value\":\"OS_123456\"}],[{\"key\":\"metadata\",\"value\":\"{\\\"bin\\\": \\\"123412\\\", \\\"codProd\\\":\\\"3412341234\\\", \\\"issueDate\\\": \\\"2017-08-16\\\", \\\"short_description\\\": \\\"VISA\\\", \\\"long_description\\\": \\\"Tarjeta VISA Blue Joven\\\", \\\"type\\\":{\\\"id\\\":\\\"LigaBBVA\\\", \\\"name\\\":\\\"Liga BBVA\\\"}}\"},{\"key\":\"bin\",\"value\":\"481514\"},{\"key\":\"codProd\",\"value\":\"00000000DW\"},{\"key\":\"isBackImage\",\"value\":\"false\"},{\"key\":\"isDefaultImage\",\"value\":\"false\"},{\"key\":\"url\",\"value\":\"http:\\\\\\\\aem.bbva.com\\\\481514_00000000DW.png$2width=600&height=400\"},{\"key\":\"issueDate\",\"value\":\"2015-01-01\"},{\"key\":\"group\",\"value\":\"PS_123456\"},{\"key\":\"subgroup\",\"value\":\"OS_123456\"}]]}";
		ResponseEntity<String> salidaMock = new ResponseEntity(body,  HttpStatus.ACCEPTED);
		when(internalApiConnector.exchange(eq("covers"), any(), any(), (Class) anyObject()))
				.thenReturn(salidaMock);

		when(kcmcR001.executeGetCard(anyString())).thenReturn(kcmcResponse("DEBIT", "NORMAL_PLASTIC", true));

		List<ContractParticipant> salidaBBDD = new ArrayList<>();
		ContractParticipant contractParticipant = new ContractParticipant();
		contractParticipant.setCustomerId("1235");
		salidaBBDD.add(contractParticipant);
		contractParticipant.setCounterpartId("123");
		contractParticipant.setTypePerson("F");
		contractParticipant.setFirstName("pepe");
		contractParticipant.setLastName("bolo");
		ParticipantRelationship participantRelationship = new ParticipantRelationship();
		participantRelationship.setTypeName("HOLDER");
		when(ksanre02.executeGetContractParticipants(anyString(), anyObject())).thenReturn(salidaBBDD);

		when(applicationConfigurationService.getProperty(Constants.APPLY_MASK)).thenReturn("True");
		when(this.applicationConfigurationService.getDefaultProperty(Constants.TOKENIZE_RESPONSE, "false")).thenReturn("true");
		when(applicationConfigurationService.getProperty(Constants.APPLY_COUNTRY)).thenReturn("PE");
		when(applicationConfigurationService.getProperty(Constants.LOCAL_MASK)).thenReturn("XDX");

		assertNotNull(kpdrR001.executeGetCardDetail(cardId, null, "PE0011014000100"));

	}

	@Test
	public void executeTestNoCards() throws Exception {
		setUp();

		com.bbva.apx.exception.db.NoResultException noResultException = new com.bbva.apx.exception.db.NoResultException("No result");
		when(jdbcUtils.queryForMap(eq(Constants.QUERY_CARDS), anyMap())).thenThrow(noResultException);
		Mockito.doReturn(Constants.NO).when(applicationConfigurationService).getDefaultProperty(Constants.CARDS_TOTALS,Constants.YES);
		when(jdbcUtils.queryForList(eq(Constants.QUERY_BALANCES), anyMap())).thenReturn(tablaBalances());
		when(kcmcR001.executeGetCard(anyString())).thenReturn(kcmcResponse("DEBIT", "NORMAL_PLASTIC", true));
		when(ksanRE01.executeGetContract(anyString(), anyString(), anyString(), anyString()))
				.thenReturn(ksanResponse());
		when(applicationConfigurationService.getProperty(anyString())).thenReturn(properties());
		when(ksmkR002.execute(anyList(), anyString(), anyString(), anyObject())).thenReturn(responseKSMk(true));
		EntityDTO outKCOG014 = new EntityDTO();
		outKCOG014.setName("BBVA");
		when(kcogR014.executeDetailEntity(anyString(), anyString(), anyString())).thenReturn(outKCOG014);
		BranchDTO outKCOG015 = new BranchDTO();
		outKCOG015.setName("banco bbva");
		when(kcogR015.executeDetailBranch(anyString(), anyString(), anyString())).thenReturn(outKCOG015);

		List<ContractParticipant> salidaBBDD = new ArrayList<>();
		ContractParticipant contractParticipant = new ContractParticipant();
		contractParticipant.setCustomerId("1235");
		salidaBBDD.add(contractParticipant);
		contractParticipant.setCounterpartId("123");
		contractParticipant.setTypePerson("F");
		ParticipantRelationship participantRelationship = new ParticipantRelationship();
		participantRelationship.setTypeName("HOLDER");
		contractParticipant.setParticipantRelationship(participantRelationship);

		when(ksanre02.executeGetContractParticipants(anyString(), anyObject())).thenReturn(salidaBBDD);

		CardType cardType = new CardType();
		DebitCard debit = new DebitCard();

		AvailableBalance availableBalance = new AvailableBalance();
		debit.setAvailableBalance(availableBalance);
		cardType.setDebitCard(debit);
		when(kpdrRX01.executeGetRealTimeCard(anyString(), anyString(), anyString()))
				.thenReturn(this.responseMultiCountry(cardType));

		ResponseEntity<String> salidaMock = getStringResponseEntity();

		when(internalApiConnector.exchange(eq("covers"), any(), any(), (Class) anyObject()))
				.thenReturn(salidaMock);

		kpdrR001.executeGetCardDetail("1234", null, "1235");
		Assert.assertEquals(0, context.getAdviceList().size());

		CreditCard credit = new CreditCard();

		credit.setGrantedCredits(new ArrayList<>());
		credit.setAvailableBalance(new AvailableBalance());
		credit.setDisposedBalance(new DisposedBalance());
		cardType.setCreditCard(credit);
		cardType.setDebitCard(null);
		when(applicationConfigurationService.getProperty("brandAssociation.id.rwerw")).thenReturn("");
		when(kpdrRX01.executeGetRealTimeCard(anyString(), anyString(), anyString()))
				.thenReturn(this.responseMultiCountry(cardType));

		kpdrR001.executeGetCardDetail("1234", null, "1235");
		Assert.assertEquals(0, context.getAdviceList().size());
		Mockito.doReturn(Constants.YES).when(applicationConfigurationService).getDefaultProperty(Constants.CARDS_TOTALS,Constants.YES);
		kpdrR001.executeGetCardDetail("1234", null, "1235");
		List<Map<String, Object>> out = new ArrayList<>();
		Map<String, Object> balance1 = new HashMap<>();
		Map<String, Object> balance4 = new HashMap<>();
		balance1.put((CBalances.BALANCE_TYPE.getDescription()), "available");
		balance1.put((CBalances.BALANCE_IND_TYPE.getDescription()), "curr");
		balance1.put((CBalances.CURRENCY.getDescription()), "PEN");
		balance1.put((CBalances.AMOUNT.getDescription()), new BigDecimal("123.21"));
		balance4.put((CBalances.BALANCE_TYPE.getDescription()), "disposed");
		balance4.put((CBalances.BALANCE_IND_TYPE.getDescription()), "curr");
		balance4.put((CBalances.CURRENCY.getDescription()), "PEN");
		balance4.put((CBalances.AMOUNT.getDescription()), new BigDecimal("123.21"));
		balance4.put((CBalances.SECOND_AMOUNT.getDescription()), new BigDecimal("123.21"));
		out.add(balance1);
		out.add(balance4);
		when(jdbcUtils.queryForList(eq(Constants.QUERY_BALANCES), anyMap())).thenReturn(out);
		Mockito.doReturn(Constants.NO).when(applicationConfigurationService).getDefaultProperty(Constants.CARDS_TOTALS,Constants.YES);
		when(applicationConfigurationService.getProperty("brandAssociation.id.rwerw")).thenReturn(null);
		kpdrR001.executeGetCardDetail("1234", null, "1235");
		Assert.assertEquals(0, context.getAdviceList().size());
		List<Map<String, Object>> out2 = new ArrayList<>();
		Map<String, Object> balance2 = new HashMap<>();
		balance2.put((CBalances.BALANCE_TYPE.getDescription()), "available");
		balance2.put((CBalances.BALANCE_IND_TYPE.getDescription()), "curr");
		balance2.put((CBalances.CURRENCY.getDescription()), "PEN");
		balance2.put((CBalances.AMOUNT.getDescription()), new BigDecimal("123.21"));
		balance2.put((CBalances.SECOND_CURRENCY.getDescription()), "EUR");
		out2.add(balance2);
		when(jdbcUtils.queryForList(eq(Constants.QUERY_BALANCES), anyMap())).thenReturn(out2);
		Mockito.doReturn(Constants.NO).when(applicationConfigurationService).getDefaultProperty(Constants.CARDS_TOTALS,Constants.YES);
		kpdrR001.executeGetCardDetail("1234", null, "1235");
		Assert.assertEquals(0, context.getAdviceList().size());
	}
////////
	@Test
	public void executeTestDebitKCMC2() throws Exception {
		setUp();
		kpdrR001.executeGetCardDetail(null, null, null);
		Assert.assertEquals(1, context.getAdviceList().size());

		context.getAdviceList().clear();

		kpdrR001.executeGetCardDetail("1234", null, null);
		Assert.assertEquals(1, context.getAdviceList().size());

		context.getAdviceList().clear();
		Mockito.when(jdbcUtils.queryForMap(eq(Constants.QUERY_CARDS), anyMap())).thenReturn(tablaCards(true));
		Mockito.when(jdbcUtils.queryForList(eq(Constants.QUERY_BALANCES), anyMap())).thenReturn(tablaBalances());
		Mockito.when(kcmcR001.executeGetCard(anyString())).thenReturn(kcmcResponse2("DEBIT", "NORMAL_PLASTIC", true));
		Mockito.when(ksanRE01.executeGetContract(anyString(), anyString(), anyString(), anyString()))
				.thenReturn(ksanResponse());
		Mockito.when(applicationConfigurationService.getProperty(anyString())).thenReturn(properties());
		Mockito.when(applicationConfigurationService.getProperty(Constants.COUNTRYCODE)).thenReturn("PE");
		Mockito.when(ksmkR002.execute(anyList(), anyString(), anyString(), anyObject())).thenReturn(responseKSMk(true));
		EntityDTO outKCOG014 = new EntityDTO();
		outKCOG014.setName("BBVA");
		Mockito.when(kcogR014.executeDetailEntity(anyString(), anyString(), anyString())).thenReturn(outKCOG014);
		BranchDTO outKCOG015 = new BranchDTO();
		outKCOG015.setName("banco bbva");
		Mockito.when(kcogR015.executeDetailBranch(anyString(), anyString(), anyString())).thenReturn(outKCOG015);

		List<ContractParticipant> salidaBBDD = new ArrayList<>();
		ContractParticipant contractParticipant = new ContractParticipant();
		contractParticipant.setCustomerId("1235");
		salidaBBDD.add(contractParticipant);
		contractParticipant.setCounterpartId("123");
		contractParticipant.setTypePerson("F");
		contractParticipant.setFirstName("pepe");
		contractParticipant.setLastName("bolo");
		ParticipantRelationship participantRelationship = new ParticipantRelationship();
		participantRelationship.setTypeName("HOLDER");
		contractParticipant.setParticipantRelationship(participantRelationship);

		Mockito.when(ksanre02.executeGetContractParticipants(anyString(), anyObject())).thenReturn(salidaBBDD);

		CardType cardType = new CardType();
		DebitCard debit = new DebitCard();

		AvailableBalance availableBalance = new AvailableBalance();
		debit.setAvailableBalance(availableBalance);
		cardType.setDebitCard(debit);
		Mockito.when(kpdrRX01.executeGetRealTimeCard(anyString(), anyString(), anyString()))
				.thenReturn(this.responseMultiCountry(cardType));

		ResponseEntity<String> salidaMock = getStringResponseEntity();

		Mockito.when(internalApiConnector.exchange(eq("covers"), any(), any(), (Class) anyObject()))
				.thenReturn(salidaMock);

		kpdrR001.executeGetCardDetail("1234", null, "1235");
		Assert.assertEquals(0, context.getAdviceList().size());

		CreditCard credit = new CreditCard();

		credit.setGrantedCredits(new ArrayList<>());
		credit.setAvailableBalance(new AvailableBalance());
		credit.setDisposedBalance(new DisposedBalance());
		cardType.setCreditCard(credit);
		cardType.setDebitCard(null);

		Mockito.when(kpdrRX01.executeGetRealTimeCard(anyString(), anyString(), anyString()))
				.thenReturn(this.responseMultiCountry(cardType));

		kpdrR001.executeGetCardDetail("1234", null, "1235");
		Assert.assertEquals(0, context.getAdviceList().size());
	}

	@Test
	public void executeTestDebitKCMC2_1() throws Exception {
		setUp();
		kpdrR001.executeGetCardDetail(null, null, null);
		Assert.assertEquals(1, context.getAdviceList().size());

		context.getAdviceList().clear();

		kpdrR001.executeGetCardDetail("1234", null, null);
		Assert.assertEquals(1, context.getAdviceList().size());

		context.getAdviceList().clear();
		Mockito.when(jdbcUtils.queryForMap(eq(Constants.QUERY_CARDS), anyMap())).thenReturn(tablaCards(true));
		Mockito.when(jdbcUtils.queryForList(eq(Constants.QUERY_BALANCES), anyMap())).thenReturn(tablaBalances());
		Mockito.when(kcmcR001.executeGetCard(anyString())).thenReturn(kcmcResponse2_1("DEBIT", "NORMAL_PLASTIC", true, "7"));
		Mockito.when(ksanRE01.executeGetContract(anyString(), anyString(), anyString(), anyString()))
				.thenReturn(ksanResponse());
		Mockito.when(applicationConfigurationService.getProperty(anyString())).thenReturn(properties());
		Mockito.when(applicationConfigurationService.getProperty(Constants.COUNTRYCODE)).thenReturn("PE");
		Mockito.when(ksmkR002.execute(anyList(), anyString(), anyString(), anyObject())).thenReturn(responseKSMk(true));
		EntityDTO outKCOG014 = new EntityDTO();
		outKCOG014.setName("BBVA");
		Mockito.when(kcogR014.executeDetailEntity(anyString(), anyString(), anyString())).thenReturn(outKCOG014);
		BranchDTO outKCOG015 = new BranchDTO();
		outKCOG015.setName("banco bbva");
		Mockito.when(kcogR015.executeDetailBranch(anyString(), anyString(), anyString())).thenReturn(outKCOG015);

		List<ContractParticipant> salidaBBDD = new ArrayList<>();
		ContractParticipant contractParticipant = new ContractParticipant();
		contractParticipant.setCustomerId("1235");
		salidaBBDD.add(contractParticipant);
		contractParticipant.setCounterpartId("123");
		contractParticipant.setTypePerson("F");
		contractParticipant.setFirstName("pepe");
		contractParticipant.setLastName("bolo");
		ParticipantRelationship participantRelationship = new ParticipantRelationship();
		participantRelationship.setTypeName("HOLDER");
		contractParticipant.setParticipantRelationship(participantRelationship);

		Mockito.when(ksanre02.executeGetContractParticipants(anyString(), anyObject())).thenReturn(salidaBBDD);

		CardType cardType = new CardType();
		DebitCard debit = new DebitCard();

		AvailableBalance availableBalance = new AvailableBalance();
		debit.setAvailableBalance(availableBalance);
		cardType.setDebitCard(debit);
		Mockito.when(kpdrRX01.executeGetRealTimeCard(anyString(), anyString(), anyString()))
				.thenReturn(this.responseMultiCountry(cardType));

		ResponseEntity<String> salidaMock = getStringResponseEntity();

		Mockito.when(internalApiConnector.exchange(eq("covers"), any(), any(), (Class) anyObject()))
				.thenReturn(salidaMock);

		kpdrR001.executeGetCardDetail("1234", null, "1235");
		Assert.assertEquals(0, context.getAdviceList().size());

		CreditCard credit = new CreditCard();

		credit.setGrantedCredits(new ArrayList<>());
		credit.setAvailableBalance(new AvailableBalance());
		credit.setDisposedBalance(new DisposedBalance());
		cardType.setCreditCard(credit);
		cardType.setDebitCard(null);

		Mockito.when(kpdrRX01.executeGetRealTimeCard(anyString(), anyString(), anyString()))
				.thenReturn(this.responseMultiCountry(cardType));

		kpdrR001.executeGetCardDetail("1234", null, "1235");
		Assert.assertEquals(0, context.getAdviceList().size());

		Mockito.when(kcmcR001.executeGetCard(anyString())).thenReturn(kcmcResponse2_1("DEBIT", "NORMAL_PLASTIC", true, ""));
		kpdrR001.executeGetCardDetail("1234", null, "1235");
	}


	@Test
	public void executeTestDebitKCMC3() throws Exception {
		setUp();
		kpdrR001.executeGetCardDetail(null, null, null);
		Assert.assertEquals(1, context.getAdviceList().size());

		context.getAdviceList().clear();

		kpdrR001.executeGetCardDetail("1234", null, null);
		Assert.assertEquals(1, context.getAdviceList().size());

		context.getAdviceList().clear();
		Mockito.when(jdbcUtils.queryForMap(eq(Constants.QUERY_CARDS), anyMap())).thenReturn(tablaCards(true));
		Mockito.when(jdbcUtils.queryForList(eq(Constants.QUERY_BALANCES), anyMap())).thenReturn(tablaBalances());
		Mockito.when(kcmcR001.executeGetCard(anyString())).thenReturn(kcmcResponse3("DEBIT", "NORMAL_PLASTIC", true));
		Mockito.when(ksanRE01.executeGetContract(anyString(), anyString(), anyString(), anyString()))
				.thenReturn(ksanResponse());
		Mockito.when(applicationConfigurationService.getProperty(anyString())).thenReturn(properties());
		Mockito.when(applicationConfigurationService.getProperty(Constants.COUNTRYCODE)).thenReturn("PE");
		Mockito.when(ksmkR002.execute(anyList(), anyString(), anyString(), anyObject())).thenReturn(responseKSMk(true));
		EntityDTO outKCOG014 = new EntityDTO();
		outKCOG014.setName("BBVA");
		Mockito.when(kcogR014.executeDetailEntity(anyString(), anyString(), anyString())).thenReturn(outKCOG014);
		BranchDTO outKCOG015 = new BranchDTO();
		outKCOG015.setName("banco bbva");
		Mockito.when(kcogR015.executeDetailBranch(anyString(), anyString(), anyString())).thenReturn(outKCOG015);

		List<ContractParticipant> salidaBBDD = new ArrayList<>();
		ContractParticipant contractParticipant = new ContractParticipant();
		contractParticipant.setCustomerId("1235");
		salidaBBDD.add(contractParticipant);
		contractParticipant.setCounterpartId("123");
		contractParticipant.setTypePerson("F");
		contractParticipant.setFirstName("pepe");
		contractParticipant.setLastName("bolo");
		ParticipantRelationship participantRelationship = new ParticipantRelationship();
		participantRelationship.setTypeName("HOLDER");
		contractParticipant.setParticipantRelationship(participantRelationship);

		Mockito.when(ksanre02.executeGetContractParticipants(anyString(), anyObject())).thenReturn(salidaBBDD);

		CardType cardType = new CardType();
		DebitCard debit = new DebitCard();

		AvailableBalance availableBalance = new AvailableBalance();
		debit.setAvailableBalance(availableBalance);
		cardType.setDebitCard(debit);
		Mockito.when(kpdrRX01.executeGetRealTimeCard(anyString(), anyString(), anyString()))
				.thenReturn(this.responseMultiCountry(cardType));

		ResponseEntity<String> salidaMock = getStringResponseEntity();

		Mockito.when(internalApiConnector.exchange(eq("covers"), any(), any(), (Class) anyObject()))
				.thenReturn(salidaMock);

		kpdrR001.executeGetCardDetail("1234", null, "1235");
		Assert.assertEquals(0, context.getAdviceList().size());

		CreditCard credit = new CreditCard();

		credit.setGrantedCredits(new ArrayList<>());
		credit.setAvailableBalance(new AvailableBalance());
		credit.setDisposedBalance(new DisposedBalance());
		cardType.setCreditCard(credit);
		cardType.setDebitCard(null);

		Mockito.when(kpdrRX01.executeGetRealTimeCard(anyString(), anyString(), anyString()))
				.thenReturn(this.responseMultiCountry(cardType));

		kpdrR001.executeGetCardDetail("1234", null, "1235");
		Assert.assertEquals(0, context.getAdviceList().size());
	}

	@Test
	public void executeTestDebitKCMC4() throws Exception {
		setUp();
		kpdrR001.executeGetCardDetail(null, null, null);
		Assert.assertEquals(1, context.getAdviceList().size());

		context.getAdviceList().clear();

		kpdrR001.executeGetCardDetail("1234", null, null);
		Assert.assertEquals(1, context.getAdviceList().size());

		context.getAdviceList().clear();
		Mockito.when(jdbcUtils.queryForMap(eq(Constants.QUERY_CARDS), anyMap())).thenReturn(tablaCards(true));
		Mockito.when(jdbcUtils.queryForList(eq(Constants.QUERY_BALANCES), anyMap())).thenReturn(tablaBalances());
		Mockito.when(kcmcR001.executeGetCard(anyString())).thenReturn(kcmcResponse4("DEBIT", "NORMAL_PLASTIC", true));
		Mockito.when(ksanRE01.executeGetContract(anyString(), anyString(), anyString(), anyString()))
				.thenReturn(ksanResponse());
		Mockito.when(applicationConfigurationService.getProperty(anyString())).thenReturn(properties());
		Mockito.when(applicationConfigurationService.getProperty(Constants.COUNTRYCODE)).thenReturn("PE");
		Mockito.when(ksmkR002.execute(anyList(), anyString(), anyString(), anyObject())).thenReturn(responseKSMk(true));
		EntityDTO outKCOG014 = new EntityDTO();
		outKCOG014.setName("BBVA");
		Mockito.when(kcogR014.executeDetailEntity(anyString(), anyString(), anyString())).thenReturn(outKCOG014);
		BranchDTO outKCOG015 = new BranchDTO();
		outKCOG015.setName("banco bbva");
		Mockito.when(kcogR015.executeDetailBranch(anyString(), anyString(), anyString())).thenReturn(outKCOG015);

		List<ContractParticipant> salidaBBDD = new ArrayList<>();
		ContractParticipant contractParticipant = new ContractParticipant();
		contractParticipant.setCustomerId("1235");
		salidaBBDD.add(contractParticipant);
		contractParticipant.setCounterpartId("123");
		contractParticipant.setTypePerson("F");
		contractParticipant.setFirstName("pepe");
		contractParticipant.setLastName("bolo");
		ParticipantRelationship participantRelationship = new ParticipantRelationship();
		participantRelationship.setTypeName("HOLDER");
		contractParticipant.setParticipantRelationship(participantRelationship);

		Mockito.when(ksanre02.executeGetContractParticipants(anyString(), anyObject())).thenReturn(salidaBBDD);

		CardType cardType = new CardType();
		DebitCard debit = new DebitCard();

		AvailableBalance availableBalance = new AvailableBalance();
		debit.setAvailableBalance(availableBalance);
		cardType.setDebitCard(debit);
		Mockito.when(kpdrRX01.executeGetRealTimeCard(anyString(), anyString(), anyString()))
				.thenReturn(this.responseMultiCountry(cardType));

		ResponseEntity<String> salidaMock = getStringResponseEntity();

		Mockito.when(internalApiConnector.exchange(eq("covers"), any(), any(), (Class) anyObject()))
				.thenReturn(salidaMock);

		kpdrR001.executeGetCardDetail("1234", null, "1235");
		Assert.assertEquals(0, context.getAdviceList().size());

		CreditCard credit = new CreditCard();

		credit.setGrantedCredits(new ArrayList<>());
		credit.setAvailableBalance(new AvailableBalance());
		credit.setDisposedBalance(new DisposedBalance());
		cardType.setCreditCard(credit);
		cardType.setDebitCard(null);

		Mockito.when(kpdrRX01.executeGetRealTimeCard(anyString(), anyString(), anyString()))
				.thenReturn(this.responseMultiCountry(cardType));

		kpdrR001.executeGetCardDetail("1234", null, "1235");
		Assert.assertEquals(0, context.getAdviceList().size());
	}

	@Test
	public void executeTestDebitKCMC5() throws Exception {
		setUp();
		kpdrR001.executeGetCardDetail(null, null, null);
		Assert.assertEquals(1, context.getAdviceList().size());

		context.getAdviceList().clear();

		kpdrR001.executeGetCardDetail("1234", null, null);
		Assert.assertEquals(1, context.getAdviceList().size());

		context.getAdviceList().clear();
		Mockito.when(jdbcUtils.queryForMap(eq(Constants.QUERY_CARDS), anyMap())).thenReturn(tablaCards(true));
		Mockito.when(jdbcUtils.queryForList(eq(Constants.QUERY_BALANCES), anyMap())).thenReturn(tablaBalances());
		Mockito.when(kcmcR001.executeGetCard(anyString())).thenReturn(kcmcResponse5("DEBIT", "NORMAL_PLASTIC", true));
		Mockito.when(ksanRE01.executeGetContract(anyString(), anyString(), anyString(), anyString()))
				.thenReturn(ksanResponse());
		Mockito.when(applicationConfigurationService.getProperty(anyString())).thenReturn(properties());
		Mockito.when(applicationConfigurationService.getProperty(Constants.COUNTRYCODE)).thenReturn("PE");
		Mockito.when(ksmkR002.execute(anyList(), anyString(), anyString(), anyObject())).thenReturn(responseKSMk(true));
		EntityDTO outKCOG014 = new EntityDTO();
		outKCOG014.setName("BBVA");
		Mockito.when(kcogR014.executeDetailEntity(anyString(), anyString(), anyString())).thenReturn(outKCOG014);
		BranchDTO outKCOG015 = new BranchDTO();
		outKCOG015.setName("banco bbva");
		Mockito.when(kcogR015.executeDetailBranch(anyString(), anyString(), anyString())).thenReturn(outKCOG015);

		List<ContractParticipant> salidaBBDD = new ArrayList<>();
		ContractParticipant contractParticipant = new ContractParticipant();
		contractParticipant.setCustomerId("1235");
		salidaBBDD.add(contractParticipant);
		contractParticipant.setCounterpartId("123");
		contractParticipant.setTypePerson("F");
		contractParticipant.setFirstName("pepe");
		contractParticipant.setLastName("bolo");
		ParticipantRelationship participantRelationship = new ParticipantRelationship();
		participantRelationship.setTypeName("HOLDER");
		contractParticipant.setParticipantRelationship(participantRelationship);

		Mockito.when(ksanre02.executeGetContractParticipants(anyString(), anyObject())).thenReturn(salidaBBDD);

		CardType cardType = new CardType();
		DebitCard debit = new DebitCard();

		AvailableBalance availableBalance = new AvailableBalance();
		debit.setAvailableBalance(availableBalance);
		cardType.setDebitCard(debit);
		Mockito.when(kpdrRX01.executeGetRealTimeCard(anyString(), anyString(), anyString()))
				.thenReturn(this.responseMultiCountry(cardType));

		ResponseEntity<String> salidaMock = getStringResponseEntity();

		Mockito.when(internalApiConnector.exchange(eq("covers"), any(), any(), (Class) anyObject()))
				.thenReturn(salidaMock);

		kpdrR001.executeGetCardDetail("1234", null, "1235");
		Assert.assertEquals(0, context.getAdviceList().size());

		CreditCard credit = new CreditCard();

		credit.setGrantedCredits(new ArrayList<>());
		credit.setAvailableBalance(new AvailableBalance());
		credit.setDisposedBalance(new DisposedBalance());
		cardType.setCreditCard(credit);
		cardType.setDebitCard(null);

		Mockito.when(kpdrRX01.executeGetRealTimeCard(anyString(), anyString(), anyString()))
				.thenReturn(this.responseMultiCountry(cardType));

		kpdrR001.executeGetCardDetail("1234", null, "1235");
		Assert.assertEquals(0, context.getAdviceList().size());
	}

	@Test
	public void executeTestDebitKCMC6() throws Exception {
		setUp();
		kpdrR001.executeGetCardDetail(null, null, null);
		Assert.assertEquals(1, context.getAdviceList().size());

		context.getAdviceList().clear();

		kpdrR001.executeGetCardDetail("1234", null, null);
		Assert.assertEquals(1, context.getAdviceList().size());

		context.getAdviceList().clear();
		Mockito.when(jdbcUtils.queryForMap(eq(Constants.QUERY_CARDS), anyMap())).thenReturn(tablaCards(true));
		Mockito.when(jdbcUtils.queryForList(eq(Constants.QUERY_BALANCES), anyMap())).thenReturn(tablaBalances());
		Mockito.when(kcmcR001.executeGetCard(anyString())).thenReturn(kcmcResponse6("DEBIT", "NORMAL_PLASTIC", true));
		Mockito.when(ksanRE01.executeGetContract(anyString(), anyString(), anyString(), anyString()))
				.thenReturn(ksanResponse());
		Mockito.when(applicationConfigurationService.getProperty(anyString())).thenReturn(properties());
		Mockito.when(applicationConfigurationService.getProperty(Constants.COUNTRYCODE)).thenReturn("PE");
		Mockito.when(ksmkR002.execute(anyList(), anyString(), anyString(), anyObject())).thenReturn(responseKSMk(true));
		EntityDTO outKCOG014 = new EntityDTO();
		outKCOG014.setName("BBVA");
		Mockito.when(kcogR014.executeDetailEntity(anyString(), anyString(), anyString())).thenReturn(outKCOG014);
		BranchDTO outKCOG015 = new BranchDTO();
		outKCOG015.setName("banco bbva");
		Mockito.when(kcogR015.executeDetailBranch(anyString(), anyString(), anyString())).thenReturn(outKCOG015);

		List<ContractParticipant> salidaBBDD = new ArrayList<>();
		ContractParticipant contractParticipant = new ContractParticipant();
		contractParticipant.setCustomerId("1235");
		salidaBBDD.add(contractParticipant);
		contractParticipant.setCounterpartId("123");
		contractParticipant.setTypePerson("F");
		contractParticipant.setFirstName("pepe");
		contractParticipant.setLastName("bolo");
		ParticipantRelationship participantRelationship = new ParticipantRelationship();
		participantRelationship.setTypeName("HOLDER");
		contractParticipant.setParticipantRelationship(participantRelationship);

		Mockito.when(ksanre02.executeGetContractParticipants(anyString(), anyObject())).thenReturn(salidaBBDD);

		CardType cardType = new CardType();
		DebitCard debit = new DebitCard();

		AvailableBalance availableBalance = new AvailableBalance();
		debit.setAvailableBalance(availableBalance);
		cardType.setDebitCard(debit);
		Mockito.when(kpdrRX01.executeGetRealTimeCard(anyString(), anyString(), anyString()))
				.thenReturn(this.responseMultiCountry(cardType));

		ResponseEntity<String> salidaMock = getStringResponseEntity();

		Mockito.when(internalApiConnector.exchange(eq("covers"), any(), any(), (Class) anyObject()))
				.thenReturn(salidaMock);

		kpdrR001.executeGetCardDetail("1234", null, "1235");
		Assert.assertEquals(0, context.getAdviceList().size());

		CreditCard credit = new CreditCard();

		credit.setGrantedCredits(new ArrayList<>());
		credit.setAvailableBalance(new AvailableBalance());
		credit.setDisposedBalance(new DisposedBalance());
		cardType.setCreditCard(credit);
		cardType.setDebitCard(null);

		Mockito.when(kpdrRX01.executeGetRealTimeCard(anyString(), anyString(), anyString()))
				.thenReturn(this.responseMultiCountry(cardType));

		kpdrR001.executeGetCardDetail("1234", null, "1235");
		Assert.assertEquals(0, context.getAdviceList().size());
	}


	private String properties() {
		return "{\"ON_OFF\": \"If disabled, none of the other activations has effect; if enabled, the card can be used for perfoming any enabled activation.\",\r\n"
				+ "	\"PINLESS_ACTIVATION\": \"If enabled, the card can be used for performing pinless operations.\",\r\n"
				+ "	\"ECOMMERCE_ACTIVATION\": \"If enabled, the card can be used for performing ecommerce purchases.\",\r\n"
				+ "	\"CASHWITHDRAWAL_ACTIVATION\": \"If enabled, the card can be used for withdrawing money from ATMs in the country where the card was issued.\",\r\n"
				+ "	\"PURCHASES_ACTIVATION\": \"If enabled, the card can be used for purchasing in physical commerces in the country where the card was issued.\",\r\n"
				+ "	\"FOREIGN_CASHWITHDRAWAL_ACTIVATION\": \"If enabled, the card can be used for withdrawing money from ATMs out of the country where the card was issued.\",\r\n"
				+ "	\"FOREIGN_PURCHASES_ACTIVATION\": \"If enabled, the card can be used for purchasing in physical commerces out of the country where the card was issued.\",\r\n"
				+ "	\"CONTACTLESS\": \"If enabled, the card can be used for performing contactless operations.\",\r\n"
				+ "	\"ELJ_BLOCKADE\": \"If enabled, the card has ELJ blockade. ELJ is a preventive blocking that performs fraud for some internet operations.\",\r\n"
				+ "	\"CUSTOMIZABLE_PAYMENTS\": \"If enabled, the card can be used for making customizable payments.\",\r\n"
				+ "	\"SIGNED_AMORTIZE\": \"If enabled, the card can be used for checking balance amortization indicator.\",\r\n"
				+ "	\"PREPAID_ACTIVATION\": \"If enabled, the card can be used for allowing prepaid functionality, not to be an indicator on the card.\",\r\n"
				+ "	\"BRANCH_MANAGEMENT_ACTIVATION\": \"If enabled, the card can be used for certain operations that can not only be made by the holder of the contract.\",\r\n"
				+ "	\"DCVV\": \"Dynamic Card Verification Value.\",\r\n"
				+ "	\"OVERDRAFT_ACTIVATION\": \"If enabled, the credit card can exceed its limit amount.\"\r\n" + "}";

	}

    @Test
    public void executeMaskedHolderNameTest(){
        Card card = new Card();

        CardType cardType = new CardType();
        CreditCard creditCard = new CreditCard();
        creditCard.setHolderName("JUANITO");
        cardType.setCreditCard(creditCard);
        DebitCard debitCard = new DebitCard();
        debitCard.setHolderName("PEDRITO");
        cardType.setDebitCard(debitCard);
        PrepaidCard prepaidCard = new PrepaidCard();
        prepaidCard.setHolderName("ESCARCHA");
        cardType.setPrepaidCard(prepaidCard);
        VirtualCard virtualCard = new VirtualCard();
        virtualCard.setHolderName("PEPITO");
        cardType.setVirtualCard(virtualCard);
        card.setCardType(cardType);

        when(applicationConfigurationService.getDefaultProperty(Constants.TOTALS_INFO, "FALSE")).thenReturn("TRUE");
        // Assert con la variable de consola kpdr.applyHolderNameMask en "N"
        when(applicationConfigurationService.getDefaultProperty(Constants.APPLY_HOLDER_NAME_MASK, Constants.NO)).thenReturn(Constants.NO);
        when(kpdrRX01.executeGetCard(any(), any(), any())).thenReturn(card);
        assertNotNull(kpdrR001.executeGetCardDetail("MX007400123456", null, "MX00740123"));

        // Assert con la variable de consola kpdr.applyHolderNameMask en "Y" y con el holderName informado en todos los tipos de tarjetas
        when(applicationConfigurationService.getDefaultProperty(Constants.APPLY_HOLDER_NAME_MASK, Constants.NO)).thenReturn(Constants.YES);
        when(kpdrRX01.executeGetCard(any(), any(), any())).thenReturn(card);
        assertNotNull(kpdrR001.executeGetCardDetail("MX007400123456", null, "MX00740123"));

        // Assert de else con creditCard
        card.getCardType().getCreditCard().setHolderName("");
        when(kpdrRX01.executeGetCard(any(), any(), any())).thenReturn(card);
        assertNotNull(kpdrR001.executeGetCardDetail("MX007400123456", null, "MX00740123"));
        card.getCardType().setCreditCard(null);
        when(kpdrRX01.executeGetCard(any(), any(), any())).thenReturn(card);
        assertNotNull(kpdrR001.executeGetCardDetail("MX007400123456", null, "MX00740123"));

        // Assert de else con debitCard
        card.getCardType().getDebitCard().setHolderName("");
        when(kpdrRX01.executeGetCard(any(), any(), any())).thenReturn(card);
        assertNotNull(kpdrR001.executeGetCardDetail("MX007400123456", null, "MX00740123"));
        card.getCardType().setDebitCard(null);
        when(kpdrRX01.executeGetCard(any(), any(), any())).thenReturn(card);
        assertNotNull(kpdrR001.executeGetCardDetail("MX007400123456", null, "MX00740123"));

        // Assert de else con prepaidCard
        card.getCardType().getPrepaidCard().setHolderName("");
        when(kpdrRX01.executeGetCard(any(), any(), any())).thenReturn(card);
        assertNotNull(kpdrR001.executeGetCardDetail("MX007400123456", null, "MX00740123"));
        card.getCardType().setPrepaidCard(null);
        when(kpdrRX01.executeGetCard(any(), any(), any())).thenReturn(card);
        assertNotNull(kpdrR001.executeGetCardDetail("MX007400123456", null, "MX00740123"));

        // Assert de else con virtualCard
        card.getCardType().getVirtualCard().setHolderName("");
        when(kpdrRX01.executeGetCard(any(), any(), any())).thenReturn(card);
        assertNotNull(kpdrR001.executeGetCardDetail("MX007400123456", null, "MX00740123"));
        card.getCardType().setVirtualCard(null);
        when(kpdrRX01.executeGetCard(any(), any(), any())).thenReturn(card);
        assertNotNull(kpdrR001.executeGetCardDetail("MX007400123456", null, "MX00740123"));

        // Assert de else con cardType = null
        card.setCardType(null);
        when(kpdrRX01.executeGetCard(any(), any(), any())).thenReturn(card);
        assertNotNull(kpdrR001.executeGetCardDetail("MX007400123456", null, "MX00740123"));
        when(kpdrRX01.executeGetCard(any(), any(), any())).thenReturn(card);
        assertNotNull(kpdrR001.executeGetCardDetail("MX007400123456", null, "MX00740123"));
    }

	private RealTimeCard responseMultiCountry(CardType cardType) {

		RealTimeCard out = new RealTimeCard();

		AvailableBalance availableBalance = new AvailableBalance();
		List<BalanceAmount> currentBalances = new ArrayList<>();
		BalanceAmount currentBalance = new BalanceAmount();
		Amount amount = new Amount();
		amount.setAmount(1.5);
		amount.setCurrency("MXD");
		currentBalance.setAmount(amount);
		LocalCurrencyEquivalent localCurrencyEquivalent = new LocalCurrencyEquivalent();
		localCurrencyEquivalent.setAmount(524.6);
		localCurrencyEquivalent.setCurrency("MSD");
		currentBalance.setLocalCurrencyEquivalent(localCurrencyEquivalent);
		currentBalances.add(currentBalance);
		availableBalance.setCurrentBalances(currentBalances);

		List<PendingBalance> pendingBalances = new ArrayList<>();
		PendingBalance pendingBalance = new PendingBalance();
		pendingBalance.setAmount(158.4);
		pendingBalance.setCurrency("JOR");
		pendingBalances.add(pendingBalance);
		availableBalance.setPendingBalances(pendingBalances);

		List<PostedBalance> postedBalances = new ArrayList<>();
		PostedBalance postedBalance = new PostedBalance();
		postedBalance.setAmount(487.7);
		postedBalance.setCurrency("SWT");
		postedBalances.add(postedBalance);
		availableBalance.setPostedBalances(postedBalances);

		out.setAvailableBalance(availableBalance);
		out.setCardType(cardType);
		out.setStatus(null);
		if (cardType != null) {
			List<Image> images = new ArrayList<>();
			Image ima = new Image();
			ima.setUrl(
					"pg=0010&bin=491910&default_image=false&v=4&width=&height=&country=pe&app_id=com.bbva.wallet&issue_date=20130801&back=true&type=-001P");
			images.add(ima);
			out.setImages(images);
		}

		List<RelatedContract> relatedContracts = new ArrayList<>();
		RelatedContract relatedContract = new RelatedContract();
		relatedContract.setId("MX0074123456");
		ContractDetails contractDetails = new ContractDetails();
		InternalContract internalContract = new InternalContract();
		internalContract.setContractId("123456");
		internalContract.setContractType("PAN");
		contractDetails.setInternalContract(internalContract);
		relatedContract.setContractDetails(contractDetails);
		relatedContracts.add(relatedContract);
		out.setRelatedContracts(relatedContracts);

		return out;

	}

	private List<OutputDTO> responseKSMk(boolean b) {

		if (!b) {
			return null;
		}
		List<OutputDTO> out = new ArrayList<>();

		OutputDTO da = new OutputDTO();
		da.setData("NDA0MjkzODI2ODE3MTQzSg==");

		out.add(da);

		return out;
	}

	private ContractOut ksanResponse() {
		ContractOut out = new ContractOut();

		out.setCurrencyId("PEN");
		List<RepresentationDetail> listDetail = new ArrayList<>();
		RepresentationDetail detail = new RepresentationDetail();
		detail.setCustView("1234");
		detail.setContractType("CCC");
		listDetail.add(detail);
		RepresentationDetail contDetail2 = new RepresentationDetail();
		contDetail2.setCustView("1254");
		contDetail2.setContractType("PAN");
		listDetail.add(contDetail2);

		out.setRepresentationDetailList(listDetail);
		out.setMainRepresentationId("1234");
		ProductDetail prod = new ProductDetail();
		prod.setCommercialProduct("tarjeta");
		prod.setProductId("1234");
		prod.setProductDesc("tarjeta aqua");
		prod.setProductName("tarjetas");
		out.setProductDetail(prod);

		out.setBankId("123456");
		out.setBranchId("1234567890");
		out.setEntryIntoForceDate("2021-11-10 00:00:00.0");
		return out;
	}

	private com.bbva.kcmc.dto.cardconditions.Card kcmcResponse(String cardTy, String physSupport, Boolean feeRate) {

		com.bbva.kcmc.dto.cardconditions.Card out = new com.bbva.kcmc.dto.cardconditions.Card();

		out.setId("0AeKFgbD0FXCsZzwJyzqIOUfWN");
		com.bbva.kcmc.dto.cardconditions.CardType cardType = new com.bbva.kcmc.dto.cardconditions.CardType();
		cardType.setId(cardTy);
		cardType.setPhysicalSupport(physSupport);
		GrantedCredit gran = new GrantedCredit();
		gran.setAmount(3.0);
		gran.setCurrency("EUR");
		cardType.setGrantedCredit(gran);
		PaymentType pay = new PaymentType();
		pay.setId("IMMEDIATE_PAYMENT");
		cardType.setPaymentType(pay);
		out.setCardType(cardType);
		out.setBrandAssociationId("01");

		if (feeRate) {
			List<ItemizeFeeRate> items = new ArrayList<>();

			ItemizeFeeRate rateAmount = new ItemizeFeeRate();
			rateAmount.setTypeId("RATE");
			ItemizeUnit itemAmount = new ItemizeUnit();
			itemAmount.setId(Constants.AMOUNT);
			itemAmount.setAmount(2.0);
			itemAmount.setCurrency("EUR");
			rateAmount.setItemizeUnit(itemAmount);
			items.add(rateAmount);
			ItemizeFeeRate feeAmount = new ItemizeFeeRate();
			feeAmount.setTypeId("FEE");
			feeAmount.setItemizeUnit(itemAmount);
			items.add(feeAmount);
			ItemizeFeeRate feePercentage = new ItemizeFeeRate();
			ItemizeUnit itemPer = new ItemizeUnit();
			itemPer.setId(Constants.PERCENTAGE);
			itemPer.setPercentage(2.0);
			feePercentage.setItemizeUnit(itemPer);
			feePercentage.setTypeId("FEE");
			items.add(feePercentage);
			ItemizeFeeRate ratepercentage = new ItemizeFeeRate();
			ratepercentage.setTypeId("RATE");
			ratepercentage.setItemizeUnit(itemPer);
			items.add(ratepercentage);
			out.setItemizeFeesRates(items);
		}

		Status status = new Status();
		status.setId("OPERATIVE");
		Reason reason = new Reason();
		reason.setId("CUSTOMER_REQUEST");
		status.setReason(reason);
		out.setStatus(status);

		return out;
	}

	private com.bbva.kcmc.dto.cardconditions.Card kcmcResponse2(String cardTy, String physSupport, Boolean feeRate) {

		com.bbva.kcmc.dto.cardconditions.Card out = new com.bbva.kcmc.dto.cardconditions.Card();

		out.setId("0AeKFgbD0FXCsZzwJyzqIOUfWN");
		com.bbva.kcmc.dto.cardconditions.CardType cardType = new com.bbva.kcmc.dto.cardconditions.CardType();
		cardType.setId(cardTy);
		cardType.setPhysicalSupport(physSupport);
		GrantedCredit gran = new GrantedCredit();
		gran.setAmount(3.0);
		gran.setCurrency("EUR");
		cardType.setGrantedCredit(gran);
		PaymentType pay = new PaymentType();
		pay.setId("IMMEDIATE_PAYMENT");
		cardType.setPaymentType(pay);
		out.setCardType(cardType);
		out.setBrandAssociationId("02");

		if (feeRate) {
			List<ItemizeFeeRate> items = new ArrayList<>();

			ItemizeFeeRate rateAmount = new ItemizeFeeRate();
			rateAmount.setTypeId("RATE");
			ItemizeUnit itemAmount = new ItemizeUnit();
			itemAmount.setId(Constants.AMOUNT);
			itemAmount.setAmount(2.0);
			itemAmount.setCurrency("EUR");
			rateAmount.setItemizeUnit(itemAmount);
			items.add(rateAmount);
			ItemizeFeeRate feeAmount = new ItemizeFeeRate();
			feeAmount.setTypeId("FEE");
			feeAmount.setItemizeUnit(itemAmount);
			items.add(feeAmount);
			ItemizeFeeRate feePercentage = new ItemizeFeeRate();
			ItemizeUnit itemPer = new ItemizeUnit();
			itemPer.setId(Constants.PERCENTAGE);
			itemPer.setPercentage(2.0);
			feePercentage.setItemizeUnit(itemPer);
			feePercentage.setTypeId("FEE");
			items.add(feePercentage);
			ItemizeFeeRate ratepercentage = new ItemizeFeeRate();
			ratepercentage.setTypeId("RATE");
			ratepercentage.setItemizeUnit(itemPer);
			items.add(ratepercentage);
			out.setItemizeFeesRates(items);
		}

		Status status = new Status();
		status.setId("OPERATIVE");
		Reason reason = new Reason();
		reason.setId("CUSTOMER_REQUEST");
		status.setReason(reason);
		out.setStatus(status);

		return out;
	}
	private com.bbva.kcmc.dto.cardconditions.Card kcmcResponse2_1(String cardTy, String physSupport, Boolean feeRate, String brandAssociationId) {

		com.bbva.kcmc.dto.cardconditions.Card out = new com.bbva.kcmc.dto.cardconditions.Card();

		out.setId("0AeKFgbD0FXCsZzwJyzqIOUfWN");
		com.bbva.kcmc.dto.cardconditions.CardType cardType = new com.bbva.kcmc.dto.cardconditions.CardType();
		cardType.setId(cardTy);
		cardType.setPhysicalSupport(physSupport);
		GrantedCredit gran = new GrantedCredit();
		gran.setAmount(3.0);
		gran.setCurrency("EUR");
		cardType.setGrantedCredit(gran);
		PaymentType pay = new PaymentType();
		pay.setId("IMMEDIATE_PAYMENT");
		cardType.setPaymentType(pay);
		out.setCardType(cardType);
		out.setBrandAssociationId(brandAssociationId);

		if (feeRate) {
			List<ItemizeFeeRate> items = new ArrayList<>();

			ItemizeFeeRate rateAmount = new ItemizeFeeRate();
			rateAmount.setTypeId("RATE");
			ItemizeUnit itemAmount = new ItemizeUnit();
			itemAmount.setId(Constants.AMOUNT);
			itemAmount.setAmount(2.0);
			itemAmount.setCurrency("EUR");
			rateAmount.setItemizeUnit(itemAmount);
			items.add(rateAmount);
			ItemizeFeeRate feeAmount = new ItemizeFeeRate();
			feeAmount.setTypeId("FEE");
			feeAmount.setItemizeUnit(itemAmount);
			items.add(feeAmount);
			ItemizeFeeRate feePercentage = new ItemizeFeeRate();
			ItemizeUnit itemPer = new ItemizeUnit();
			itemPer.setId(Constants.PERCENTAGE);
			itemPer.setPercentage(2.0);
			feePercentage.setItemizeUnit(itemPer);
			feePercentage.setTypeId("FEE");
			items.add(feePercentage);
			ItemizeFeeRate ratepercentage = new ItemizeFeeRate();
			ratepercentage.setTypeId("RATE");
			ratepercentage.setItemizeUnit(itemPer);
			items.add(ratepercentage);
			out.setItemizeFeesRates(items);
		}

		Status status = new Status();
		status.setId("OPERATIVE");
		Reason reason = new Reason();
		reason.setId("CUSTOMER_REQUEST");
		status.setReason(reason);
		out.setStatus(status);

		return out;
	}

	private com.bbva.kcmc.dto.cardconditions.Card kcmcResponse3(String cardTy, String physSupport, Boolean feeRate) {

		com.bbva.kcmc.dto.cardconditions.Card out = new com.bbva.kcmc.dto.cardconditions.Card();

		out.setId("0AeKFgbD0FXCsZzwJyzqIOUfWN");
		com.bbva.kcmc.dto.cardconditions.CardType cardType = new com.bbva.kcmc.dto.cardconditions.CardType();
		cardType.setId(cardTy);
		cardType.setPhysicalSupport(physSupport);
		GrantedCredit gran = new GrantedCredit();
		gran.setAmount(3.0);
		gran.setCurrency("EUR");
		cardType.setGrantedCredit(gran);
		PaymentType pay = new PaymentType();
		pay.setId("IMMEDIATE_PAYMENT");
		cardType.setPaymentType(pay);
		out.setCardType(cardType);
		out.setBrandAssociationId("03");

		if (feeRate) {
			List<ItemizeFeeRate> items = new ArrayList<>();

			ItemizeFeeRate rateAmount = new ItemizeFeeRate();
			rateAmount.setTypeId("RATE");
			ItemizeUnit itemAmount = new ItemizeUnit();
			itemAmount.setId(Constants.AMOUNT);
			itemAmount.setAmount(2.0);
			itemAmount.setCurrency("EUR");
			rateAmount.setItemizeUnit(itemAmount);
			items.add(rateAmount);
			ItemizeFeeRate feeAmount = new ItemizeFeeRate();
			feeAmount.setTypeId("FEE");
			feeAmount.setItemizeUnit(itemAmount);
			items.add(feeAmount);
			ItemizeFeeRate feePercentage = new ItemizeFeeRate();
			ItemizeUnit itemPer = new ItemizeUnit();
			itemPer.setId(Constants.PERCENTAGE);
			itemPer.setPercentage(2.0);
			feePercentage.setItemizeUnit(itemPer);
			feePercentage.setTypeId("FEE");
			items.add(feePercentage);
			ItemizeFeeRate ratepercentage = new ItemizeFeeRate();
			ratepercentage.setTypeId("RATE");
			ratepercentage.setItemizeUnit(itemPer);
			items.add(ratepercentage);
			out.setItemizeFeesRates(items);
		}

		Status status = new Status();
		status.setId("OPERATIVE");
		Reason reason = new Reason();
		reason.setId("CUSTOMER_REQUEST");
		status.setReason(reason);
		out.setStatus(status);

		return out;
	}

	private com.bbva.kcmc.dto.cardconditions.Card kcmcResponse4(String cardTy, String physSupport, Boolean feeRate) {

		com.bbva.kcmc.dto.cardconditions.Card out = new com.bbva.kcmc.dto.cardconditions.Card();

		out.setId("0AeKFgbD0FXCsZzwJyzqIOUfWN");
		com.bbva.kcmc.dto.cardconditions.CardType cardType = new com.bbva.kcmc.dto.cardconditions.CardType();
		cardType.setId(cardTy);
		cardType.setPhysicalSupport(physSupport);
		GrantedCredit gran = new GrantedCredit();
		gran.setAmount(3.0);
		gran.setCurrency("EUR");
		cardType.setGrantedCredit(gran);
		PaymentType pay = new PaymentType();
		pay.setId("IMMEDIATE_PAYMENT");
		cardType.setPaymentType(pay);
		out.setCardType(cardType);
		out.setBrandAssociationId("3");

		if (feeRate) {
			List<ItemizeFeeRate> items = new ArrayList<>();

			ItemizeFeeRate rateAmount = new ItemizeFeeRate();
			rateAmount.setTypeId("RATE");
			ItemizeUnit itemAmount = new ItemizeUnit();
			itemAmount.setId(Constants.AMOUNT);
			itemAmount.setAmount(2.0);
			itemAmount.setCurrency("EUR");
			rateAmount.setItemizeUnit(itemAmount);
			items.add(rateAmount);
			ItemizeFeeRate feeAmount = new ItemizeFeeRate();
			feeAmount.setTypeId("FEE");
			feeAmount.setItemizeUnit(itemAmount);
			items.add(feeAmount);
			ItemizeFeeRate feePercentage = new ItemizeFeeRate();
			ItemizeUnit itemPer = new ItemizeUnit();
			itemPer.setId(Constants.PERCENTAGE);
			itemPer.setPercentage(2.0);
			feePercentage.setItemizeUnit(itemPer);
			feePercentage.setTypeId("FEE");
			items.add(feePercentage);
			ItemizeFeeRate ratepercentage = new ItemizeFeeRate();
			ratepercentage.setTypeId("RATE");
			ratepercentage.setItemizeUnit(itemPer);
			items.add(ratepercentage);
			out.setItemizeFeesRates(items);
		}

		Status status = new Status();
		status.setId("OPERATIVE");
		Reason reason = new Reason();
		reason.setId("CUSTOMER_REQUEST");
		status.setReason(reason);
		out.setStatus(status);

		return out;
	}
	private com.bbva.kcmc.dto.cardconditions.Card kcmcResponse5(String cardTy, String physSupport, Boolean feeRate) {

		com.bbva.kcmc.dto.cardconditions.Card out = new com.bbva.kcmc.dto.cardconditions.Card();

		out.setId("0AeKFgbD0FXCsZzwJyzqIOUfWN");
		com.bbva.kcmc.dto.cardconditions.CardType cardType = new com.bbva.kcmc.dto.cardconditions.CardType();
		cardType.setId(cardTy);
		cardType.setPhysicalSupport(physSupport);
		GrantedCredit gran = new GrantedCredit();
		gran.setAmount(3.0);
		gran.setCurrency("EUR");
		cardType.setGrantedCredit(gran);
		PaymentType pay = new PaymentType();
		pay.setId("IMMEDIATE_PAYMENT");
		cardType.setPaymentType(pay);
		out.setCardType(cardType);
		out.setBrandAssociationId("0");

		if (feeRate) {
			List<ItemizeFeeRate> items = new ArrayList<>();

			ItemizeFeeRate rateAmount = new ItemizeFeeRate();
			rateAmount.setTypeId("RATE");
			ItemizeUnit itemAmount = new ItemizeUnit();
			itemAmount.setId(Constants.AMOUNT);
			itemAmount.setAmount(2.0);
			itemAmount.setCurrency("EUR");
			rateAmount.setItemizeUnit(itemAmount);
			items.add(rateAmount);
			ItemizeFeeRate feeAmount = new ItemizeFeeRate();
			feeAmount.setTypeId("FEE");
			feeAmount.setItemizeUnit(itemAmount);
			items.add(feeAmount);
			ItemizeFeeRate feePercentage = new ItemizeFeeRate();
			ItemizeUnit itemPer = new ItemizeUnit();
			itemPer.setId(Constants.PERCENTAGE);
			itemPer.setPercentage(2.0);
			feePercentage.setItemizeUnit(itemPer);
			feePercentage.setTypeId("FEE");
			items.add(feePercentage);
			ItemizeFeeRate ratepercentage = new ItemizeFeeRate();
			ratepercentage.setTypeId("RATE");
			ratepercentage.setItemizeUnit(itemPer);
			items.add(ratepercentage);
			out.setItemizeFeesRates(items);
		}

		Status status = new Status();
		status.setId("OPERATIVE");
		Reason reason = new Reason();
		reason.setId("CUSTOMER_REQUEST");
		status.setReason(reason);
		out.setStatus(status);

		return out;
	}

	private com.bbva.kcmc.dto.cardconditions.Card kcmcResponse6(String cardTy, String physSupport, Boolean feeRate) {

		com.bbva.kcmc.dto.cardconditions.Card out = new com.bbva.kcmc.dto.cardconditions.Card();

		out.setId("0AeKFgbD0FXCsZzwJyzqIOUfWN");
		com.bbva.kcmc.dto.cardconditions.CardType cardType = new com.bbva.kcmc.dto.cardconditions.CardType();
		cardType.setId(cardTy);
		cardType.setPhysicalSupport(physSupport);
		GrantedCredit gran = new GrantedCredit();
		gran.setAmount(3.0);
		gran.setCurrency("EUR");
		cardType.setGrantedCredit(gran);
		PaymentType pay = new PaymentType();
		pay.setId("IMMEDIATE_PAYMENT");
		cardType.setPaymentType(pay);
		out.setCardType(cardType);
		out.setBrandAssociationId("9");

		if (feeRate) {
			List<ItemizeFeeRate> items = new ArrayList<>();

			ItemizeFeeRate rateAmount = new ItemizeFeeRate();
			rateAmount.setTypeId("RATE");
			ItemizeUnit itemAmount = new ItemizeUnit();
			itemAmount.setId(Constants.AMOUNT);
			itemAmount.setAmount(2.0);
			itemAmount.setCurrency("EUR");
			rateAmount.setItemizeUnit(itemAmount);
			items.add(rateAmount);
			ItemizeFeeRate feeAmount = new ItemizeFeeRate();
			feeAmount.setTypeId("FEE");
			feeAmount.setItemizeUnit(itemAmount);
			items.add(feeAmount);
			ItemizeFeeRate feePercentage = new ItemizeFeeRate();
			ItemizeUnit itemPer = new ItemizeUnit();
			itemPer.setId(Constants.PERCENTAGE);
			itemPer.setPercentage(2.0);
			feePercentage.setItemizeUnit(itemPer);
			feePercentage.setTypeId("FEE");
			items.add(feePercentage);
			ItemizeFeeRate ratepercentage = new ItemizeFeeRate();
			ratepercentage.setTypeId("RATE");
			ratepercentage.setItemizeUnit(itemPer);
			items.add(ratepercentage);
			out.setItemizeFeesRates(items);
		}

		Status status = new Status();
		status.setId("OPERATIVE");
		Reason reason = new Reason();
		reason.setId("CUSTOMER_REQUEST");
		status.setReason(reason);
		out.setStatus(status);

		return out;
	}

	private List<Map<String, Object>> tablaBalances() {

		List<Map<String, Object>> out = new ArrayList<>();
		Map<String, Object> balance1 = new HashMap<>();
		Map<String, Object> balance2 = new HashMap<>();
		Map<String, Object> balance3 = new HashMap<>();
		Map<String, Object> balance4 = new HashMap<>();
		Map<String, Object> balance5 = new HashMap<>();
		Map<String, Object> balance6 = new HashMap<>();

		balance1.put((CBalances.BALANCE_TYPE.getDescription()), "available");
		balance1.put ((CBalances.BALANCE_IND_TYPE.getDescription()), "curr");
		balance1.put((CBalances.CURRENCY.getDescription()), "PEN");
		balance1.put((CBalances.AMOUNT.getDescription()), new BigDecimal("123.21"));
		balance1.put((CBalances.SECOND_CURRENCY.getDescription()), "EUR");
		balance1.put((CBalances.SECOND_AMOUNT.getDescription()), new BigDecimal("123.21"));

		balance2.put((CBalances.BALANCE_TYPE.getDescription()), "available");
		balance2.put((CBalances.BALANCE_IND_TYPE.getDescription()), "pend");
		balance2.put((CBalances.CURRENCY.getDescription()), "PEN");
		balance2.put((CBalances.AMOUNT.getDescription()), new BigDecimal("123.21"));

		balance3.put((CBalances.BALANCE_TYPE.getDescription()), "available");
		balance3.put((CBalances.BALANCE_IND_TYPE.getDescription()), "post");
		balance3.put((CBalances.CURRENCY.getDescription()), "PEN");
		balance3.put((CBalances.AMOUNT.getDescription()), new BigDecimal("123.21"));

		balance4.put((CBalances.BALANCE_TYPE.getDescription()), "disposed");
		balance4.put((CBalances.BALANCE_IND_TYPE.getDescription()), "curr");
		balance4.put((CBalances.CURRENCY.getDescription()), "PEN");
		balance4.put((CBalances.AMOUNT.getDescription()), new BigDecimal("123.21"));
		balance4.put((CBalances.SECOND_CURRENCY.getDescription()), "EUR");
		balance4.put((CBalances.SECOND_AMOUNT.getDescription()), new BigDecimal("123.21"));

		balance5.put((CBalances.BALANCE_TYPE.getDescription()), "disposed");
		balance5.put((CBalances.BALANCE_IND_TYPE.getDescription()), "pend");
		balance5.put((CBalances.CURRENCY.getDescription()), "PEN");
		balance5.put((CBalances.AMOUNT.getDescription()), new BigDecimal("123.21"));

		balance6.put((CBalances.BALANCE_TYPE.getDescription()), "disposed");
		balance6.put((CBalances.BALANCE_IND_TYPE.getDescription()), "post");
		balance6.put((CBalances.CURRENCY.getDescription()), "PEN");
		balance6.put((CBalances.AMOUNT.getDescription()), new BigDecimal("123.21"));

		out.add(balance1);
		out.add(balance2);
		out.add(balance3);
		out.add(balance4);
		out.add(balance5);
		out.add(balance6);
		return out;
	}

	private Map<String, Object> tablaCards(Boolean ima) {
		Map<String, Object> out = new HashMap<>();

		out.put(CCards.CARD_SECOND_CURRECY.getDescription(), "EUR");
		if (ima)
			out.put(CCards.IMAGE.getDescription(),
					"pg=0010&bin=491910&default_image=false&v=4&width=&height=&country=pe&app_id=com.bbva.wallet&issue_date=20130801&back=true&type=-001P");

		return out;
	}

}
