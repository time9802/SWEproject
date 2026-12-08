package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import service.BattleEvent;
import service.EventType;

public class EliteEnemy extends Enemy {
	public EliteEnemy(String name) {
		this(name, 100, 16);
	} // 일반의 2배

	protected EliteEnemy(String name, int hp, int attack) // 보스가 사용
	{
		super(name, hp, attack);
	}

	@Override
	public List<BattleEvent> act(List<Ally> party, int round, Random random) {
		if (random.nextDouble() < 0.3) { // 30% 광역기
			List<BattleEvent> events = new ArrayList<>();
			for (Ally a : party) {
				if (a.isAlive())
					events.add(attackTarget(a, getAttack() / 2, EventType.SKILL, false, random));
			}
			return events;
		}
		return super.act(party, round, random); // 아니면 기본 공격 (Enemy의 act)
	}
}