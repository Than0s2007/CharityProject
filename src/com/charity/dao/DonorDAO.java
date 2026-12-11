package com.charity.dao;

import com.charity.dao.Interfaces.IDonorDAO;
import com.charity.model.Donor;
import java.util.List;

public class DonorDAO implements IDonorDAO {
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