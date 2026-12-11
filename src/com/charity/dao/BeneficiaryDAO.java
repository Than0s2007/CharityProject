package com.charity.dao;

import com.charity.dao.Interfaces.IBeneficiaryDAO;
import com.charity.model.Beneficiary;
import java.util.List;

public class BeneficiaryDAO implements IBeneficiaryDAO {
	@Override
	public int insert(Beneficiary b) {
		return 0;
	}

	@Override
	public void update(Beneficiary b) {
	}

	@Override
	public void delete(int id) {
	}

	@Override
	public Beneficiary findById(int id) {
		return null;
	}

	@Override
	public List<Beneficiary> findAll() {
		return null;
	}

	@Override
	public List<Beneficiary> searchByName(String keyword) {
		return null;
	}

	@Override
	public int count() {
		return 0;
	}
}