package com.bbva.kpdr.lib.r001.constants;

public enum CBalances {
    BALANCE_TYPE ("GF_BALANCE_TYPE"),
    BALANCE_IND_TYPE ("GF_BALANCE_IND_TYPE"),
    CURRENCY ("G_CURRENCY_ID"),
    AMOUNT ("GF_AVAILABLE_AMOUNT"),
    SECOND_CURRENCY ("GF_ORIGIN_CURRENCY_ID"),
    SECOND_AMOUNT ("GF_LOCAL_AMOUNT"),
    CUTOFF_DATE ("GF_CUTOFF_DATE");

    private String description;
    public String getDescription(){
        return description;
    }
    private CBalances(String description){
        this.description = description;
    }

    }


