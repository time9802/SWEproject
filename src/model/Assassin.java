package model;

import java.util.List;
import java.util.Random;
import service.BattleEvent;
import service.JobType;

public class Assassin extends Ally {
	public Assassin() {
		super(JobType.ASSASSIN, 60, 50, 14, 45, 15);
	}

	@Override
	protected List<BattleEvent> skillEffect(List<Ally> party, List<Enemy> enemies, Random random) {
		return singleAttack(enemies, random); // 아주 강한 단일 공격
	}

	@Override
	public boolean tryDodge(Random random) {
		return random.nextDouble() < 0.4; // 40% 확률로 회피 (즉사기 포함)
	}
}