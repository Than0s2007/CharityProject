package com.charity.dao;

import com.charity.dao.Interfaces.IAidDAO;
import com.charity.model.Aid;
import java.util.List;

public class AidDAO implements IAidDAO {
	@Override
	public int insert(Aid a) {
		return 0;
	}

	@Override
	public void update(Aid a) {
	}

	@Override
	public void delete(int id) {
	}

	@Override
	public Aid findById(int id) {
		return null;
	}

	@Override
	public List<Aid> findAll() {
		return null;
	}

	@Override
	public List<Aid> findByBeneficiaryId(int beneficiaryId) {
		return null;
	}

	@Override
	public int count() {
		return 0;
	}
}