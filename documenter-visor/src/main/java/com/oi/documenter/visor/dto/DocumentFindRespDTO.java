package com.oi.documenter.visor.dto;

import java.util.List;

public class DocumentFindRespDTO {
	private boolean result;
	private List<DocumentFoundDTO> listDocuments;
	public boolean isResult() {
		return result;
	}
	public void setResult(boolean result) {
		this.result = result;
	}
	public List<DocumentFoundDTO> getListDocuments() {
		return listDocuments;
	}
	public void setListDocuments(List<DocumentFoundDTO> listDocuments) {
		this.listDocuments = listDocuments;
	}

}
