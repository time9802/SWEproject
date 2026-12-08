package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import service.BattleEvent;
import service.EventType;

public class Enemy extends GameCharacter {
	public Enemy(String name) {
		this(name, 50, 8);
	} // 일반 몬스터 능력치

	protected Enemy(String name, int hp, int attack) // 엘리트, 보스가 사용
	{
		super(name, hp, 0, attack, 0, 0);
	}

	// 적의 행동: 랜덤 파티원 1명 기본 공격
	public List<BattleEvent> act(List<Ally> party, int round, Random random) {
		List<BattleEvent> events = new ArrayList<>();
		Ally target = randomAlive(party, random);
		if (target != null)
			events.add(attackTarget(target, getAttack(), EventType.ATTACK, false, random));
		return events;
	}
}