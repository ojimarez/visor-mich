package com.oi.documenter.visor.dto;

public class UserRespDTO {
	private boolean result;
	private String dateResp;
	private String userName;
	private String strResult;
	public boolean isResult() {
		return result;
	}
	public void setResult(boolean result) {
		this.result = result;
	}
	public String getDateResp() {
		return dateResp;
	}
	public void setDateResp(String dateResp) {
		this.dateResp = dateResp;
	}
	public String getUserName() {
		return userName;
	}
	public void setUserName(String userName) {
		this.userName = userName;
	}
	public String getStrResult() {
		return strResult;
	}
	public void setStrResult(String strResult) {
		this.strResult = strResult;
	}
}
