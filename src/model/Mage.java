package model;

import java.util.List;
import java.util.Random;
import service.BattleEvent;
import service.JobType;

public class Mage extends Ally {
	public Mage() {
		super(JobType.MAGE, 70, 80, 6, 18, 25);
	}

	@Override
	protected List<BattleEvent> skillEffect(List<Ally> party, List<Enemy> enemies, Random random) {
		return aoeAttack(enemies, random); // 강한 광역 공격
	}
}