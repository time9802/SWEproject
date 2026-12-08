package model;

import java.util.ArrayList;
import java.util.List;
import service.ActionType;
import service.JobType;

public class Party {
	private final List<Ally> members = new ArrayList<>();
	private int coinRate = 50; // 코인토스 성공 확률(%)

	public List<Ally> getMembers() {
		return members;
	}

	public int getCoinRate() {
		return coinRate;
	}

	public void add(Ally ally) {
		members.add(ally);
	}

	public boolean hasJob(JobType job) {
		for (Ally a : members) {
			if (a.getJob() == job)
				return true;
		}
		return false;
	}

	public boolean isAllDead() {
		for (Ally a : members) {
			if (a.isAlive())
				return false;
		}
		return true;
	}

	// 특수방: 코인 확률 +20 (최대 90)
	public void increaseCoinRate() {
		coinRate = Math.min(90, coinRate + 20);
	}

	// 전투 승리 회복: 살아 있는 파티원 HP 30%, MP 15%
	public void afterBattleHeal() {
		for (Ally a : members) {
			a.heal(a.getMaxHp() * 30 / 100);
			a.restoreMp(a.getMaxMp() * 15 / 100);
		}
	}

	// 일반 보상: 살아 있는 파티원 +value
	public void addStatToAlive(ActionType stat, int value) {
		for (Ally a : members) {
			if (a.isAlive())
				a.addStat(stat, value);
		}
	}

	// 엘리트 보상, 특수방 강화: 살아 있는 파티원 ×rate
	public void multiplyStatToAlive(ActionType stat, double rate) {
		for (Ally a : members) {
			if (a.isAlive())
				a.multiplyStat(stat, rate);
		}
	}

	// 특수방 전체 회복: 전원 HP·MP 최대, 사망자 부활
	public void fullRestoreAll() {
		for (Ally a : members)
			a.fullRestore();
	}
}