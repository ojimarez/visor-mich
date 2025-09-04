package com.oi.documenter.visor.dto;

public class UserReqDTO {
	private String userName;
	private String password;
	private String name;
	private String lastName;
	private Long idRol;
	private String sucursales;

	public String getUserName() {
		return userName;
	}
	public void setUserName(String userName) {
		this.userName = userName;
	}
	public String getPassword() {
		return password;
	}
	public void setPassword(String password) {
		this.password = password;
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
	public Long getIdRol() {
		return idRol;
	}
	public void setIdRol(Long idRol) {
		this.idRol = idRol;
	}
	public String getSucursales() {
		return sucursales;
	}
	public void setSucursales(String sucursales) {
		this.sucursales = sucursales;
	}
}
