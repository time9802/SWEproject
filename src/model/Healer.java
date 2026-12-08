package model;

import java.util.List;
import java.util.Random;
import service.BattleEvent;
import service.JobType;

public class Healer extends Ally {
	public Healer() {
		super(JobType.HEALER, 100, 60, 3, 15, 15);
	}

	@Override
	protected List<BattleEvent> skillEffect(List<Ally> party, List<Enemy> enemies, Random random) {
		return healParty(party); // 아군 전체 회복
	}
}