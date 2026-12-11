package com.charity.dao;

import com.charity.dao.Interfaces.IDonorDAO;
import com.charity.database.DBConnection;
import com.charity.model.Donor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.List;

public class DonorDAO implements IDonorDAO {




	/*
CREATE TABLE Donor (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    nationalId  VARCHAR(14)  NOT NULL,
    country     VARCHAR(60)  NULL,
    city        VARCHAR(60)  NULL,
    CONSTRAINT UQ_Donor_NationalId UNIQUE (nationalId)
) ENGINE=InnoDB;
	 */
	Connection connection = DBConnection.getConnection();
	@Override
	public int insert(Donor d) {
		return 0;
	}

	@Override
	public void update(Donor d) {

	}

	@Override
	public void delete(int id) {

	}

	@Override
	public Donor findById(int id) {
		return null;
		
	}

	@Override
	public List<Donor> findAll() {
		return null;
	}

	@Override
	public List<Donor> searchByName(String keyword) {
		return null;
	}

	@Override
	public int count() {
		return 0;
	}
}