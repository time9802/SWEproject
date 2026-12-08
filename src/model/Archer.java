package model;

import java.util.List;
import java.util.Random;
import service.BattleEvent;
import service.JobType;

public class Archer extends Ally {
	public Archer() {
		super(JobType.ARCHER, 100, 50, 14, 30, 15);
	}

	@Override
	protected List<BattleEvent> skillEffect(List<Ally> party, List<Enemy> enemies, Random random) {
		return singleAttack(enemies, random); // 강한 단일 공격
	}
}