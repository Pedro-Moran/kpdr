package com.bbva.kpdr.lib.r001.constants;

public enum CCards {
    IMAGE ("GF_ADDITIONAL_PARAMETERS_DESC"),
    CARD_SECOND_CURRECY("G_SECOND_CONTRACT_CURRENCY_ID");

    private String description;
    public String getDescription(){
        return description;
    }
    private CCards(String description){
        this.description = description;
    }

    }
