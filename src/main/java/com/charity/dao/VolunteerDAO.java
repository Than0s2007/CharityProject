package com.charity.dao;

import com.charity.dao.Interfaces.IVolunteerDAO;
import com.charity.database.DBConnection;
import com.charity.model.Volunteer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.List;

public class VolunteerDAO implements IVolunteerDAO {

	private final Connection connection = DBConnection.getConnection();


	@Override
	public int insert(Volunteer v) {
		
		return 0;
	}

	@Override
	public void update(Volunteer v) {
	}

	@Override
	public void delete(int id) {
	}

	@Override
	public Volunteer findById(int id) {
		return null;
	}

	@Override
	public List<Volunteer> findAll() {
		return null;
	}

	@Override
	public List<Volunteer> searchByName(String keyword) {
		return null;
	}
}