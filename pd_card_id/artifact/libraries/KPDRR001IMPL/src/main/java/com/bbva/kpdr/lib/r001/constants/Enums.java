package com.bbva.kpdr.lib.r001.constants;

public enum Enums {
     //StatusId
    INOPERATIVE("Card cannot be used until the customer sets it to OPERATIVE. This is the default status for a new card."),
    OPERATIVE("Cards can be used according to the configuration the customer set to the different activations."),
    BLOCKED("Card cannot be used because there's an active block over it."),
    PENDING_EMBOSSING("Card is being embossed."),
    PENDING_DELIVERY("Card is on its way."),
    PRE_ACTIVATED("Card is pre-activated in order to allow the customer to perform some operations, such as e-commerce, "
            + "before receiving the plastic. This status is only established after a process "
            + "that involves a customer's request to use the new card before receiving the physical support."),
    CANCELED("Cards cannot be used anymore. This status may reflect different cases such as the card has expired, "
            + "the customer requested to cancel the card or the card has been disabled forever after being blocked. Does not apply to POST."),
    PENDING_CANCELLATION("Temporary blocking requested by the customer for a card cancellation request."),
    PENDING_VALIDATE("The card has already been contracted, however it must be validated before being formalized and activated."),

    //ReasonId
    BANK_MIGRATION("BBVA acquires another bank and is in the process of migrating to BBVA card products."),
    BANK_REQUEST("BBVA reserves the right to close an card for any reason."),
    BANK_REQUEST_PE("CANCEL. X BANCO"),
    BANK_REQUEST_MX("SOLICITUD BANCO"),
    BUSINESS("The state is related to a business decision."),
    CUSTOMER_REQUEST("The card holder request the change."),
    CUSTOMER_REQUEST_PE("SOLICITUD CLIENTE"),
    CUSTOMER_REQUEST_MX("SOLICITUD CLIENTE"),
    DOCUMENT_ERROR("The user's identity documentation could not be verified."),
    EXPIRED("The card is expired."),
    EXPIRED_MX("VENCIDA "),
    FRAUD("The card has been created with fradulent intentions."),
    FRAUD_PE("BLOQUEO PREVENTIVO"),
    FRAUD_MX("FRAUDE"),
    LEGAL_ORDER("Legal order requested to the card be dissolved, usually after the RECOVERY status."),
    LEGAL_ORDER_MX("JURIDICO"),
    LEGAL_PAYMENTS("The card is in arrears status due to an elapsed time of non-payments."),
    OVERDRAFT_BALANCE("Preventive block due to an overdraft on the card."),
    OVERDRAFT_BALANCE_MX("SOBREGIRO "),
    OVERDUE_BALANCE("The card has overdue balance."),
    OVERDUE_BALANCE_MX("TARJETA CARTERA VENCIDA"),
    OVERDUE_PAYMENTS("The card has overdue payments."),
    OVERDUE_PAYMENTS_PE("Tu producTo está en mora. Puedes ponerte al día desde la app, BBVA Net o cualquier oficina."),
    OVERDUE_PAYMENTS_MX("PAGOS VENCIDOS"),
    OVERDUE_PAYMENTS_SECOND_LEVEL("The card has overdue payments, after the second validation date."),
    OVERDUE_PAYMENTS_SECOND_LEVEL_PE("DEU. VENCIDA > 30 DÍAS"),
    PIN_RETRIES("Failed pin attempts."),
    RECOVERY("The status is due to a process of recovering the product due, usually after the LEGAL_PAYMENTS status."),
    STOLEN("The reason associated with the card status is that the card wasa stolen."),
    WRONG_ADDRESS("The address provided needs to be updated."),
    WRONG_ADDRESS_PE("DOMICILIO INCORRECTO"),
    WRONG_ADDRESS_MX("DOMICILIO INCORRECTO"),
    DEATH("The reason associated with the card status is that the customer is deceased."),
    DEATH_PE("BAJA AUTOMATICA DE ALTAMIRA"),
    DEATH_MX("FALLECIMIENTO"),
    NSF_FUNDS("The reason associated with the card status is that there are non-sufficient funds in the card."),
    NSF_FUNDS_PE("FALLECIMIENTO"),
    OVERDUE_PAYMENTS_THIRD_LEVEL("Temporal block because of third level overdue payment."),
    OVERDUE_PAYMENTS_THIRD_LEVEL_PE("DEUDA VENC.60 DIAS"),
    OVERDUE_PAYMENTS_THIRD_LEVEL_MX("CASTIGOS"),
    FRAUD_CANCELATION("Blocked because of fraudulent operations."),
    FRAUD_CANCELATION_PE("CANCELACIÓN X FRAUDE"),
    FRAUD_CANCELATION_MX("TARJETA EN FRADUE "),
    OVERDRAFT_SECOND_LEVEL("Blocked because of second level of overdraft."),
    OVERDRAFT_SECOND_LEVEL_PE("POR SOBREGIRO >30%"),
    LOST_CANCELATION("Cancelation because the card was lost."),
    LOST_CANCELATION_PE("CANCEL. POR PERDIDA"),
    LOST_CANCELATION_MX("TARJETA PERDIDA"),
    STOLEN_CANCELATION("Cancelation because the card was stolen."),
    STOLEN_CANCELATION_PE("CANCEL. POR ROBO"),
    STOLEN_CANCELATION_MX("TARJETA ROBADA"),
    RENEWAL_CANCELATION("Cancelation because of card renewal."),
    RENEWAL_CANCELATION_PE("CANCEL. X RENOV."),
    UPGRADE_CANCELATION("Cancelation because of card upgrade."),
    UPGRADE_CANCELATION_PE("CANCEL. X UPGRADE"),
    OVERDUE_PAYMENTS_FIRST_LEVEL("Temporal block because of first level overdue payment."),
    OVERDUE_PAYMENTS_FIRST_LEVEL_PE("DEUDA VENCIDA 5 DÍAS"),
    CANCELATION_IN_PROGRESS("Temporal block because of a cancelation request."),
    CANCELATION_IN_PROGRESS_PE("BLOQUEO X NORMATIVA"),
    OVERDRAFT_FIRST_LEVEL("Blocked because of first level of overdraft."),
    OVERDRAFT_FIRST_LEVEL_PE("SOBREGIRO >10%"),

