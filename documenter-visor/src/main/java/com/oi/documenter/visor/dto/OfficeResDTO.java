package com.oi.documenter.visor.dto;

import java.util.Arrays;

import com.fasterxml.jackson.annotation.JsonProperty;

public class OfficeResDTO {
	@JsonProperty("TB_RESULTADO")
	private OfficeDTO[] tbResultado;

	public OfficeDTO[] getTbResultado() {
		return tbResultado;
	}

	public void setTbResultado(OfficeDTO[] tbResultado) {
		this.tbResultado = tbResultado;
	}

}
