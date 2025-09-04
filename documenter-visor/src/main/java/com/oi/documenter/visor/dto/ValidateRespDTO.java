package com.oi.documenter.visor.dto;

import java.util.List;

public class ValidateRespDTO {
	private boolean result;
	private String strResult;
	private String token;
	private String name;
	private String lastName;
	
	private String rol;
	private Long idRol;
	private List<BranchDTO> lstBranch;
	
	public boolean isResult() {
		return result;
	}
	public void setResult(boolean result) {
		this.result = result;
	}
	public String getStrResult() {
		return strResult;
	}
	public void setStrResult(String strResult) {
		this.strResult = strResult;
	}
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getLastName() {
		return lastName;
	}
	public void setLastName(String lastName) {
		this.lastName = lastName;
	}
	public String getRol() {
		return rol;
	}
	public void setRol(String rol) {
		this.rol = rol;
	}
	public List<BranchDTO> getLstBranch() {
		return lstBranch;
	}
	public void setLstBranch(List<BranchDTO> lstBranch) {
		this.lstBranch = lstBranch;
	}
	public Long getIdRol() {
		return idRol;
	}
	public void setIdRol(Long idRol) {
		this.idRol = idRol;
	}
}
