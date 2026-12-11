package com.charity.dao;

import com.charity.dao.Interfaces.IDonationDAO;
import com.charity.model.Donation;
import java.math.BigDecimal;
import java.util.List;

public class DonationDAO implements IDonationDAO {
	@Override
	public int insert(Donation d) {
		return 0;
	}

	@Override
	public void update(Donation d) {
	}

	@Override
	public void delete(int id) {
	}

	@Override
	public Donation findById(int id) {
		return null;
	}

	@Override
	public List<Donation> findAll() {
		return null;
	}

	@Override
	public List<Donation> searchByDonorName(String keyword) {
		return null;
	}

	@Override
	public List<Donation> findByDonorId(int donorId) {
		return null;
	}

	@Override
	public List<Donation> findAvailableForAid() {
		return null;
	}

	@Override
	public BigDecimal getRemainingAmount(int donationId) {
		return null;
	}

	@Override
	public BigDecimal sumFinancial() {
		return null;
	}

	@Override
	public int count() {
		return 0;
	}
}