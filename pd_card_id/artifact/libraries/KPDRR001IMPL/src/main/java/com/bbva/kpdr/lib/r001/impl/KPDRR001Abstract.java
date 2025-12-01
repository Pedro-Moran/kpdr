package com.bbva.kpdr.lib.r001.impl;

import com.bbva.elara.configuration.manager.application.ApplicationConfigurationService;
import com.bbva.elara.library.AbstractLibrary;
import com.bbva.elara.utility.api.connector.APIConnector;
import com.bbva.elara.utility.api.connector.APIConnectorBuilder;
import com.bbva.elara.utility.jdbc.JdbcUtils;
import com.bbva.kcmc.lib.r001.KCMCR001;
import com.bbva.kcog.lib.r014.KCOGR014;
import com.bbva.kcog.lib.r015.KCOGR015;
import com.bbva.kpdr.lib.r001.KPDRR001;
import com.bbva.kpdr.lib.rx01.KPDRRX01;
import com.bbva.ksan.lib.r008.KSANR008;
import com.bbva.ksan.lib.re01.KSANRE01;
import com.bbva.ksan.lib.re02.KSANRE02;
import com.bbva.ksmk.lib.r002.KSMKR002;

/**
 * This class automatically defines the libraries and utilities that it will use.
 */
public abstract class KPDRR001Abstract extends AbstractLibrary implements KPDRR001 {

	protected ApplicationConfigurationService applicationConfigurationService;

	protected JdbcUtils jdbcUtils;

	protected APIConnectorBuilder apiConnectorBuilder;

	protected APIConnector internalApiConnector;

	protected KCMCR001 kcmcR001;

	protected KSANRE01 ksanRE01;

	protected KSMKR002 ksmkR002;

	protected KCOGR014 kcogR014;

	protected KCOGR015 kcogR015;

	protected KPDRRX01 kpdrRX01;

	protected KSANRE02 ksanRE02;

	protected KSANR008 ksanR008;


	/**
	* @param applicationConfigurationService the this.applicationConfigurationService to set
	*/
	public void setApplicationConfigurationService(ApplicationConfigurationService applicationConfigurationService) {
		this.applicationConfigurationService = applicationConfigurationService;
	}

	/**
	* @param jdbcUtils the this.jdbcUtils to set
	*/
	public void setJdbcUtils(JdbcUtils jdbcUtils) {
		this.jdbcUtils = jdbcUtils;
	}

	/**
	* @param apiConnectorBuilder the this.apiConnectorBuilder to set
	*/
	public void setApiConnectorBuilder(APIConnectorBuilder apiConnectorBuilder) {
		this.apiConnectorBuilder = apiConnectorBuilder;
	}

	/**
	* @param internalApiConnector the this.internalApiConnector to set
	*/
	public void setInternalApiConnector(APIConnector internalApiConnector) {
		this.internalApiConnector = internalApiConnector;
	}

	/**
	* @param kcmcR001 the this.kcmcR001 to set
	*/
	public void setKcmcR001(KCMCR001 kcmcR001) {
		this.kcmcR001 = kcmcR001;
	}

	/**
	* @param ksanRE01 the this.ksanRE01 to set
	*/
	public void setKsanRE01(KSANRE01 ksanRE01) {
		this.ksanRE01 = ksanRE01;
	}

	/**
	* @param ksmkR002 the this.ksmkR002 to set
	*/
	public void setKsmkR002(KSMKR002 ksmkR002) {
		this.ksmkR002 = ksmkR002;
	}

	/**
	* @param kcogR014 the this.kcogR014 to set
	*/
	public void setKcogR014(KCOGR014 kcogR014) {
		this.kcogR014 = kcogR014;
	}

	/**
	* @param kcogR015 the this.kcogR015 to set
	*/
	public void setKcogR015(KCOGR015 kcogR015) {
		this.kcogR015 = kcogR015;
	}

	/**
	* @param kpdrRX01 the this.kpdrRX01 to set
	*/
	public void setKpdrRX01(KPDRRX01 kpdrRX01) {
		this.kpdrRX01 = kpdrRX01;
	}

	/**
	* @param ksanRE02 the this.ksanRE02 to set
	*/
	public void setKsanRE02(KSANRE02 ksanRE02) {
		this.ksanRE02 = ksanRE02;
	}

	/**
	* @param ksanR008 the this.ksanR008 to set
	*/
	public void setKsanR008(KSANR008 ksanR008) {
		this.ksanR008 = ksanR008;
	}

}