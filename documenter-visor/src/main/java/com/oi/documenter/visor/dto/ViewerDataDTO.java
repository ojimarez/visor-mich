package com.oi.documenter.visor.dto;

import java.io.InputStream;

public class ViewerDataDTO {
	private String name;
	private String dataB64; 
	private InputStream data;
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getDataB64() {
		return dataB64;
	}
	public void setDataB64(String dataB64) {
		this.dataB64 = dataB64;
	}
	public InputStream getData() {
		return data;
	}
	public void setData(InputStream data) {
		this.data = data;
	}

}
