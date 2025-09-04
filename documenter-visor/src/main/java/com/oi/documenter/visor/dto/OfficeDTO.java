package com.oi.documenter.visor.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class OfficeDTO {
	@JsonProperty("IDENTIFICADOR")
	private String identificador;
	@JsonProperty("DESCRIPCION")
	private String descripcion;
	public String getIdentificador() {
		return identificador;
	}
	public void setIdentificador(String identificador) {
		this.identificador = identificador;
	}
	public String getDescripcion() {
		return descripcion;
	}
	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}


}
