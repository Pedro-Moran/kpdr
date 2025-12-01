package com.bbva.kpdr.lib.r001.constants;

public enum EnumPhysicalSupportId {
	
	// PERÚ
	NORMAL_PLASTIC_PE("PLASTICO"),
	STICKER_PE("Card printed as a sticker."),
	NFC_PE("Card over a Near Field Communication standard as a medium."),
	VIRTUAL_PE("Virtual card not printed."),
	
	
	NORMAL_PLASTIC("Card printed on a plastic medium."),
	STICKER("Card printed as a sticker."),
	NFC("Card over a Near Field Communication standard as a medium."),
	VIRTUAL("Virtual card not printed.");
	
	private String name;

	public String getName() {
		return name;
	}

	private EnumPhysicalSupportId(String name) {
		this.name = name;
	}
}