    // GLOBALRH-7171 -  SE AGREGAN NUEVOS MOTIVOS  SOLICITADOS POR MX
    CURRENT("The operative card is currently in use."),
    CURRENT_MX("VIGENTE"),
    AUTOMATHIC_CANCELLATION("The card was cancelled because it was due to be automatically cancelled."),
    AUTOMATHIC_CANCELLATION_MX("CANCELACION AUTOMATICA"),
    INACTIVE("The card was cancelled due to inactivity."),
    INACTIVE_MX("NO RENOVAR POR INACTIVIDAD"),
    EMBOSSING_ORDER("The card is already waiting for the order to be embossed."),
    EMBOSSING_ORDER_MX("PENDIENTE DE CERRAR "),
    PENDING_EMBOSSING_MX("PENDIENTE DE ESTAMPAR "),
    PENDING_BATCH("The card is waiting to be included in a batch."),
    PENDING_BATCH_MX("PENDIENTE DE REMESA "),
    PENDING_BRANCH_DELIVERY("The card has not arrived yet to the branch."),
    PENDING_BRANCH_DELIVERY_MX("PENDIENTE DE RECIBIR EN SUCURSAL"),
    PENDING_DELIVERY_MX("PENDIENTE DE ENTREGA"),
    DELIVERY_NOT_COMPLETED("The card delivery process was not succesful."),
    DELIVERY_NOT_COMPLETED_MX("TARJETA NO ENTREGADA"),
    DESTROYED("The card was cancelled because it was destroyed."),
    DESTROYED_MX("TARJETA DESTRUIDA"),
    DELIVERED_NOT_ACTIVATED("The card has been delivered to the customer but is pending activation."),

    //PhysicalSupportId

    NORMAL_PLASTIC("Card printed on a plastic medium."),
    NORMAL_PLASTIC_PE("PLASTICO"),
    STICKER("Card printed as a sticker."),
    NFC("Card over a Near Field Communication standard as a medium."),
    VIRTUAL("Virtual card not printed."),


    //PaymentTypeId
    IMMEDIATE_PAYMENT("A debit payment in a credit card when the payment is shette in the moment the payment is made."),
    DEFERRED_PAYMENT("Postpone payment, the payment is shette later."),
    PREPAID_PAYMENT("Payment made in advance in order to avoid interest."),

    //NumberTypeId
    CCC("Código Cuenta Cliente, Spanish for Customer Account Code. It is a name given in Spain to a standard Bank Account."),
    IBAN("Internacional Bank Account Number. Is the standard 'EBS204', also according to the ISO 13616, of the European Committee for Banking Standards for identify Bank Accounts."),
    CLABE("Clave Bancaria Estandarizada, Spanish for Standardized Banking Cipher. It is a banking standard for the numbering of bank accounts in Mexico."),
    LIC("Local Internal Code. This code is a BBVA internal code generated by those countries where there's no official regulation for numbering bank accounts."),
    CBU("The CBU is the unique banking code, it identifies the customer's account. It is used throughout the Argentine's banking system and it is used for interbanking transfers."),
    ALIAS_CBU("The ALIAS_CBU is a user-customizable alias assigned to the CBU alternative number type format of the account to name the account the way the user likes. It is used throughout "
            + "the Argentine's banking system and it is used for interbanking transfers, for the Central Bank of the Argentinean Republic (BCRA), CBU or Alias CBU are equally valid for BCRA."),
    PAN("Primary Account Number. It consists of 14, 15 or 16 digit numbers that are embossed and/or encoded on a plastic card that identifies the issuer and the particular cardholder account."),
    PAN_PE("PRIMARY ACCOUNT NUMBER"),

    //CardTypeId
    DEBIT_CARD("The financial product is a debit card"),
    CREDIT_CARD("The financial product is a credit card"),
    PREPAID_CARD("The financial product is a prepaid card"),
    VIRTUAL_CARD("The financial product is a virtual card"),
    // PERÚ
    DEBIT_CARD_PE("Descripcion tipo de tarjeta"),
    CREDIT_CARD_PE("Descripcion tipo de tarjeta"),


    //BrandAssociationId

    VISA_ID("VISA"),
    MASTER_CARD_ID("MASTER_CARD"),
    AMERICAN_EXPRESS_ID("AMERICAN_EXPRESS"),

    //BrandAssociationDesc

    VISA("Commercial brand is VISA."),
    MASTER_CARD("Commercial brand is Mastercard."),
    AMERICAN_EXPRESS("Commercial brand is American Express."),

    // PERÚ
    VISA_PE("VISA"),
    MASTER_CARD_PE("MASTER CARD");





    private String description;
    public String getDescription(){
        return description;
    }
    private Enums(String description){
        this.description = description;
    }

}
