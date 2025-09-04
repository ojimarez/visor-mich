package com.oi.documenter.visor.entities;

import java.sql.Timestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

@Entity
@Table(name="\"rol\"", schema = "public")
public class Rol {

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "rol_generator")
	@SequenceGenerator(name = "rol_generator", sequenceName = "rol_seq", allocationSize=1)	
	private Long id;

	@Column(name = "description")
	private String description;

	@Column(name = "created_date")
	private Timestamp createdDate;
	
	@Column(name = "updated_date")
	private Timestamp updatedName;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Timestamp getCreatedDate() {
		return createdDate;
	}

	public void setCreatedDate(Timestamp createdDate) {
		this.createdDate = createdDate;
	}

	public Timestamp getUpdatedName() {
		return updatedName;
	}

	public void setUpdatedName(Timestamp updatedName) {
		this.updatedName = updatedName;
	}

}
