package model;

import java.util.List;
import java.util.Random;
import service.BattleEvent;
import service.JobType;

public class Warrior extends Ally {
	public Warrior() {
		super(JobType.WARRIOR, 150, 40, 15, 8, 10);
	}

	@Override
	protected List<BattleEvent> skillEffect(List<Ally> party, List<Enemy> enemies, Random random) {
		return aoeAttack(enemies, random); // 약한 광역 공격
	}
}