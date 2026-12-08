package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import service.BattleEvent;
import service.EventType;

public class BossEnemy extends EliteEnemy {
	public BossEnemy() {
		super("보스", 250, 24);
	}

	@Override
	public List<BattleEvent> act(List<Ally> party, int round, Random random) {
		if (round % 4 == 0) { // 4, 8, 12라운드: 즉사기만 사용
			List<BattleEvent> events = new ArrayList<>();
			Ally target = randomAlive(party, random);
			if (target != null)
				events.add(attackTarget(target, 9999999, EventType.INSTANT_KILL, false, random));
			return events;
		}
		return super.act(party, round, random); // 아니면 엘리트 행동
	}
}